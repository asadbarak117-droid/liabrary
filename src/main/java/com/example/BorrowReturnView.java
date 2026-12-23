
package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.List;

@Route("borrow-return")
public class BorrowReturnView extends VerticalLayout {

    private final BorrowService borrowService;
    private final LibrarySettingsService settingsService;

    private final Grid<Borrow> grid = new Grid<>(Borrow.class, false);

    private final H2 totalLabel = new H2("0");
    private final H2 borrowedLabel = new H2("0");
    private final H2 returnedLabel = new H2("0");
    private final H2 overdueLabel = new H2("0");

    private final TextField searchField = new TextField();

    private String language = "English";
    private String accentColor = "#F47321";
    private boolean darkTheme = false;

    public BorrowReturnView(
            BorrowService borrowService,
            LibrarySettingsService settingsService) {

        this.borrowService = borrowService;
        this.settingsService = settingsService;

        loadSettings();
        applyAppearance();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        searchField.setPlaceholder(
                t("Search by book or member...", "جست‌وجو بر اساس کتاب یا عضو...")
        );
        searchField.setWidth("350px");
        searchField.setClearButtonVisible(true);
        searchField.addValueChangeListener(event -> refreshGrid());

        createGrid();

        add(
                createHeader(),
                createSubtitle(),
                createStatistics(),
                searchField,
                grid
        );

        setFlexGrow(1, grid);

        refreshGrid();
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
                .set("font-family", "Arial")
                .set("overflow", "auto");

        grid.getStyle()
                .set("background", cardBackground)
                .set("color", textColor)
                .set("border", "1px solid " + borderColor)
                .set("border-radius", "12px");

        totalLabel.getStyle().set("color", accentColor);
        borrowedLabel.getStyle().set("color", accentColor);
        returnedLabel.getStyle().set("color", accentColor);
        overdueLabel.getStyle().set("color", accentColor);
    }

    private HorizontalLayout createHeader() {

        H1 title = new H1(t("Borrow & Return", "امانت و بازگشت"));

        title.getStyle()
                .set("color", darkTheme ? "#F8FAFC" : "#26384A")
                .set("font-size", "30px")
                .set("margin", "0");

        Button backButton = new Button(t("← Dashboard", "← داشبورد"));

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        Button borrowButton = new Button(
                t("+ Borrow Book", "+ امانت دادن کتاب")
        );

        styleButton(borrowButton);
        borrowButton.addClickListener(event -> openBorrowDialog());

        HorizontalLayout header =
                new HorizontalLayout(backButton, title, borrowButton);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(title);

        return header;
    }

    private Paragraph createSubtitle() {

        Paragraph subtitle = new Paragraph(
                t(
                        "Manage borrowed books and returned books.",
                        "کتاب‌های امانت‌داده‌شده و بازگشت‌شده را مدیریت کنید."
                )
        );

        subtitle.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B");

        return subtitle;
    }

    private HorizontalLayout createStatistics() {

        HorizontalLayout statistics = new HorizontalLayout(
                createStatCard(t("Total Records", "مجموع سوابق"), totalLabel, "#8EA8C3"),
                createStatCard(t("Borrowed", "امانت‌داده‌شده"), borrowedLabel, accentColor),
                createStatCard(t("Returned", "بازگشت‌شده"), returnedLabel, "#B4D7CD"),
                createStatCard(t("Overdue", "با تأخیر"), overdueLabel, "#E6A0A0")
        );

        statistics.setWidthFull();

        return statistics;
    }

    private VerticalLayout createStatCard(
            String title, H2 value, String color) {

        Paragraph heading = new Paragraph(title);

        heading.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B")
                .set("font-size", "14px");

        value.getStyle()
                .set("color", accentColor)
                .set("font-size", "28px")
                .set("margin", "5px 0");

        VerticalLayout card = new VerticalLayout(heading, value);

        card.setPadding(true);
        card.setSpacing(false);
        card.setFlexGrow(1);

        card.getStyle()
                .set("background", darkTheme ? "#1E293B" : "white")
                .set("border", "1px solid " + color)
                .set("border-radius", "12px")
                .set("padding", "18px");

        return card;
    }

    private void createGrid() {

        grid.addColumn(Borrow::getBookTitle)
                .setHeader(t("Book", "کتاب"))
                .setAutoWidth(true);

        grid.addColumn(Borrow::getMemberName)
                .setHeader(t("Member", "عضو"))
                .setAutoWidth(true);

        grid.addColumn(Borrow::getBorrowDate)
                .setHeader(t("Borrow Date", "تاریخ امانت"))
                .setAutoWidth(true);

        grid.addColumn(Borrow::getDueDate)
                .setHeader(t("Due Date", "تاریخ بازگشت"))
                .setAutoWidth(true);

        grid.addColumn(Borrow::getReturnDate)
                .setHeader(t("Return Date", "تاریخ بازگشت واقعی"))
                .setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(record -> {

            Paragraph status = new Paragraph(
                    getTranslatedStatus(record.getStatus())
            );

            String statusBackground =
                    "Returned".equals(record.getStatus()) ? "#B4D7CD"
                    : "Overdue".equals(record.getStatus()) ? "#F5C6C6"
                    : "#FFEEB3";

            status.getStyle()
                    .set("padding", "5px 12px")
                    .set("border-radius", "20px")
                    .set("font-size", "12px")
                    .set("font-weight", "bold")
                    .set("background", statusBackground)
                    .set("color", "#26384A");

            return status;

        })).setHeader(t("Status", "وضعیت")).setAutoWidth(true);

