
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
    private final LibrarySettingsService settingsService;

    private final Grid<Book> grid = new Grid<>(Book.class, false);

    private final H1 totalBooks = new H1("0");
    private final H1 availableBooks = new H1("0");
    private final H1 borrowedBooks = new H1("0");

    private final Dialog bookDialog = new Dialog();

    private final TextField titleField = new TextField();
    private final TextField authorField = new TextField();
    private final TextField categoryField = new TextField();

    private final ComboBox<String> statusField = new ComboBox<>();

    private Book editingBook;

    private String language = "English";
    private String accentColor = "#F47321";
    private boolean darkTheme = false;

    public BookView(
            BookService bookService,
            LibrarySettingsService settingsService) {

        this.bookService = bookService;
        this.settingsService = settingsService;

        loadSettings();
        applyAppearance();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        titleField.setLabel(t("Book Title", "عنوان کتاب"));
        authorField.setLabel(t("Author", "نویسنده"));
        categoryField.setLabel(t("Category", "دسته‌بندی"));
        statusField.setLabel(t("Status", "وضعیت"));

        createBookTable();

        add(
                createHeader(),
                new Paragraph(t(
                        "Manage, organize and track all library books.",
                        "تمام کتاب‌های کتابخانه را مدیریت و پیگیری کنید."
                )),
                createStatistics(),
                new H2(t("All Books", "تمام کتاب‌ها")),
                grid
        );

        setFlexGrow(1, grid);

        refreshBooks();
    }

    private void loadSettings() {

        List<LibrarySettings> settings = settingsService.getAllSettings();

        if (!settings.isEmpty()) {

            LibrarySettings current = settings.get(0);

            if (current.getLanguage() != null) {
                language = current.getLanguage();
            }

            if (current.getTheme() != null) {
                darkTheme = current.getTheme().equalsIgnoreCase("Dark");
            }

            if (current.getAccentColor() != null
                    && !current.getAccentColor().isBlank()) {
                accentColor = current.getAccentColor();
            }
        }
    }

    private String t(String english, String dari) {
        if (language.equalsIgnoreCase("Dari")
                || language.equalsIgnoreCase("فارسی")) {
            return dari;
        }
        return english;
    }

    private void applyAppearance() {

        String background = darkTheme ? "#0F172A" : "#FFEEB3";
        String textColor = darkTheme ? "#F8FAFC" : "#26384A";
        String cardBackground = darkTheme ? "#1E293B" : "#FFFFFF";
        String borderColor = darkTheme ? "#334155" : "#B4D7CD";

        getStyle()
                .set("background", background)
                .set("color", textColor)
                .set("padding", "30px")
                .set("font-family", "Arial");

        grid.getStyle()
                .set("background", cardBackground)
                .set("color", textColor)
                .set("border-radius", "12px")
                .set("border", "1px solid " + borderColor);

        bookDialog.getElement().getStyle()
                .set("background", cardBackground)
                .set("color", textColor);

        totalBooks.getStyle().set("color", accentColor);
        availableBooks.getStyle().set("color", accentColor);
        borrowedBooks.getStyle().set("color", accentColor);
    }

    private HorizontalLayout createHeader() {

        Button backButton = new Button(
                t("← Dashboard", "← داشبورد")
        );

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        H1 pageTitle = new H1(
                t("Book Management", "مدیریت کتاب‌ها")
        );

        pageTitle.getStyle()
                .set("color", darkTheme ? "#F8FAFC" : "#26384A")
                .set("margin", "0");

        Button addButton = new Button(
                t("+ Add New Book", "+ افزودن کتاب")
        );

        styleButton(addButton);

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
                createCard(t("Total Books", "مجموع کتاب‌ها"), totalBooks),
                createCard(t("Available Books", "کتاب‌های موجود"), availableBooks),
                createCard(t("Borrowed Books", "کتاب‌های امانت‌داده‌شده"), borrowedBooks)
        );

        return statistics;
    }

    private VerticalLayout createCard(String heading, H1 number) {

        H2 title = new H2(heading);

        title.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B")
                .set("font-size", "15px");

        number.getStyle()
                .set("color", accentColor)
                .set("font-size", "28px");

        VerticalLayout card = new VerticalLayout(title, number);

        card.setPadding(true);
        card.setSpacing(false);
        card.setFlexGrow(1);

        card.getStyle()
                .set("background", darkTheme ? "#1E293B" : "white")
                .set("border", "1px solid " + (darkTheme ? "#334155" : "#B4D7CD"))
                .set("border-radius", "12px")
                .set("padding", "20px");

        return card;
    }

    private void createBookTable() {

        grid.addColumn(Book::getTitle)
                .setHeader(t("Book Title", "عنوان کتاب"))
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(Book::getAuthor)
                .setHeader(t("Author", "نویسنده"))
                .setAutoWidth(true);

        grid.addColumn(Book::getCategory)
                .setHeader(t("Category", "دسته‌بندی"))
                .setAutoWidth(true);

        grid.addColumn(Book::getStatus)
                .setHeader(t("Status", "وضعیت"))
                .setAutoWidth(true);

        grid.addComponentColumn(book -> {

            Button editButton = new Button(t("Edit", "ویرایش"));
            editButton.addClickListener(event -> openEditDialog(book));

            Button deleteButton = new Button(t("Delete", "حذف"));

            deleteButton.addClickListener(event -> {

                bookService.deleteBook(book.getId());

                Notification.show(
                        t("Book deleted successfully!", "کتاب موفقانه حذف شد!")
                );

                refreshBooks();
            });

            styleButton(editButton);
            styleButton(deleteButton);

            return new HorizontalLayout(editButton, deleteButton);

        }).setHeader(t("Actions", "عملیات"));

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

        H2 heading = new H2(t("Add New Book", "افزودن کتاب جدید"));

        Button saveButton = new Button(t("Save Book", "ذخیره کتاب"));
        styleButton(saveButton);
        saveButton.addClickListener(event -> saveBook());

        Button cancelButton = new Button(t("Cancel", "لغو"));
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

        titleField.setValue(book.getTitle() == null ? "" : book.getTitle());
        authorField.setValue(book.getAuthor() == null ? "" : book.getAuthor());
        categoryField.setValue(book.getCategory() == null ? "" : book.getCategory());

        statusField.setItems("Available", "Borrowed");
        statusField.setValue(book.getStatus());

        H2 heading = new H2(t("Edit Book", "ویرایش کتاب"));

        Button updateButton = new Button(t("Update Book", "به‌روزرسانی کتاب"));
        styleButton(updateButton);
        updateButton.addClickListener(event -> saveBook());

        Button cancelButton = new Button(t("Cancel", "لغو"));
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

            Notification.show(
                    t("Please fill in all fields.", "لطفاً تمام فیلدها را تکمیل کنید.")
            );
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

            Notification.show(
                    t("Book added successfully!", "کتاب موفقانه اضافه شد!")
            );

        } else {

            editingBook.setTitle(title);
            editingBook.setAuthor(author);
            editingBook.setCategory(category);
            editingBook.setStatus(status);

            bookService.saveBook(editingBook);

            Notification.show(
                    t("Book updated successfully!", "کتاب موفقانه به‌روزرسانی شد!")
            );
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

    private void styleButton(Button button) {

        button.getStyle()
                .set("background", accentColor)
                .set("color", "white")
                .set("border-radius", "8px")
                .set("font-weight", "bold");
    }
}
