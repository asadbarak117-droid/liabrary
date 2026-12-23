package com.example;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.router.Route;

@Route("")
public class MainView extends HorizontalLayout {

    private boolean sidebarOpen = true;
    private final VerticalLayout sidebar = new VerticalLayout();

    // Color palette
    private static final String CREAM = "#FFEEB3";
    private static final String MINT = "#B4D7CD";
    private static final String BLUE = "#8EA8C3";
    private static final String ORANGE = "#F47321";
    private static final String DARK = "#26384A";
    private static final String MUTED = "#64748B";
    private static final String WHITE = "#FFFFFF";

    public MainView() {

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", CREAM)
                .set("font-family", "Arial, sans-serif")
                .set("overflow", "hidden");

        createSidebar();

        VerticalLayout content = createMainContent();

        add(sidebar, content);
        setFlexGrow(1, content);
    }

    // =========================================
    // SIDEBAR
    // =========================================

    private void createSidebar() {

        sidebar.setWidth("250px");
        sidebar.setHeightFull();
        sidebar.setPadding(true);
        sidebar.setSpacing(true);

        sidebar.getStyle()
                .set("background", BLUE)
                .set("border-right", "1px solid #7895B2")
                .set("padding", "25px 15px")
                .set("box-sizing", "border-box")
                .set("flex-shrink", "0");

        H2 logo = new H2("📚 NEDA LIBRARY");

        logo.getStyle()
                .set("color", DARK)
                .set("font-size", "21px")
                .set("font-weight", "bold")
                .set("margin", "0 0 30px 0");

        Paragraph menuLabel = new Paragraph("MAIN MENU");

        menuLabel.getStyle()
                .set("color", "#40566B")
                .set("font-size", "11px")
                .set("font-weight", "bold")
                .set("letter-spacing", "2px")
                .set("margin", "0 0 5px 10px");

        sidebar.add(
                logo,
                menuLabel,
                createMenuButton("⌂   Dashboard", true, ""),
                createMenuButton("▤   Books", false, "books"),
                createMenuButton("♙   Members", false, "members"),
                createMenuButton("⇄   Borrow & Return", false, "borrow-return"),
                createMenuButton("⚙   Settings", false, "settings")
        );
    }

    private Button createMenuButton(
            String text,
            boolean active,
            String route) {

        Button button = new Button(text);

        button.setWidthFull();

        button.getStyle()
                .set("background", active ? ORANGE : "transparent")
                .set("color", active ? WHITE : DARK)
                .set("text-align", "left")
                .set("border", "none")
                .set("border-radius", "10px")
                .set("padding", "14px")
                .set("font-size", "14px")
                .set("font-weight", active ? "bold" : "500")
                .set("cursor", "pointer");

        button.addClickListener(event ->
                getUI().ifPresent(ui -> {
                    if (route.isEmpty()) {
                        ui.navigate(MainView.class);
                    } else {
                        ui.navigate(route);
                    }
                })
        );

        return button;
    }

    // =========================================
    // MAIN CONTENT
    // =========================================

    private VerticalLayout createMainContent() {

        VerticalLayout content = new VerticalLayout();

        content.setSizeFull();
        content.setPadding(true);
        content.setSpacing(true);

        content.getStyle()
                .set("background", CREAM)
                .set("padding", "30px")
                .set("overflow", "auto")
                .set("box-sizing", "border-box");

        // Header
        Button toggleButton = new Button("☰");

        toggleButton.getStyle()
                .set("background", BLUE)
                .set("color", DARK)
                .set("border-radius", "10px")
                .set("font-size", "20px")
                .set("border", "none")
                .set("cursor", "pointer");

        toggleButton.addClickListener(event -> {
            sidebarOpen = !sidebarOpen;
            sidebar.setVisible(sidebarOpen);
        });

        H1 title = new H1("Library Dashboard");

        title.getStyle()
                .set("color", DARK)
                .set("font-size", "30px")
                .set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(
                toggleButton,
                title
        );

        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);
        header.setWidthFull();

        Paragraph subtitle = new Paragraph(
                "Welcome back! Here is your library overview."
        );

        subtitle.getStyle()
                .set("color", MUTED)
                .set("font-size", "15px")
                .set("margin-top", "0");

        // Statistics
        HorizontalLayout statistics = createStatistics();

        // Borrowing overview
        H2 overviewTitle = new H2("Borrowing Overview");

        styleSectionTitle(overviewTitle);

        Paragraph overviewDescription = new Paragraph(
                "Monitor borrowed books and upcoming return dates."
        );

        styleDescription(overviewDescription);

        // Books due for return
        H2 dueTitle = new H2("Books Due for Return");

        styleSectionTitle(dueTitle);

        Paragraph dueDescription = new Paragraph(
                "Members who need to return their borrowed books."
        );

        styleDescription(dueDescription);

        VerticalLayout dueList = createDueList();

        // Quick actions
        H2 actionsTitle = new H2("Quick Actions");

        styleSectionTitle(actionsTitle);

        HorizontalLayout actions = new HorizontalLayout(
                createActionButton("Manage Books", "books"),
                createActionButton("Manage Members", "members"),
                createActionButton("Borrow & Return", "borrow-return")
        );

        actions.setWidthFull();
        actions.setSpacing(true);

