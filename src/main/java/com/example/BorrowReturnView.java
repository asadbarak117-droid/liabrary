
package com.example;

import java.time.LocalDate;
import java.util.List;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;

@Route("borrow-return")
public class BorrowReturnView extends VerticalLayout {

    private final BorrowService borrowService;
    private final LibrarySettingsService settingsService;

    private final Grid<Borrow> grid =
            new Grid<>(Borrow.class, false);

    private final H2 totalLabel = new H2("0");
    private final H2 borrowedLabel = new H2("0");
    private final H2 returnedLabel = new H2("0");
    private final H2 overdueLabel = new H2("0");

    private final TextField searchField = new TextField();

    private FormLayout statistics;

    private Grid.Column<Borrow> bookColumn;
    private Grid.Column<Borrow> memberColumn;
    private Grid.Column<Borrow> borrowDateColumn;
    private Grid.Column<Borrow> dueDateColumn;
    private Grid.Column<Borrow> returnDateColumn;
    private Grid.Column<Borrow> statusColumn;
    private Grid.Column<Borrow> actionColumn;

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

        getStyle()
                .set("box-sizing", "border-box")
                .set("overflow-x", "hidden")
                .set("min-width", "0");

        searchField.setPlaceholder(
                t(
                        "Search by book or member...",
                        "جست‌وجو بر اساس کتاب یا عضو..."
                )
        );

        searchField.setWidthFull();
        searchField.setClearButtonVisible(true);

        searchField.addValueChangeListener(event ->
                refreshGrid()
        );

        createGrid();

        statistics = createStatistics();

        add(
                createHeader(),
                createSubtitle(),
                statistics,
                searchField,
                grid
        );

        setFlexGrow(1, grid);

        refreshGrid();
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
                .set("border", "1px solid " + borderColor)
                .set("border-radius", "12px");

