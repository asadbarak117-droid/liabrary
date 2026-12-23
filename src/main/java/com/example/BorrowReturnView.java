
package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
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
import java.util.ArrayList;
import java.util.List;

@Route("borrow-return")
public class BorrowReturnView extends VerticalLayout {

    private final List<BorrowRecord> records = new ArrayList<>();

    private final Grid<BorrowRecord> grid =
            new Grid<>(BorrowRecord.class, false);

    private final H2 totalLabel = new H2();
    private final H2 borrowedLabel = new H2();
    private final H2 returnedLabel = new H2();
    private final H2 overdueLabel = new H2();

    private final TextField searchField = new TextField();

    public BorrowReturnView() {

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background", "#FFEEB3")
                .set("padding", "30px")
                .set("font-family", "Arial")
                .set("overflow", "auto");

        // HEADER

        H1 title = new H1("Borrow & Return");

        title.getStyle()
                .set("color", "#26384A")
                .set("font-size", "30px")
                .set("margin", "0");

        Paragraph subtitle = new Paragraph(
                "Manage borrowed books and returned books."
        );

        subtitle.getStyle()
                .set("color", "#64748B");

        Button backButton = new Button("← Dashboard");

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        Button borrowButton = new Button("+ Borrow Book");

        borrowButton.getStyle()
                .set("background", "#F47321")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "12px 20px");

        borrowButton.addClickListener(event ->
                openBorrowDialog()
        );

        HorizontalLayout header =
                new HorizontalLayout(backButton, title, borrowButton);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(title);

        // STATISTICS

        HorizontalLayout statistics = new HorizontalLayout(
                createStatCard("Total Records", totalLabel, "#8EA8C3"),
                createStatCard("Borrowed", borrowedLabel, "#F47321"),
                createStatCard("Returned", returnedLabel, "#B4D7CD"),
                createStatCard("Overdue", overdueLabel, "#E6A0A0")
        );

        statistics.setWidthFull();
        statistics.setSpacing(true);

        // SEARCH

        searchField.setPlaceholder("Search by book or member...");
        searchField.setWidth("350px");
        searchField.setClearButtonVisible(true);

        searchField.addValueChangeListener(event ->
                refreshGrid()
        );

        // GRID

        grid.addColumn(BorrowRecord::getBookTitle)
                .setHeader("Book")
                .setAutoWidth(true);

        grid.addColumn(BorrowRecord::getMemberName)
                .setHeader("Member")
                .setAutoWidth(true);

        grid.addColumn(BorrowRecord::getBorrowDate)
                .setHeader("Borrow Date")
                .setAutoWidth(true);

        grid.addColumn(BorrowRecord::getDueDate)
                .setHeader("Due Date")
                .setAutoWidth(true);

