
package com.example;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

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

    private Grid.Column<Book> titleColumn;
    private Grid.Column<Book> authorColumn;
    private Grid.Column<Book> categoryColumn;
    private Grid.Column<Book> statusColumn;

    private FormLayout statistics;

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

        getStyle()
                .set("box-sizing", "border-box")
                .set("overflow-x", "hidden");

        titleField.setLabel(t("Book Title", "عنوان کتاب"));
        authorField.setLabel(t("Author", "نویسنده"));
        categoryField.setLabel(t("Category", "دسته‌بندی"));
        statusField.setLabel(t("Status", "وضعیت"));

        titleField.setWidthFull();
        authorField.setWidthFull();
        categoryField.setWidthFull();
        statusField.setWidthFull();

        createBookTable();

        statistics = createStatistics();

        add(
                createHeader(),
                new Paragraph(t(
                        "Manage, organize and track all library books.",
                        "تمام کتاب‌های کتابخانه را مدیریت و پیگیری کنید."
                )),
                statistics,
                new H2(t("All Books", "تمام کتاب‌ها")),
                grid
        );

        setFlexGrow(1, grid);

        refreshBooks();

        getUI().ifPresent(ui -> {

            ui.getPage().retrieveExtendedClientDetails(details ->
                    applyResponsiveLayout(
                            details.getWindowInnerWidth()
                    )
            );

            ui.getPage().addBrowserWindowResizeListener(event ->
                    applyResponsiveLayout(event.getWidth())
            );
        });
    }

    // ================= SETTINGS =================

    private void loadSettings() {

        List<LibrarySettings> settings =
                settingsService.getAllSettings();

        if (!settings.isEmpty()) {

            LibrarySettings current = settings.get(0);

            if (current.getLanguage() != null) {
                language = current.getLanguage();
            }

            if (current.getTheme() != null) {
                darkTheme = current.getTheme()
                        .equalsIgnoreCase("Dark");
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

    // ================= APPEARANCE =================

    private void applyAppearance() {

        String background =
                darkTheme ? "#0F172A" : "#FFEEB3";

        String textColor =
                darkTheme ? "#F8FAFC" : "#26384A";

        String cardBackground =
                darkTheme ? "#1E293B" : "#FFFFFF";

        String borderColor =
                darkTheme ? "#334155" : "#B4D7CD";

        getStyle()
                .set("background", background)
                .set("color", textColor)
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

    // ================= RESPONSIVE LAYOUT =================

    private void applyResponsiveLayout(int width) {

        if (width < 600) {

            // MOBILE
            getStyle().set("padding", "12px");

            authorColumn.setVisible(false);
            categoryColumn.setVisible(false);

        } else if (width < 1024) {

            // TABLET
            getStyle().set("padding", "20px");

            authorColumn.setVisible(true);
            categoryColumn.setVisible(false);

        } else {

            // DESKTOP
            getStyle().set("padding", "30px");

            authorColumn.setVisible(true);
            categoryColumn.setVisible(true);
        }
    }

    // ================= HEADER =================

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
                .set("margin", "0")
                .set("font-size", "clamp(20px, 4vw, 30px)");

        Button addButton = new Button(
                t("+ Add New Book", "+ افزودن کتاب")
        );

        styleButton(addButton);

        addButton.addClickListener(event ->
                openAddDialog()
        );

        HorizontalLayout header =
                new HorizontalLayout(
                        backButton,
                        pageTitle,
                        addButton
                );

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setFlexWrap(FlexComponent.FlexWrap.WRAP);
        header.setSpacing(true);

        header.expand(pageTitle);

        return header;
    }

    // ================= STATISTICS =================

    private FormLayout createStatistics() {

        FormLayout stats = new FormLayout();

        stats.setWidthFull();

        stats.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("1024px", 3)
        );

        stats.add(
                createCard(
                        t("Total Books", "مجموع کتاب‌ها"),
                        totalBooks
                ),
                createCard(
                        t("Available Books", "کتاب‌های موجود"),
                        availableBooks
                ),
                createCard(
                        t("Borrowed Books", "کتاب‌های امانت‌داده‌شده"),
                        borrowedBooks
                )
        );

        return stats;
    }

    private VerticalLayout createCard(
            String heading,
            H1 number) {

        H2 title = new H2(heading);

        title.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B")
                .set("font-size", "15px");

        number.getStyle()
                .set("color", accentColor)
                .set("font-size", "28px")
                .set("margin", "5px 0");

        VerticalLayout card =
                new VerticalLayout(title, number);

        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(false);

        card.getStyle()
                .set("box-sizing", "border-box")
                .set("background", darkTheme ? "#1E293B" : "#FFFFFF")
                .set("border", "1px solid " +
                        (darkTheme ? "#334155" : "#B4D7CD"))
                .set("border-radius", "12px")
                .set("padding", "18px")
                .set("min-width", "0");

        return card;
    }

    // ================= BOOK TABLE =================

    private void createBookTable() {

        titleColumn = grid.addColumn(Book::getTitle)
                .setHeader(t("Book Title", "عنوان کتاب"))
                .setAutoWidth(true)
                .setFlexGrow(1);

        authorColumn = grid.addColumn(Book::getAuthor)
                .setHeader(t("Author", "نویسنده"))
                .setAutoWidth(true);

        categoryColumn = grid.addColumn(Book::getCategory)
                .setHeader(t("Category", "دسته‌بندی"))
                .setAutoWidth(true);

        statusColumn = grid.addColumn(Book::getStatus)
                .setHeader(t("Status", "وضعیت"))
                .setAutoWidth(true);

        grid.addComponentColumn(book -> {

            Button editButton = new Button(
                    t("Edit", "ویرایش")
            );

            editButton.addClickListener(event ->
                    openEditDialog(book)
            );

            Button deleteButton = new Button(
                    t("Delete", "حذف")
            );

            deleteButton.addClickListener(event -> {

                bookService.deleteBook(book.getId());

                Notification.show(
                        t(
                                "Book deleted successfully!",
                                "کتاب موفقانه حذف شد!"
                        )
                );

                refreshBooks();
            });

            styleButton(editButton);
            styleButton(deleteButton);

            HorizontalLayout actions =
                    new HorizontalLayout(
                            editButton,
                            deleteButton
                    );

            actions.setSpacing(true);
            actions.setFlexWrap(
                    FlexComponent.FlexWrap.WRAP
            );

            return actions;

        }).setHeader(t("Actions", "عملیات"))
                .setAutoWidth(true);

        grid.setWidthFull();
        grid.setMinHeight("250px");
    }

    // ================= ADD BOOK =================

    private void openAddDialog() {

        editingBook = null;

        bookDialog.removeAll();

        titleField.clear();
        authorField.clear();
        categoryField.clear();

        statusField.setItems(
                "Available",
                "Borrowed"
        );

        statusField.setValue("Available");

        H2 heading = new H2(
                t("Add New Book", "افزودن کتاب جدید")
        );

        Button saveButton = new Button(
                t("Save Book", "ذخیره کتاب")
        );

        styleButton(saveButton);

        saveButton.addClickListener(event ->
                saveBook()
        );

        Button cancelButton = new Button(
                t("Cancel", "لغو")
        );

        cancelButton.addClickListener(event ->
                bookDialog.close()
        );

        HorizontalLayout buttons =
                new HorizontalLayout(
                        saveButton,
                        cancelButton
                );

        buttons.setWidthFull();
        buttons.setFlexWrap(
                FlexComponent.FlexWrap.WRAP
        );

        VerticalLayout form = new VerticalLayout(
                heading,
                titleField,
                authorField,
                categoryField,
                statusField,
                buttons
        );

        form.setWidthFull();
        form.setPadding(true);
        form.setSpacing(true);

        bookDialog.setWidth("95vw");
        bookDialog.setMaxWidth("420px");

        bookDialog.removeAll();
        bookDialog.add(form);

        bookDialog.open();
    }

    // ================= EDIT BOOK =================

    private void openEditDialog(Book book) {

        editingBook = book;

        bookDialog.removeAll();

        titleField.setValue(
                book.getTitle() == null ? "" : book.getTitle()
        );

        authorField.setValue(
                book.getAuthor() == null ? "" : book.getAuthor()
        );

        categoryField.setValue(
                book.getCategory() == null ? "" : book.getCategory()
        );

        statusField.setItems(
                "Available",
                "Borrowed"
        );

        statusField.setValue(
                book.getStatus() == null
                        ? "Available"
                        : book.getStatus()
        );

        H2 heading = new H2(
                t("Edit Book", "ویرایش کتاب")
        );

        Button updateButton = new Button(
                t("Update Book", "به‌روزرسانی کتاب")
        );

        styleButton(updateButton);

        updateButton.addClickListener(event ->
                saveBook()
        );

        Button cancelButton = new Button(
                t("Cancel", "لغو")
        );

        cancelButton.addClickListener(event ->
                bookDialog.close()
        );

        HorizontalLayout buttons =
                new HorizontalLayout(
                        updateButton,
                        cancelButton
                );

        buttons.setWidthFull();
        buttons.setFlexWrap(
                FlexComponent.FlexWrap.WRAP
        );

        VerticalLayout form = new VerticalLayout(
                heading,
                titleField,
                authorField,
                categoryField,
                statusField,
                buttons
        );

        form.setWidthFull();
        form.setPadding(true);
        form.setSpacing(true);

        bookDialog.setWidth("95vw");
        bookDialog.setMaxWidth("420px");

        bookDialog.add(form);

        bookDialog.open();
    }

    // ================= SAVE BOOK =================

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
                    t(
                            "Please fill in all fields.",
                            "لطفاً تمام فیلدها را تکمیل کنید."
                    )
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
                    t(
                            "Book added successfully!",
                            "کتاب موفقانه اضافه شد!"
                    )
            );

        } else {

            editingBook.setTitle(title);
            editingBook.setAuthor(author);
            editingBook.setCategory(category);
            editingBook.setStatus(status);

            bookService.saveBook(editingBook);

            Notification.show(
                    t(
                            "Book updated successfully!",
                            "کتاب موفقانه به‌روزرسانی شد!"
                    )
            );
        }

        bookDialog.close();

        refreshBooks();
    }

    // ================= REFRESH BOOKS =================

    private void refreshBooks() {

        List<Book> books =
                bookService.getAllBooks();

        grid.setItems(books);

        long total = books.size();

        long available = books.stream()
                .filter(book ->
                        "Available".equals(book.getStatus())
                )
                .count();

        long borrowed = books.stream()
                .filter(book ->
                        "Borrowed".equals(book.getStatus())
                )
                .count();

        totalBooks.setText(
                String.valueOf(total)
        );

        availableBooks.setText(
                String.valueOf(available)
        );

        borrowedBooks.setText(
                String.valueOf(borrowed)
        );
    }

    // ================= BUTTON STYLE =================

    private void styleButton(Button button) {

        button.getStyle()
                .set("background", accentColor)
                .set("color", "white")
                .set("border-radius", "8px")
                .set("font-weight", "bold")
                .set("white-space", "nowrap");
    }
}
