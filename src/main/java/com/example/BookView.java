
package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route("books")
public class BookView extends VerticalLayout {

    private final BookService bookService;

    private final Grid<Book> grid = new Grid<>(Book.class, false);

    private final H1 totalBooks = new H1("0");
    private final H1 availableBooks = new H1("0");
    private final H1 borrowedBooks = new H1("0");

    private final Dialog bookDialog = new Dialog();

    private final TextField titleField = new TextField("Book Title");
    private final TextField authorField = new TextField("Author");
    private final TextField categoryField = new TextField("Category");

    private final ComboBox<String> statusField =
            new ComboBox<>("Status");

    private Book editingBook;

    public BookView(BookService bookService) {
        this.bookService = bookService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background", "#FFEEB3")
                .set("padding", "30px")
                .set("font-family", "Arial");

        createHeader();
        createStatistics();
        createBookTable();

        add(
                createHeader(),
                new Paragraph("Manage, organize and track all library books."),
                createStatistics(),
                new H2("All Books"),
                grid
        );

        setFlexGrow(1, grid);

        refreshBooks();
    }

    private HorizontalLayout createHeader() {

        Button backButton = new Button("← Dashboard");
        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        H1 pageTitle = new H1("Book Management");
        pageTitle.getStyle()
                .set("color", "#26384A")
                .set("margin", "0");

        Button addButton = new Button("+ Add New Book");
        addButton.addClickListener(event -> openAddDialog());

        HorizontalLayout header =
                new HorizontalLayout(backButton, pageTitle, addButton);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(pageTitle);

        return header;
    }

    private HorizontalLayout createStatistics() {

        HorizontalLayout statistics = new HorizontalLayout();

        statistics.setWidthFull();

        statistics.add(
                createCard("Total Books", totalBooks),
                createCard("Available Books", availableBooks),
                createCard("Borrowed Books", borrowedBooks)
        );

        return statistics;
    }

    private VerticalLayout createCard(String heading, H1 number) {

        H2 title = new H2(heading);

        title.getStyle()
                .set("color", "#64748B")
                .set("font-size", "15px");

        number.getStyle()
                .set("color", "#F47321")
                .set("font-size", "28px");

        VerticalLayout card = new VerticalLayout(title, number);

        card.setPadding(true);
        card.setSpacing(false);
        card.setFlexGrow(1);

        card.getStyle()
                .set("background", "white")
                .set("border", "1px solid #B4D7CD")
                .set("border-radius", "12px")
                .set("padding", "20px");

        return card;
    }

    private void createBookTable() {

        grid.addColumn(Book::getTitle)
                .setHeader("Book Title")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(Book::getAuthor)
                .setHeader("Author")
                .setAutoWidth(true);

        grid.addColumn(Book::getCategory)
                .setHeader("Category")
                .setAutoWidth(true);

        grid.addColumn(Book::getStatus)
                .setHeader("Status")
                .setAutoWidth(true);

        grid.addComponentColumn(book -> {

            Button editButton = new Button("Edit");
            editButton.addClickListener(event ->
                    openEditDialog(book)
            );

            Button deleteButton = new Button("Delete");
            deleteButton.addClickListener(event -> {

                bookService.deleteBook(book.getId());

                Notification.show("Book deleted successfully!");

                refreshBooks();
            });

            return new HorizontalLayout(editButton, deleteButton);

        }).setHeader("Actions");

        grid.setWidthFull();
    }

    private void openAddDialog() {

        editingBook = null;

        bookDialog.removeAll();

        titleField.clear();
        authorField.clear();
        categoryField.clear();

        statusField.setItems("Available", "Borrowed");
        statusField.setValue("Available");

        H2 heading = new H2("Add New Book");

        Button saveButton = new Button("Save Book");
        saveButton.addClickListener(event -> saveBook());

        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(event -> bookDialog.close());

        VerticalLayout form = new VerticalLayout(
                heading,
                titleField,
                authorField,
                categoryField,
                statusField,
                new HorizontalLayout(saveButton, cancelButton)
        );

        form.setWidth("350px");

        bookDialog.add(form);
        bookDialog.open();
    }

    private void openEditDialog(Book book) {

        editingBook = book;

        bookDialog.removeAll();

        titleField.setValue(book.getTitle());
        authorField.setValue(book.getAuthor());
        categoryField.setValue(book.getCategory());

        statusField.setItems("Available", "Borrowed");
        statusField.setValue(book.getStatus());

        H2 heading = new H2("Edit Book");

        Button updateButton = new Button("Update Book");
        updateButton.addClickListener(event -> saveBook());

        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(event -> bookDialog.close());

        VerticalLayout form = new VerticalLayout(
                heading,
                titleField,
                authorField,
                categoryField,
                statusField,
                new HorizontalLayout(updateButton, cancelButton)
        );

        form.setWidth("350px");

        bookDialog.add(form);
        bookDialog.open();
    }

    private void saveBook() {

        String title = titleField.getValue().trim();
        String author = authorField.getValue().trim();
        String category = categoryField.getValue().trim();
        String status = statusField.getValue();

        if (title.isEmpty()
                || author.isEmpty()
                || category.isEmpty()
                || status == null) {

            Notification.show("Please fill in all fields.");
            return;
        }

        if (editingBook == null) {

            Book newBook = new Book(
                    title,
                    author,
                    category,
                    null,
                    status
            );

            bookService.saveBook(newBook);

            Notification.show("Book added successfully!");

        } else {

            editingBook.setTitle(title);
            editingBook.setAuthor(author);
            editingBook.setCategory(category);
            editingBook.setStatus(status);

            bookService.saveBook(editingBook);

            Notification.show("Book updated successfully!");
        }

        bookDialog.close();
        refreshBooks();
    }

    private void refreshBooks() {

        List<Book> books = bookService.getAllBooks();

        grid.setItems(books);

        long total = books.size();

        long available = books.stream()
                .filter(book -> "Available".equals(book.getStatus()))
                .count();

        long borrowed = books.stream()
                .filter(book -> "Borrowed".equals(book.getStatus()))
                .count();

        totalBooks.setText(String.valueOf(total));
        availableBooks.setText(String.valueOf(available));
        borrowedBooks.setText(String.valueOf(borrowed));
    }
}
