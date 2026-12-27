package server;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import com.sun.net.httpserver.HttpExchange;
import models.Book;
import models.Cookie;
import models.Employee;
import models.enums.Role;
import models.views.BookView;
import models.views.EmployeeView;
import server.enums.ContentType;
import server.enums.ResponseCodes;
import service.*;
import utils.CookieUtils;
import utils.UrlParseUtils;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BookLenderServer extends Server {
    private final BookService bookService;
    private final EmployeeService employeeService;
    private final BookLoanService bookLoanService;
    private final Configuration freemarker = initFreeMarker();
    private final SessionService sessionService = new SessionService();
    private final FlashStore flashStore = new FlashStore();

    public BookLenderServer(String host, int port,
                            BookService bookService,
                            EmployeeService employeeService,
                            BookLoanService bookLoanService) throws IOException {
        super(host, port);
        this.bookService = bookService;
        this.employeeService = employeeService;
        this.bookLoanService = bookLoanService;
        registerRoutes();
    }

    private void registerRoutes() {
        registerGet("/", this::emptyHandler);
        registerGet("/books", this::booksHandler);
        registerGet("/book", this::bookHandler);
        registerGet("/employees", this::employeesHandler);
        registerGet("/employee", this::employeeHandler);
        registerGet("/employee/current", this::currentBooksHandler);
        registerGet("/employee/prev", this::prevBooksHandler);
        registerGet("/loans", this::loansHandler);
        registerGet("/register", this::registerGetHandler);
        registerPost("/register", this::registerPostHandler);
        registerGet("/login", this::loginGetHandler);
        registerPost("/login", this::loginPostHandler);
        registerGet("/profile", this::profileGetHandler);
        registerPost("/logout", this::logoutHandler);
        registerPost("/take", this::borrowBookHandler);
        registerPost("/return", this::returnBookHandler);
    }

    private void emptyHandler(HttpExchange exchange) {
        try {
            redirect(exchange, "/books");
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        }
    }

    private void profileGetHandler(HttpExchange exchange) {
        Employee employee = getAuthenticatedEmployee(exchange);
        if (employee == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("employee", employee);
        renderTemplate(exchange, ResponseCodes.OK, "profile.ftlh", data);
    }

    private void logoutHandler(HttpExchange exchange) {
        String sessionId = CookieUtils.getValue(exchange, "sessionId");
        sessionService.removeSession(sessionId);
        Cookie expiredCookie = Cookie.make("sessionId", "");
        expiredCookie.setHttpOnly(true);
        expiredCookie.setMaxAge(0);
        CookieUtils.addCookie(exchange, expiredCookie);
        flashStore.clear(sessionId);
        try {
            redirect(exchange, "/login");
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        }
    }

    private void loginGetHandler(HttpExchange exchange) {
        String sessionId = CookieUtils.getValue(exchange, "sessionId");
        if (sessionService.getEmployeeId(sessionId) != null) {
            try {
                redirect(exchange, "/profile");
            } catch (IOException e) {
                e.printStackTrace();
                sendError500(exchange);
            }
            return;
        }
        Map<String, Object> data = new HashMap<>();
        renderTemplate(exchange, ResponseCodes.OK, "login.ftlh", data);
    }

    private void loginPostHandler(HttpExchange exchange) {
        String raw = getBody(exchange);
        Map<String, String> parsed = UrlParseUtils.parseUrlEncoded(raw, "&");
        try {
            String email = validateString(parsed.get("email"));
            String password = parsed.get("password") == null ? "" : parsed.get("password");
            Employee employee = employeeService.logIn(email, password);
            String sessionId = sessionService.createSession(employee.getId());
            Cookie cookie = Cookie.make("sessionId", sessionId);
            cookie.setHttpOnly(true);
            cookie.setMaxAge(600);
            CookieUtils.addCookie(exchange, cookie);
            redirect(exchange, "/profile");
        } catch (IllegalArgumentException e) {
            Map<String, Object> data = new HashMap<>();
            data.put("error", e.getMessage());
            renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "login.ftlh", data);
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        }
    }

    private void registerGetHandler(HttpExchange exchange) {
        Map<String, Object> data = new HashMap<>();
        renderTemplate(exchange, ResponseCodes.OK, "register.ftlh", data);
    }

    private void registerPostHandler(HttpExchange exchange) {
        Map<String, Object> data = new HashMap<>();
        String raw = getBody(exchange);
        Map<String, String> parsed = UrlParseUtils.parseUrlEncoded(raw, "&");
        try {
            String name = validateString(parsed.get("name"));
            String lastName = validateString(parsed.get("lastName"));
            String email = validateString(parsed.get("email"));
            String password = parsed.get("password") == null ? "" : parsed.get("password");
            employeeService.registerNewEmployee(name, lastName, email, password, Role.USER);
            renderTemplate(exchange, ResponseCodes.OK, "success.ftlh", data);
        } catch (IllegalArgumentException e) {
            data.put("error", e.getMessage());
            renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "register.ftlh", data);
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        }
    }

    private String validateString(String str) {
        if (str == null || str.isBlank()) {
            return "";
        }
        return str.trim();
    }

    private void loansHandler(HttpExchange exchange) {
        if (getAuthenticatedEmployee(exchange) == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("loans", bookLoanService.getLoanViews());
        renderTemplate(exchange, ResponseCodes.OK, "loans.ftlh", data);
    }

    private void booksHandler(HttpExchange exchange) {
        if (getAuthenticatedEmployee(exchange) == null) return;

        Map<String, Object> data = new HashMap<>();

        data.put("books", bookService.getAllBooks()
                .stream()
                .map(bookLoanService::getBookView)
                .toList());

        renderTemplate(exchange, ResponseCodes.OK, "books.ftlh", data);
    }

    private void employeesHandler(HttpExchange exchange) {
        if (getAuthenticatedEmployee(exchange) == null) return;
        List<EmployeeView> employees = bookLoanService.getEmployeesViews();
        Map<String, Object> data = new HashMap<>();
        data.put("employees", employees);
        renderTemplate(exchange, ResponseCodes.OK, "employees.ftlh", data);
    }

    private void bookHandler(HttpExchange exchange) {
        Employee currentEmployee = getAuthenticatedEmployee(exchange);
        if (currentEmployee == null) return;
        String strBookId = getQueryParameter(exchange, "id");
        Map<String, Object> data = new HashMap<>();
        int bookId;
        try {
            bookId = Integer.parseInt(strBookId);
        } catch (NumberFormatException e) {
            renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "book.ftlh", data);
            return;
        }
        String sessionId = CookieUtils.getValue(exchange, "sessionId");
        Book book = bookService.getBookById(bookId);
        if (book == null) {
            respond404(exchange);
            return;
        }
        BookView bookView = bookLoanService.getBookView(book);

        data.put("book", book);
        data.put("bookView", bookView);
        data.put("currentEmployee", currentEmployee);
        data.put("flash", flashStore.consume(sessionId));
        renderTemplate(exchange, ResponseCodes.OK, "book.ftlh", data);
    }

    private void employeeHandler(HttpExchange exchange) {
        if (getAuthenticatedEmployee(exchange) == null) return;
        String employeeIdStr = getQueryParameter(exchange, "id");
        Map<String, Object> data = new HashMap<>();
        int employeeId;
        try {
            employeeId = Integer.parseInt(employeeIdStr);
        } catch (NumberFormatException e) {
            renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "employee.ftlh", data);
            return;
        }
        Employee employee = employeeService.getEmployeeById(employeeId);
        if (employee == null) {
            respond404(exchange);
            return;
        }
        data.put("employee", employee);
        renderTemplate(exchange, ResponseCodes.OK, "employee.ftlh", data);
    }

    private void employeeBookHandler(HttpExchange exchange,
                                     int employeeId,
                                     Function<Employee, List<Integer>> idsExtractor,
                                     String ftlhName) {
        Map<String, Object> data = new HashMap<>();
        Employee employee = checkAndGetEmployeeById(exchange, employeeId);
        if (employee == null) {
            return;
        }
        data.put("employee", employee);
        data.put("books", checkAndGetBooksById(idsExtractor.apply(employee)));
        renderTemplate(exchange, ResponseCodes.OK, ftlhName, data);
    }

    private void currentBooksHandler(HttpExchange exchange) {
        if (getAuthenticatedEmployee(exchange) == null) return;
        String employeeIdStr = getQueryParameter(exchange, "id");
        Map<String, Object> data = new HashMap<>();
        int employeeId;
        try {
            employeeId = Integer.parseInt(employeeIdStr);
        } catch (NumberFormatException e) {
            renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "employee.ftlh", data);
            return;
        }
        if (employeeService.getEmployeeById(employeeId) == null) {
            respond404(exchange);
            return;
        }
        employeeBookHandler(exchange, employeeId, Employee::getCurrentBooksId, "current.ftlh");
    }

    private void prevBooksHandler(HttpExchange exchange) {
        if (getAuthenticatedEmployee(exchange) == null) return;
        String employeeIdStr = getQueryParameter(exchange, "id");
        Map<String, Object> data = new HashMap<>();
        int employeeId;
        try {
            employeeId = Integer.parseInt(employeeIdStr);
        } catch (NumberFormatException e) {
            renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "employee.ftlh", data);
            return;
        }
        if (employeeService.getEmployeeById(employeeId) == null) {
            respond404(exchange);
            return;
        }
        employeeBookHandler(exchange, employeeId, Employee::getPrevBooksId, "previous.ftlh");
    }

    private void borrowBookHandler(HttpExchange exchange) {
        Employee employee = getAuthenticatedEmployee(exchange);
        if (employee == null) return;
        String sessionId = CookieUtils.getValue(exchange, "sessionId");
        String raw = getBody(exchange);
        int bookId;
        try {
            Map<String, String> parsed = UrlParseUtils.parseUrlEncoded(raw, "&");
            bookId = Integer.parseInt(validateString(parsed.get("bookId")));
        } catch (NumberFormatException e) {
            respond404(exchange);
            return;
        }
        Book book = bookService.getBookById(bookId);
        if (book == null) {
            respond404(exchange);
            return;
        }
        try {
            bookLoanService.borrowBook(bookId, employee.getId());
            flashStore.put(sessionId, "success", "The book has been successfully issued.");
            redirect(exchange, "/book?id=" + bookId);
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        } catch (IllegalStateException e) {
            renderBookWithError(exchange, book, employee, e.getMessage());
        }
    }

    private void returnBookHandler(HttpExchange exchange) {
        Employee employee = getAuthenticatedEmployee(exchange);
        if (employee == null) return;
        String sessionId = CookieUtils.getValue(exchange, "sessionId");
        String raw = getBody(exchange);
        int bookId;
        try {
            Map<String, String> parsed = UrlParseUtils.parseUrlEncoded(raw, "&");
            bookId = Integer.parseInt(validateString(parsed.get("bookId")));
        } catch (NumberFormatException e) {
            respond404(exchange);
            return;
        }
        Book book = bookService.getBookById(bookId);
        if (book == null) {
            respond404(exchange);
            return;
        }
        try {
            bookLoanService.returnBook(bookId, employee.getId());
            flashStore.put(sessionId, "success", "The book has been successfully returned.");
            redirect(exchange, "/book?id=" + bookId);
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        } catch (IllegalStateException e) {
            renderBookWithError(exchange, book, employee, e.getMessage());
        }
    }

    private Employee getAuthenticatedEmployee(HttpExchange exchange) {
        String sessionId = CookieUtils.getValue(exchange, "sessionId");
        Integer employeeId = sessionService.getEmployeeId(sessionId);
        if (employeeId != null) {
            Employee employee = employeeService.getEmployeeById(employeeId);
            if (employee != null) {
                return employee;
            }
        }
        try {
            redirect(exchange, "/login");
        } catch (IOException e) {
            e.printStackTrace();
            sendError500(exchange);
        }
        return null;
    }

    private Employee checkAndGetEmployeeById(HttpExchange exchange,
                                             int employeeId) {
        Employee employee = employeeService.getEmployeeById(employeeId);
        if (employee == null) {
            respond404(exchange);
            return null;
        }
        return employee;
    }

    private List<Book> checkAndGetBooksById(List<Integer> booksIds) {
        if (booksIds == null || booksIds.isEmpty()) {
            return List.of();
        }
        return booksIds.stream()
                .map(id -> {
                    Book book = bookService.getBookById(id);
                    if (book == null) {
                        System.out.println("Book with id " + id + " not found.");
                    }
                    return book;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    protected String getBody(HttpExchange exchange) {
        InputStream inputStream = exchange.getRequestBody();
        Charset utf8 = StandardCharsets.UTF_8;
        InputStreamReader isr = new InputStreamReader(inputStream, utf8);

        try (BufferedReader reader = new BufferedReader(isr)) {
            return reader.lines().collect(Collectors.joining(""));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    private static Configuration initFreeMarker() {
        try {
            Configuration cfg = new Configuration(Configuration.VERSION_2_3_29);
            // путь к каталогу в котором у нас хранятся шаблоны
            // это может быть совершенно другой путь, чем тот, откуда сервер берёт файлы
            // которые отправляет пользователю
            cfg.setDirectoryForTemplateLoading(Path.of("templates").toFile());

            // прочие стандартные настройки о них читать тут
            // https://freemarker.apache.org/docs/pgui_quickstart_createconfiguration.html
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
            cfg.setLogTemplateExceptions(false);
            cfg.setWrapUncheckedExceptions(true);
            cfg.setFallbackOnNullLoopVariable(false);
            return cfg;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void renderTemplate(HttpExchange exchange, ResponseCodes code, String templateFile, Object dataModel) {
        try {
            // Загружаем шаблон из файла по имени.
            // Шаблон должен находится по пути, указанном в конфигурации
            Template temp = freemarker.getTemplate(templateFile);

            // freemarker записывает преобразованный шаблон в объект класса writer
            // а наш сервер отправляет клиенту массивы байт
            // по этому нам надо сделать "мост" между этими двумя системами

            // создаём поток, который сохраняет всё, что в него будет записано в байтовый массив
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            // создаём объект, который умеет писать в поток и который подходит для freemarker
            try (OutputStreamWriter writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)) {

                // обрабатываем шаблон заполняя его данными из модели
                // и записываем результат в объект "записи"
                temp.process(dataModel, writer);
                writer.flush();

                // получаем байтовый поток
                var data = stream.toByteArray();

                // отправляем результат клиенту
                sendByteData(exchange, code, ContentType.TEXT_HTML, data);
            }
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
            sendError500(exchange);
        }
    }

    private void renderBookWithError(
            HttpExchange exchange,
            Book book,
            Employee currentEmployee,
            String message
    ) {
        if (book == null) {
            respond404(exchange);
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("book", book);
        data.put("bookView", bookLoanService.getBookView(book));
        data.put("currentEmployee", currentEmployee);
        data.put("error", message);

        renderTemplate(exchange, ResponseCodes.BAD_REQUEST, "book.ftlh", data);
    }

    private String getQueryParameter(HttpExchange exchange, String param) {
        String query = getQueryRequest(exchange);
        Map<String, String> params = UrlParseUtils.parseUrlEncoded(query, "&");
        return params.get(param);
    }
}