        grid.addComponentColumn(record -> {

            Button returnButton = new Button(t("Return", "بازگرداندن"));

            returnButton.setEnabled(
                    !"Returned".equals(record.getStatus())
            );

            returnButton.getStyle()
                    .set("background", "#B4D7CD")
                    .set("color", "#26384A")
                    .set("border", "none")
                    .set("border-radius", "7px");

            returnButton.addClickListener(event -> returnBook(record));

            return returnButton;

        }).setHeader(t("Action", "عملیات")).setAutoWidth(true);

        grid.setWidthFull();
    }

    private String getTranslatedStatus(String status) {

        if ("Returned".equals(status)) {
            return t("Returned", "بازگشت‌شده");
        }

        if ("Overdue".equals(status)) {
            return t("Overdue", "با تأخیر");
        }

        return t("Borrowed", "امانت‌داده‌شده");
    }

    private void openBorrowDialog() {

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(t("Borrow a Book", "امانت دادن کتاب"));

        TextField bookField = new TextField(t("Book Title", "عنوان کتاب"));
        bookField.setWidthFull();

        TextField memberField = new TextField(t("Member Name", "نام عضو"));
        memberField.setWidthFull();

        DatePicker borrowDate = new DatePicker(
                t("Borrow Date", "تاریخ امانت")
        );

        borrowDate.setValue(LocalDate.now());
        borrowDate.setWidthFull();

        DatePicker dueDate = new DatePicker(
                t("Due Date", "تاریخ بازگشت")
        );

        dueDate.setValue(LocalDate.now().plusDays(14));
        dueDate.setWidthFull();

        Button saveButton = new Button(t("Save Borrow", "ثبت امانت"));
        styleButton(saveButton);

        Button cancelButton = new Button(t("Cancel", "لغو"));
        cancelButton.addClickListener(event -> dialog.close());

        saveButton.addClickListener(event -> {

            if (bookField.isEmpty()
                    || memberField.isEmpty()
                    || borrowDate.isEmpty()
                    || dueDate.isEmpty()) {

                Notification.show(
                        t("Please complete all fields.", "لطفاً تمام بخش‌ها را تکمیل کنید.")
                );
                return;
            }

            if (dueDate.getValue().isBefore(borrowDate.getValue())) {

                Notification.show(
                        t(
                                "Due date cannot be before borrow date.",
                                "تاریخ بازگشت نمی‌تواند قبل از تاریخ امانت باشد."
                        )
                );
                return;
            }

            Borrow borrow = new Borrow(
                    bookField.getValue().trim(),
                    memberField.getValue().trim(),
                    borrowDate.getValue(),
                    dueDate.getValue(),
                    null,
                    "Borrowed"
            );

            borrowService.saveBorrow(borrow);

            refreshGrid();
            dialog.close();

            Notification.show(
                    t("Book borrowed successfully!", "کتاب موفقانه به امانت داده شد!")
            );
        });

        HorizontalLayout buttons =
                new HorizontalLayout(cancelButton, saveButton);

        VerticalLayout form = new VerticalLayout(
                bookField, memberField, borrowDate, dueDate, buttons
        );

        form.setWidth("350px");

        dialog.add(form);
        dialog.open();
    }

    private void returnBook(Borrow record) {

        record.setReturnDate(LocalDate.now());
        record.setStatus("Returned");

        borrowService.saveBorrow(record);

        refreshGrid();

        Notification.show(
                t("Book returned successfully!", "کتاب موفقانه بازگردانده شد!")
        );
    }

    private void refreshGrid() {

        List<Borrow> records = borrowService.getAllBorrows();

        LocalDate today = LocalDate.now();

        for (Borrow record : records) {

            if (!"Returned".equals(record.getStatus())
                    && record.getDueDate() != null
                    && record.getDueDate().isBefore(today)) {

                record.setStatus("Overdue");
                borrowService.saveBorrow(record);
            }
        }

        String search = searchField.getValue() == null
                ? ""
                : searchField.getValue().toLowerCase();

        List<Borrow> filtered = records.stream()
                .filter(record ->
                        (record.getBookTitle() != null
                                && record.getBookTitle().toLowerCase().contains(search))
                        || (record.getMemberName() != null
                                && record.getMemberName().toLowerCase().contains(search))
                )
                .toList();

        grid.setItems(filtered);

        long borrowed = records.stream()
                .filter(record -> "Borrowed".equals(record.getStatus()))
                .count();

        long returned = records.stream()
                .filter(record -> "Returned".equals(record.getStatus()))
                .count();

        long overdue = records.stream()
                .filter(record -> "Overdue".equals(record.getStatus()))
                .count();

        totalLabel.setText(String.valueOf(records.size()));
        borrowedLabel.setText(String.valueOf(borrowed));
        returnedLabel.setText(String.valueOf(returned));
        overdueLabel.setText(String.valueOf(overdue));
    }

    private void styleButton(Button button) {

        button.getStyle()
                .set("background", accentColor)
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "12px 20px");
    }
}
