package models.views;

import models.Book;
import models.Employee;
import models.enums.BookLoanStatus;

import java.time.LocalDate;
import java.time.ZoneId;

public class LoanView {
    private final int id;
    private int bookId;
    private Book book;
    private int employeeId;
    private Employee employee;
    private LocalDate borrowedDate;
    private LocalDate returnDate;
    private LocalDate realReturnDate;
    private BookLoanStatus status;

    public LoanView(int id, int bookId, Book book, int employeeId,
                    Employee employee, LocalDate borrowedDate, LocalDate returnDate,
                    LocalDate realReturnDate, BookLoanStatus status) {
        this.id = id;
        this.bookId = bookId;
        this.book = book;
        this.employeeId = employeeId;
        this.employee = employee;
        this.borrowedDate = borrowedDate;
        this.returnDate = returnDate;
        this.realReturnDate = realReturnDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public Book getBook() {
        return book;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getBorrowedDate() {
        return borrowedDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public LocalDate getRealReturnDate() {
        return realReturnDate;
    }

    public BookLoanStatus getStatus() {
        return status;
    }

    public BookLoanStatus getEffectiveStatus() {
        if (realReturnDate != null) {
            return BookLoanStatus.RETURNED;
        }

        if (returnDate.isBefore(LocalDate.now(ZoneId.of("Asia/Bishkek")))) {
            return BookLoanStatus.OVERDUE;
        }

        return BookLoanStatus.ACTIVE;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setBorrowedDate(LocalDate borrowedDate) {
        this.borrowedDate = borrowedDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setRealReturnDate(LocalDate realReturnDate) {
        this.realReturnDate = realReturnDate;
    }

    public void setStatus(BookLoanStatus status) {
        this.status = status;
    }
}