        content.add(
                header,
                subtitle,
                statistics,
                overviewTitle,
                overviewDescription,
                dueTitle,
                dueDescription,
                dueList,
                actionsTitle,
                actions
        );

        return content;
    }

    // =========================================
    // STATISTICS
    // =========================================

    private HorizontalLayout createStatistics() {

        HorizontalLayout statistics = new HorizontalLayout();

        statistics.setWidthFull();
        statistics.setSpacing(true);

        VerticalLayout booksCard =
                createCard("Total Books", "1,250", BLUE);

        VerticalLayout membersCard =
                createCard("Total Members", "320", MINT);

        VerticalLayout borrowedCard =
                createCard("Borrowed Books", "85", ORANGE);

        VerticalLayout availableCard =
                createCard("Available Books", "1,165", "#8DBFA8");

        statistics.add(
                booksCard,
                membersCard,
                borrowedCard,
                availableCard
        );

        statistics.setFlexGrow(1, booksCard);
        statistics.setFlexGrow(1, membersCard);
        statistics.setFlexGrow(1, borrowedCard);
        statistics.setFlexGrow(1, availableCard);

        return statistics;
    }

    private VerticalLayout createCard(
            String title,
            String value,
            String accentColor) {

        H2 heading = new H2(title);

        heading.getStyle()
                .set("color", MUTED)
                .set("font-size", "15px")
                .set("margin", "0");

        H1 number = new H1(value);

        number.getStyle()
                .set("color", ORANGE)
                .set("font-size", "30px")
                .set("margin", "12px 0 0 0");

        VerticalLayout card = new VerticalLayout(
                heading,
                number
        );

        card.setPadding(true);
        card.setSpacing(false);
        card.setMinWidth("150px");

        card.getStyle()
                .set("background", WHITE)
                .set("border", "1px solid " + accentColor)
                .set("border-radius", "14px")
                .set("padding", "20px")
                .set("box-shadow", "0 4px 12px rgba(38,56,74,0.06)")
                .set("box-sizing", "border-box");

        return card;
    }

    // =========================================
    // BOOKS DUE FOR RETURN
    // =========================================

    private VerticalLayout createDueList() {

        VerticalLayout dueList = new VerticalLayout();

        dueList.setPadding(true);
        dueList.setSpacing(true);
        dueList.setWidthFull();

        dueList.getStyle()
                .set("background", WHITE)
                .set("border-radius", "14px")
                .set("padding", "20px")
                .set("box-shadow", "0 4px 12px rgba(38,56,74,0.06)")
                .set("box-sizing", "border-box");

        dueList.add(
                createDueRow(
                        "Sara Ahmad",
                        "Clean Code",
                        "Overdue"
                ),
                createDueRow(
                        "Ahmad Khan",
                        "Java Programming",
                        "Due Soon"
                ),
                createDueRow(
                        "Maryam Ali",
                        "Database Systems",
                        "Due Soon"
                )
        );

        return dueList;
    }

    private HorizontalLayout createDueRow(
            String member,
            String book,
            String status) {

        VerticalLayout information = new VerticalLayout();

        information.setPadding(false);
        information.setSpacing(false);

        H3 memberName = new H3(member);

        memberName.getStyle()
                .set("color", DARK)
                .set("font-size", "15px")
                .set("margin", "0");

        Paragraph bookName = new Paragraph(book);

        bookName.getStyle()
                .set("color", MUTED)
                .set("font-size", "13px")
                .set("margin", "5px 0 0 0");

        information.add(memberName, bookName);

        Paragraph statusText = new Paragraph(status);

        String statusBackground =
                status.equals("Overdue") ? "#F5C6C6" : CREAM;

        statusText.getStyle()
                .set("background", statusBackground)
                .set("color", DARK)
                .set("padding", "7px 12px")
                .set("border-radius", "20px")
                .set("font-size", "12px")
                .set("font-weight", "bold")
                .set("white-space", "nowrap")
                .set("margin", "0");

        HorizontalLayout row = new HorizontalLayout(
                information,
                statusText
        );

        row.setWidthFull();
        row.setAlignItems(Alignment.CENTER);
        row.setJustifyContentMode(JustifyContentMode.BETWEEN);

        row.getStyle()
                .set("border-bottom", "1px solid #EEEEEE")
                .set("padding", "10px 0")
                .set("box-sizing", "border-box");

        return row;
    }

    // =========================================
    // QUICK ACTIONS
    // =========================================

    private Button createActionButton(
            String text,
            String route) {

        Button button = new Button(text);

        button.getStyle()
                .set("background", ORANGE)
                .set("color", WHITE)
                .set("border", "none")
                .set("border-radius", "9px")
                .set("padding", "12px 18px")
                .set("font-size", "13px")
                .set("font-weight", "bold")
                .set("cursor", "pointer");

        button.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(route))
        );

        return button;
    }

    // =========================================
    // COMMON STYLES
    // =========================================

    private void styleSectionTitle(H2 title) {

        title.getStyle()
                .set("color", DARK)
                .set("font-size", "21px")
                .set("margin-bottom", "0");
    }

    private void styleDescription(Paragraph description) {

        description.getStyle()
                .set("color", MUTED)
                .set("font-size", "14px")
                .set("margin-top", "0");
    }
}