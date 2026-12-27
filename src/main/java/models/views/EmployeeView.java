package models.views;

import models.Book;
import models.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeView {
    private final Employee employee;
    private final List<Book> currentBooks;

    public EmployeeView(Employee employee, List<Book> currentBooks) {
        this.employee = employee;
        this.currentBooks = currentBooks == null ? new ArrayList<>() : new ArrayList<>(currentBooks);
    }

    public Employee getEmployee() {
        return employee;
    }


    public List<Book> getCurrentBooks() {
        return currentBooks;
    }
}
