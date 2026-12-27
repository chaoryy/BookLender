package models.views;

import models.Book;
import models.Employee;

public class BookView {
    private final Book book;
    private final Employee currentEmployee;

    public BookView(Book book, Employee currentEmployee) {
        this.book = book;
        this.currentEmployee = currentEmployee;
    }

    public Book getBook() {
        return book;
    }

    public Employee getCurrentEmployee() {
        return currentEmployee;
    }
}