        totalLabel.getStyle().set("color", accentColor);
        borrowedLabel.getStyle().set("color", accentColor);
        returnedLabel.getStyle().set("color", accentColor);
        overdueLabel.getStyle().set("color", accentColor);
    }

    // ================= RESPONSIVE =================

    @Override
    protected void onAttach(AttachEvent event) {

        super.onAttach(event);

        event.getUI().getPage().retrieveExtendedClientDetails(
                details -> applyResponsiveLayout(
                        details.getWindowInnerWidth()
                )
        );

        event.getUI().getPage()
                .addBrowserWindowResizeListener(
                        resizeEvent ->
                                applyResponsiveLayout(
                                        resizeEvent.getWidth()
                                )
                );
    }

    private void applyResponsiveLayout(int width) {

        if (width < 480) {

            // SMALL MOBILE

            getStyle().set("padding", "10px");

            memberColumn.setVisible(false);
            borrowDateColumn.setVisible(false);
            dueDateColumn.setVisible(false);
            returnDateColumn.setVisible(false);

            statistics.setResponsiveSteps(
                    new FormLayout.ResponsiveStep("0", 1)
            );

        } else if (width < 600) {

            // LARGE MOBILE

            getStyle().set("padding", "12px");

            memberColumn.setVisible(true);
            borrowDateColumn.setVisible(false);
            dueDateColumn.setVisible(false);
            returnDateColumn.setVisible(false);

            statistics.setResponsiveSteps(
                    new FormLayout.ResponsiveStep("0", 2)
            );

        } else if (width < 1024) {

            // TABLET

            getStyle().set("padding", "20px");

            memberColumn.setVisible(true);
            borrowDateColumn.setVisible(true);
            dueDateColumn.setVisible(true);
            returnDateColumn.setVisible(false);

            statistics.setResponsiveSteps(
                    new FormLayout.ResponsiveStep("0", 2)
            );

        } else {

            // DESKTOP

            getStyle().set("padding", "30px");

            memberColumn.setVisible(true);
            borrowDateColumn.setVisible(true);
            dueDateColumn.setVisible(true);
            returnDateColumn.setVisible(true);

            statistics.setResponsiveSteps(
                    new FormLayout.ResponsiveStep("0", 4)
            );
        }
    }

    // ================= HEADER =================

    private HorizontalLayout createHeader() {

        H1 title = new H1(
                t("Borrow & Return", "امانت و بازگشت")
        );

        title.getStyle()
                .set("color", darkTheme ? "#F8FAFC" : "#26384A")
                .set("font-size", "clamp(20px, 4vw, 30px)")
                .set("margin", "0");

        Button backButton = new Button(
                t("← Dashboard", "← داشبورد")
        );

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        Button borrowButton = new Button(
                t("+ Borrow Book", "+ امانت دادن کتاب")
        );

        styleButton(borrowButton);

        borrowButton.addClickListener(event ->
                openBorrowDialog()
        );

        HorizontalLayout header =
                new HorizontalLayout(
                        backButton,
                        title,
                        borrowButton
                );

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setFlexWrap(
                FlexComponent.FlexWrap.WRAP
        );

        header.expand(title);

        return header;
    }

    // ================= SUBTITLE =================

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

    // ================= STATISTICS =================

    private FormLayout createStatistics() {

        FormLayout stats = new FormLayout();

        stats.setWidthFull();

        stats.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("480px", 2),
                new FormLayout.ResponsiveStep("1024px", 4)
        );

        stats.add(
                createStatCard(
                        t("Total Records", "مجموع سوابق"),
                        totalLabel,
                        "#8EA8C3"
                ),
                createStatCard(
                        t("Borrowed", "امانت‌داده‌شده"),
                        borrowedLabel,
                        accentColor
                ),
                createStatCard(
                        t("Returned", "بازگشت‌شده"),
                        returnedLabel,
                        "#B4D7CD"
                ),
                createStatCard(
                        t("Overdue", "با تأخیر"),
                        overdueLabel,
                        "#E6A0A0"
                )
        );

        return stats;
    }

    private VerticalLayout createStatCard(
            String title,
            H2 value,
            String color) {

        Paragraph heading = new Paragraph(title);

        heading.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B")
                .set("font-size", "14px")
                .set("margin", "0");

        value.getStyle()
                .set("color", accentColor)
                .set("font-size", "28px")
                .set("margin", "5px 0");

        VerticalLayout card =
                new VerticalLayout(heading, value);

        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(false);

        card.getStyle()
                .set("box-sizing", "border-box")
                .set("min-width", "0")
                .set("background", darkTheme ? "#1E293B" : "#FFFFFF")
                .set("border", "1px solid " + color)
                .set("border-radius", "12px")
                .set("padding", "18px");

        return card;
    }

    // ================= GRID =================

    private void createGrid() {

        bookColumn = grid.addColumn(Borrow::getBookTitle)
                .setHeader(t("Book", "کتاب"))
                .setAutoWidth(true)
                .setFlexGrow(1);

        memberColumn = grid.addColumn(Borrow::getMemberName)
                .setHeader(t("Member", "عضو"))
                .setAutoWidth(true);

        borrowDateColumn = grid.addColumn(Borrow::getBorrowDate)
                .setHeader(t("Borrow Date", "تاریخ امانت"))
                .setAutoWidth(true);

        dueDateColumn = grid.addColumn(Borrow::getDueDate)
                .setHeader(t("Due Date", "تاریخ بازگشت"))
                .setAutoWidth(true);

        returnDateColumn = grid.addColumn(Borrow::getReturnDate)
                .setHeader(t("Return Date", "تاریخ بازگشت واقعی"))
                .setAutoWidth(true);

        statusColumn = grid.addColumn(
                new ComponentRenderer<>(record -> {

                    Paragraph status = new Paragraph(
                            getTranslatedStatus(record.getStatus())
                    );

                    String statusBackground =
                            "Returned".equals(record.getStatus())
                                    ? "#B4D7CD"
                                    : "Overdue".equals(record.getStatus())
                                    ? "#F5C6C6"
                                    : "#FFEEB3";

                    status.getStyle()
                            .set("padding", "5px 12px")
                            .set("border-radius", "20px")
                            .set("font-size", "12px")
                            .set("font-weight", "bold")
                            .set("background", statusBackground)
                            .set("color", "#26384A")
                            .set("white-space", "nowrap");

                    return status;

                })
        ).setHeader(t("Status", "وضعیت"))
                .setAutoWidth(true);

        actionColumn = grid.addComponentColumn(record -> {

            Button returnButton = new Button(
                    t("Return", "بازگرداندن")
            );

            returnButton.setEnabled(
                    !"Returned".equals(record.getStatus())
            );

            returnButton.getStyle()
                    .set("background", "#B4D7CD")
                    .set("color", "#26384A")
                    .set("border", "none")
                    .set("border-radius", "7px")
                    .set("white-space", "nowrap");

            returnButton.addClickListener(event ->
                    returnBook(record)
            );

            return returnButton;

        }).setHeader(t("Action", "عملیات"))
                .setAutoWidth(true);

        grid.setWidthFull();
        grid.setMinHeight("250px");
    }

    // ================= TRANSLATE STATUS =================

    private String getTranslatedStatus(String status) {

        if ("Returned".equals(status)) {
            return t("Returned", "بازگشت‌شده");
        }

        if ("Overdue".equals(status)) {
            return t("Overdue", "با تأخیر");
        }

        return t("Borrowed", "امانت‌داده‌شده");
    }

    // ================= BORROW DIALOG =================

    private void openBorrowDialog() {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle(
                t("Borrow a Book", "امانت دادن کتاب")
        );

        dialog.setWidth("95vw");
        dialog.setMaxWidth("450px");

        TextField bookField = new TextField(
                t("Book Title", "عنوان کتاب")
        );

        bookField.setWidthFull();

        TextField memberField = new TextField(
                t("Member Name", "نام عضو")
        );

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

        Button saveButton = new Button(
                t("Save Borrow", "ثبت امانت")
        );

        styleButton(saveButton);

        Button cancelButton = new Button(
                t("Cancel", "لغو")
        );

        cancelButton.addClickListener(event ->
                dialog.close()
        );

        saveButton.addClickListener(event -> {

            if (bookField.isEmpty()
                    || memberField.isEmpty()
                    || borrowDate.isEmpty()
                    || dueDate.isEmpty()) {

                Notification.show(
                        t(
                                "Please complete all fields.",
                                "لطفاً تمام بخش‌ها را تکمیل کنید."
                        )
                );

                return;
            }

            if (dueDate.getValue().isBefore(
                    borrowDate.getValue()
            )) {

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
                    t(
                            "Book borrowed successfully!",
                            "کتاب موفقانه به امانت داده شد!"
                    )
            );
        });

        HorizontalLayout buttons =
                new HorizontalLayout(
                        cancelButton,
                        saveButton
                );

        buttons.setWidthFull();
        buttons.setFlexWrap(
                FlexComponent.FlexWrap.WRAP
        );

        VerticalLayout form = new VerticalLayout(
                bookField,
                memberField,
                borrowDate,
                dueDate,
                buttons
        );

        form.setWidthFull();
        form.setPadding(true);
        form.setSpacing(true);

        dialog.add(form);
        dialog.open();
    }

    // ================= RETURN BOOK =================

    private void returnBook(Borrow record) {

        record.setReturnDate(LocalDate.now());
        record.setStatus("Returned");

        borrowService.saveBorrow(record);

        refreshGrid();

        Notification.show(
                t(
                        "Book returned successfully!",
                        "کتاب موفقانه بازگردانده شد!"
                )
        );
    }

    // ================= REFRESH GRID =================

    private void refreshGrid() {

        List<Borrow> records =
                borrowService.getAllBorrows();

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
                                && record.getBookTitle()
                                .toLowerCase()
                                .contains(search))

                        || (record.getMemberName() != null
                                && record.getMemberName()
                                .toLowerCase()
                                .contains(search))
                )
                .toList();

        grid.setItems(filtered);

        long borrowed = records.stream()
                .filter(record ->
                        "Borrowed".equals(record.getStatus())
                )
                .count();

        long returned = records.stream()
                .filter(record ->
                        "Returned".equals(record.getStatus())
                )
                .count();

        long overdue = records.stream()
                .filter(record ->
                        "Overdue".equals(record.getStatus())
                )
                .count();

        totalLabel.setText(
                String.valueOf(records.size())
        );

        borrowedLabel.setText(
                String.valueOf(borrowed)
        );

        returnedLabel.setText(
                String.valueOf(returned)
        );

        overdueLabel.setText(
                String.valueOf(overdue)
        );
    }

    // ================= BUTTON STYLE =================

    private void styleButton(Button button) {

        button.getStyle()
                .set("background", accentColor)
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "12px 20px")
                .set("font-weight", "bold")
                .set("white-space", "nowrap");
    }
}