        grid.addColumn(BorrowRecord::getReturnDate)
                .setHeader("Return Date")
                .setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(record -> {

            Paragraph status = new Paragraph(record.getStatus());

            status.getStyle()
                    .set("padding", "5px 12px")
                    .set("border-radius", "20px")
                    .set("font-size", "12px")
                    .set("font-weight", "bold")
                    .set("background",
                            record.getStatus().equals("Returned")
                                    ? "#B4D7CD"
                                    : record.getStatus().equals("Overdue")
                                    ? "#F5C6C6"
                                    : "#FFEEB3")
                    .set("color", "#26384A");

            return status;

        })).setHeader("Status").setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(record -> {

            Button returnButton = new Button("Return");

            returnButton.setEnabled(
                    !record.getStatus().equals("Returned")
            );

            returnButton.getStyle()
                    .set("background", "#B4D7CD")
                    .set("color", "#26384A")
                    .set("border", "none")
                    .set("border-radius", "7px");

            returnButton.addClickListener(event ->
                    returnBook(record)
            );

            return returnButton;

        })).setHeader("Action").setAutoWidth(true);

        grid.setWidthFull();

        add(
                header,
                subtitle,
                statistics,
                searchField,
                grid
        );

        loadSampleData();
        refreshGrid();
    }

    // STATISTICS CARD

    private VerticalLayout createStatCard(
            String title,
            H2 value,
            String color) {

        Paragraph heading = new Paragraph(title);

        heading.getStyle()
                .set("color", "#64748B")
                .set("font-size", "14px");

        value.getStyle()
                .set("color", "#26384A")
                .set("font-size", "28px")
                .set("margin", "5px 0");

        VerticalLayout card = new VerticalLayout(
                heading,
                value
        );

        card.setPadding(true);
        card.setSpacing(false);
        card.setFlexGrow(1);

        card.getStyle()
                .set("background", "white")
                .set("border", "1px solid " + color)
                .set("border-radius", "12px")
                .set("padding", "18px");

        return card;
    }

    // BORROW DIALOG

    private void openBorrowDialog() {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle("Borrow a Book");

        TextField bookField = new TextField("Book Title");
        bookField.setWidthFull();

        TextField memberField = new TextField("Member Name");
        memberField.setWidthFull();

        DatePicker borrowDate = new DatePicker("Borrow Date");
        borrowDate.setValue(LocalDate.now());
        borrowDate.setWidthFull();

        DatePicker dueDate = new DatePicker("Due Date");
        dueDate.setValue(LocalDate.now().plusDays(14));
        dueDate.setWidthFull();

        Button saveButton = new Button("Save Borrow");

        saveButton.getStyle()
                .set("background", "#F47321")
                .set("color", "white");

        Button cancelButton = new Button("Cancel");

        cancelButton.addClickListener(event -> dialog.close());

        saveButton.addClickListener(event -> {

            if (bookField.isEmpty()
                    || memberField.isEmpty()
                    || borrowDate.isEmpty()
                    || dueDate.isEmpty()) {

                Notification.show("Please complete all fields.");
                return;
            }

            if (dueDate.getValue().isBefore(borrowDate.getValue())) {
                Notification.show("Due date cannot be before borrow date.");
                return;
            }

            BorrowRecord record = new BorrowRecord(
                    bookField.getValue(),
                    memberField.getValue(),
                    borrowDate.getValue(),
                    dueDate.getValue(),
                    null,
                    "Borrowed"
            );

            records.add(record);

            refreshGrid();

            dialog.close();

            Notification.show("Book borrowed successfully!");
        });

        HorizontalLayout buttons =
                new HorizontalLayout(cancelButton, saveButton);

        VerticalLayout form = new VerticalLayout(
                bookField,
                memberField,
                borrowDate,
                dueDate,
                buttons
        );

        form.setWidth("350px");

        dialog.add(form);
        dialog.open();
    }

    // RETURN BOOK

    private void returnBook(BorrowRecord record) {

        record.setReturnDate(LocalDate.now());
        record.setStatus("Returned");

        refreshGrid();

        Notification.show("Book returned successfully!");
    }

    // REFRESH GRID AND STATISTICS

    private void refreshGrid() {

        String search = searchField.getValue() == null
                ? ""
                : searchField.getValue().toLowerCase();

        List<BorrowRecord> filtered = records.stream()
                .filter(record ->
                        record.getBookTitle().toLowerCase().contains(search)
                        || record.getMemberName().toLowerCase().contains(search)
                )
                .toList();

        grid.setItems(filtered);

        long borrowed = records.stream()
                .filter(record -> record.getStatus().equals("Borrowed"))
                .count();

        long returned = records.stream()
                .filter(record -> record.getStatus().equals("Returned"))
                .count();

        long overdue = records.stream()
                .filter(record ->
                        !record.getStatus().equals("Returned")
                        && record.getDueDate().isBefore(LocalDate.now())
                )
                .count();

        records.stream()
                .filter(record ->
                        !record.getStatus().equals("Returned")
                        && record.getDueDate().isBefore(LocalDate.now())
                )
                .forEach(record -> record.setStatus("Overdue"));

        totalLabel.setText(String.valueOf(records.size()));
        borrowedLabel.setText(String.valueOf(borrowed));
        returnedLabel.setText(String.valueOf(returned));
        overdueLabel.setText(String.valueOf(overdue));
    }

    // SAMPLE DATA

    private void loadSampleData() {

        records.add(new BorrowRecord(
                "Java Programming",
                "Ahmad",
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(9),
                null,
                "Borrowed"
        ));

        records.add(new BorrowRecord(
                "Clean Code",
                "Sara",
                LocalDate.now().minusDays(20),
                LocalDate.now().minusDays(6),
                null,
                "Overdue"
        ));

        records.add(new BorrowRecord(
                "Database Systems",
                "Maryam",
                LocalDate.now().minusDays(10),
                LocalDate.now().minusDays(3),
                LocalDate.now().minusDays(4),
                "Returned"
        ));
    }

    // BORROW RECORD MODEL

    public static class BorrowRecord {

        private String bookTitle;
        private String memberName;
        private LocalDate borrowDate;
        private LocalDate dueDate;
        private LocalDate returnDate;
        private String status;

        public BorrowRecord(
                String bookTitle,
                String memberName,
                LocalDate borrowDate,
                LocalDate dueDate,
                LocalDate returnDate,
                String status) {

            this.bookTitle = bookTitle;
            this.memberName = memberName;
            this.borrowDate = borrowDate;
            this.dueDate = dueDate;
            this.returnDate = returnDate;
            this.status = status;
        }

        public String getBookTitle() {
            return bookTitle;
        }

        public String getMemberName() {
            return memberName;
        }

        public LocalDate getBorrowDate() {
            return borrowDate;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public LocalDate getReturnDate() {
            return returnDate;
        }

        public String getStatus() {
            return status;
        }

        public void setReturnDate(LocalDate returnDate) {
            this.returnDate = returnDate;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
