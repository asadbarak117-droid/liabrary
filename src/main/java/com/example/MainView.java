
package com.example;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

@Route("")
public class MainView extends HorizontalLayout {

    private static final String CREAM = "#FFEEB3";
    private static final String BLUE = "#8EA8C3";
    private static final String DARK = "#26384A";
    private static final String MUTED = "#64748B";
    private static final String WHITE = "#FFFFFF";

    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final LibrarySettingsService settingsService;

    private final VerticalLayout sidebar = new VerticalLayout();
    private final VerticalLayout content = new VerticalLayout();

    private final Div overlay = new Div();

    private HorizontalLayout statisticsLayout;
    private HorizontalLayout actionsLayout;
    private HorizontalLayout header;

    private Button toggleButton;
    private H1 dashboardTitle;

    private boolean mobileLayout = false;
    private boolean sidebarOpen = false;

    private String accentColor = "#F47321";
    private String currentTheme = "Light";
    private String currentLanguage = "English";

    private String background = CREAM;
    private String cardBackground = WHITE;
    private String textColor = DARK;
    private String mutedColor = MUTED;

    public MainView(
            BookService bookService,
            MemberService memberService,
            BorrowService borrowService,
            LibrarySettingsService settingsService) {

        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
        this.settingsService = settingsService;

        loadSettings();

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", background)
                .set("font-family", "Arial, sans-serif")
                .set("overflow", "hidden")
                .set("box-sizing", "border-box");

        createSidebar();
        createOverlay();
        createMainContent();

        add(sidebar, overlay, content);

        setFlexGrow(1, content);

        content.getStyle()
                .set("flex", "1 1 0")
                .set("min-width", "0");

        overlay.setVisible(false);
    }

    // RESPONSIVE LAYOUT

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);

        UI ui = event.getUI();

        ui.getPage().retrieveExtendedClientDetails(details -> {
            applyResponsiveLayout(details.getWindowInnerWidth());
        });

        ui.getPage().addBrowserWindowResizeListener(eventResize -> {
            applyResponsiveLayout(eventResize.getWidth());
        });
    }

    private void applyResponsiveLayout(int screenWidth) {

        if (screenWidth < 600) {

            // MOBILE

            mobileLayout = true;

            sidebar.setVisible(sidebarOpen);
            overlay.setVisible(sidebarOpen);

            sidebar.setWidth("min(280px, 85vw)");

            sidebar.getStyle()
                    .set("position", "fixed")
                    .set("top", "0")
                    .set("left", "0")
                    .set("bottom", "0")
                    .set("height", "100vh")
                    .set("width", "min(280px, 85vw)")
                    .set("z-index", "1001")
                    .set("box-shadow", "4px 0 20px rgba(0,0,0,0.25)");

            overlay.getStyle()
                    .set("position", "fixed")
                    .set("inset", "0")
                    .set("width", "100vw")
                    .set("height", "100vh")
                    .set("background", "rgba(0,0,0,0.45)")
                    .set("z-index", "1000");

            content.getStyle()
                    .set("width", "100%")
                    .set("max-width", "100%")
                    .set("padding", screenWidth < 380 ? "12px" : "16px")
                    .set("gap", "14px")
                    .set("min-width", "0");

            dashboardTitle.getStyle()
                    .set("font-size", screenWidth < 380 ? "19px" : "22px");

            toggleButton.setVisible(true);

            setStatisticsColumns(
                    screenWidth < 380 ? "100%" : "calc(50% - 6px)");

            setActionColumns("100%");

            statisticsLayout.getStyle()
                    .set("gap", "12px");

            actionsLayout.getStyle()
                    .set("gap", "10px");

            header.getStyle()
                    .set("gap", "10px");

        } else if (screenWidth < 1024) {

            // TABLET

            mobileLayout = false;
            sidebarOpen = true;

            sidebar.setVisible(true);
            overlay.setVisible(false);

            sidebar.setWidth("210px");

            sidebar.getStyle()
                    .set("position", "relative")
                    .set("top", "auto")
                    .set("left", "auto")
                    .set("bottom", "auto")
                    .set("height", "100%")
                    .set("width", "210px")
                    .set("z-index", "1")
                    .set("box-shadow", "none");

            content.getStyle()
                    .set("padding", "22px")
                    .set("gap", "16px")
                    .set("min-width", "0");

            dashboardTitle.getStyle()
                    .set("font-size", "25px");

            toggleButton.setVisible(false);

            setStatisticsColumns("calc(50% - 8px)");
            setActionColumns("calc(50% - 6px)");

            statisticsLayout.getStyle()
                    .set("gap", "16px");

            actionsLayout.getStyle()
                    .set("gap", "12px");

        } else {

            // DESKTOP

            mobileLayout = false;
            sidebarOpen = true;

            sidebar.setVisible(true);
            overlay.setVisible(false);

            sidebar.setWidth("250px");

            sidebar.getStyle()
                    .set("position", "relative")
                    .set("top", "auto")
                    .set("left", "auto")
                    .set("bottom", "auto")
                    .set("height", "100%")
                    .set("width", "250px")
                    .set("z-index", "1")
                    .set("box-shadow", "none");

            content.getStyle()
                    .set("padding", "30px")
                    .set("gap", "20px")
                    .set("min-width", "0");

            dashboardTitle.getStyle()
                    .set("font-size", "30px");

            toggleButton.setVisible(false);

            setStatisticsColumns("calc(25% - 12px)");
            setActionColumns("calc(33.333% - 11px)");

            statisticsLayout.getStyle()
                    .set("gap", "16px");

            actionsLayout.getStyle()
                    .set("gap", "16px");
        }
    }

    private void setStatisticsColumns(String width) {

        statisticsLayout.getChildren().forEach(component ->
                component.getElement().getStyle()
                        .set("width", width)
                        .set("min-width", "0")
                        .set("flex-grow", "0")
                        .set("flex-shrink", "0")
                        .set("box-sizing", "border-box"));
    }

    private void setActionColumns(String width) {

        actionsLayout.getChildren().forEach(component ->
                component.getElement().getStyle()
                        .set("width", width)
                        .set("min-width", "0")
                        .set("flex-grow", "0")
                        .set("flex-shrink", "0")
                        .set("box-sizing", "border-box"));
    }

    // SETTINGS

    private void loadSettings() {

        List<LibrarySettings> settings =
                settingsService.getAllSettings();

        if (!settings.isEmpty()) {

            LibrarySettings saved = settings.get(0);

            if (saved.getTheme() != null) {
                currentTheme = saved.getTheme();
            }

            if (saved.getAccentColor() != null) {
                accentColor = saved.getAccentColor();
            }

            if (saved.getLanguage() != null) {
                currentLanguage = saved.getLanguage();
            }
        }

        boolean dark = "Dark".equalsIgnoreCase(currentTheme);

        background = dark ? "#111827" : CREAM;
        cardBackground = dark ? "#1F2937" : WHITE;
        textColor = dark ? "#F9FAFB" : DARK;
        mutedColor = dark ? "#CBD5E1" : MUTED;
    }

    private String t(String english, String dari) {
        return "Dari".equalsIgnoreCase(currentLanguage)
                ? dari : english;
    }

    // SIDEBAR

    private void createSidebar() {

        sidebar.setWidth("250px");
        sidebar.setHeightFull();
        sidebar.setPadding(true);
        sidebar.setSpacing(true);

        sidebar.getStyle()
                .set("background", accentColor)
                .set("padding", "25px 15px")
                .set("box-sizing", "border-box")
                .set("flex-shrink", "0")
                .set("overflow-y", "auto");

        H2 logo = new H2("📚 NEDA LIBRARY");

        logo.getStyle()
                .set("color", WHITE)
                .set("font-size", "21px")
                .set("font-weight", "bold")
                .set("margin", "0 0 30px 0")
                .set("white-space", "nowrap");

        Paragraph menuLabel = new Paragraph(
                t("MAIN MENU", "منوی اصلی"));

        menuLabel.getStyle()
                .set("color", WHITE)
                .set("font-size", "11px")
                .set("font-weight", "bold")
                .set("letter-spacing", "2px")
                .set("margin", "0 0 5px 10px");

        sidebar.add(
                logo,
                menuLabel,
                createMenuButton(
                        t("⌂   Dashboard", "⌂   داشبورد"),
                        true,
                        ""),
                createMenuButton(
                        t("▤   Books", "▤   کتاب‌ها"),
                        false,
                        "books"),
                createMenuButton(
                        t("♙   Members", "♙   اعضا"),
                        false,
                        "members"),
                createMenuButton(
                        t("⇄   Borrow & Return", "⇄   امانت و برگشت"),
                        false,
                        "borrow-return"),
                createMenuButton(
                        t("⚙   Settings", "⚙   تنظیمات"),
                        false,
                        "settings")
        );
    }

    private Button createMenuButton(
            String text,
            boolean active,
            String route) {

        Button button = new Button(text);

        button.setWidthFull();

        button.getStyle()
                .set("background", active ? WHITE : "transparent")
                .set("color", active ? accentColor : WHITE)
                .set("text-align", "left")
                .set("border", "none")
                .set("border-radius", "10px")
                .set("padding", "14px")
                .set("font-size", "14px")
                .set("font-weight", active ? "bold" : "500")
                .set("cursor", "pointer")
                .set("box-sizing", "border-box");

        button.addClickListener(event ->
                getUI().ifPresent(ui -> {

                    closeSidebar();

                    if (route.isEmpty()) {
                        ui.navigate(MainView.class);
                    } else {
                        ui.navigate(route);
                    }
                })
        );

        return button;
    }

    private void createOverlay() {

        overlay.setVisible(false);

        overlay.addClickListener(event -> closeSidebar());
    }

    private void openSidebar() {

        if (!mobileLayout) {
            return;
        }

        sidebarOpen = true;

        sidebar.setVisible(true);
        overlay.setVisible(true);
    }

    private void closeSidebar() {

        sidebarOpen = false;

        if (mobileLayout) {
            sidebar.setVisible(false);
            overlay.setVisible(false);
        }
    }

    // MAIN CONTENT

    private void createMainContent() {

        content.setSizeFull();
        content.setPadding(true);
        content.setSpacing(true);

        content.getStyle()
                .set("background", background)
                .set("padding", "30px")
                .set("overflow-y", "auto")
                .set("overflow-x", "hidden")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        toggleButton = new Button("☰");

        toggleButton.getStyle()
                .set("background", accentColor)
                .set("color", WHITE)
                .set("border-radius", "10px")
                .set("font-size", "20px")
                .set("border", "none")
                .set("flex-shrink", "0")
                .set("cursor", "pointer");

        toggleButton.setVisible(false);

        toggleButton.addClickListener(event -> {

            if (sidebarOpen) {
                closeSidebar();
            } else {
                openSidebar();
            }
        });

        dashboardTitle = new H1(
                t("Library Dashboard", "داشبورد کتابخانه"));

        dashboardTitle.getStyle()
                .set("color", textColor)
                .set("font-size", "30px")
                .set("margin", "0")
                .set("overflow-wrap", "anywhere")
                .set("min-width", "0");

        header = new HorizontalLayout(toggleButton, dashboardTitle);

        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);
        header.setWidthFull();

        header.getStyle()
                .set("flex-wrap", "wrap")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        Paragraph subtitle = new Paragraph(
                t(
                        "Welcome back! Here is your library overview.",
                        "خوش آمدید! اینجا نمای کلی کتابخانه شما است."
                )
        );

        subtitle.getStyle()
                .set("color", mutedColor)
                .set("font-size", "15px")
                .set("overflow-wrap", "anywhere");

        statisticsLayout = createStatistics();

        H2 dueTitle = new H2(
                t("Books Due for Return", "کتاب‌های قابل برگشت"));

        styleSectionTitle(dueTitle);

        Paragraph dueDescription = new Paragraph(
                t(
                        "Members who need to return their borrowed books.",
                        "اعضایی که باید کتاب‌های امانت‌گرفته‌شده را برگردانند."
                )
        );

        styleDescription(dueDescription);

        VerticalLayout dueList = createDueList();

        H2 actionsTitle = new H2(
                t("Quick Actions", "دسترسی سریع"));

        styleSectionTitle(actionsTitle);

        actionsLayout = new HorizontalLayout();

        actionsLayout.setWidthFull();
        actionsLayout.setSpacing(true);

        actionsLayout.getStyle()
                .set("flex-wrap", "wrap")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        Button booksButton = createActionButton(
                t("Manage Books", "مدیریت کتاب‌ها"),
                "books");

        Button membersButton = createActionButton(
                t("Manage Members", "مدیریت اعضا"),
                "members");

        Button borrowButton = createActionButton(
                t("Borrow & Return", "امانت و برگشت"),
                "borrow-return");

        actionsLayout.add(
                booksButton,
                membersButton,
                borrowButton
        );

        content.add(
                header,
                subtitle,
                statisticsLayout,
                dueTitle,
                dueDescription,
                dueList,
                actionsTitle,
                actionsLayout
        );
    }

    // DATABASE STATISTICS

    private HorizontalLayout createStatistics() {

        List<Book> books = bookService.getAllBooks();
        List<Member> members = memberService.getAllMembers();
        List<Borrow> borrows = borrowService.getAllBorrows();

        long totalBooks = books.size();
        long totalMembers = members.size();

        long borrowedBooks = borrows.stream()
                .filter(this::isActiveBorrow)
                .count();

        long availableBooks = books.stream()
                .filter(book ->
                        "Available".equalsIgnoreCase(book.getStatus()))
                .count();

        HorizontalLayout statistics = new HorizontalLayout();

        statistics.setWidthFull();
        statistics.setSpacing(true);

        statistics.getStyle()
                .set("flex-wrap", "wrap")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        VerticalLayout booksCard = createCard(
                t("Total Books", "مجموع کتاب‌ها"),
                String.valueOf(totalBooks),
                BLUE);

        VerticalLayout membersCard = createCard(
                t("Total Members", "مجموع اعضا"),
                String.valueOf(totalMembers),
                "#B4D7CD");

        VerticalLayout borrowedCard = createCard(
                t("Borrowed Books", "کتاب‌های امانتی"),
                String.valueOf(borrowedBooks),
                accentColor);

        VerticalLayout availableCard = createCard(
                t("Available Books", "کتاب‌های موجود"),
                String.valueOf(availableBooks),
                "#8DBFA8");

        statistics.add(
                booksCard,
                membersCard,
                borrowedCard,
                availableCard
        );

        return statistics;
    }

    private VerticalLayout createCard(
            String title,
            String value,
            String borderColor) {

        H2 heading = new H2(title);

        heading.getStyle()
                .set("color", mutedColor)
                .set("font-size", "15px")
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        H1 number = new H1(value);

        number.getStyle()
                .set("color", accentColor)
                .set("font-size", "27px")
                .set("margin", "12px 0 0 0");

        VerticalLayout card = new VerticalLayout(heading, number);

        card.setPadding(true);
        card.setSpacing(false);

        card.getStyle()
                .set("background", cardBackground)
                .set("border", "1px solid " + borderColor)
                .set("border-radius", "14px")
                .set("padding", "16px")
                .set("min-height", "110px")
                .set("box-shadow", "0 4px 12px rgba(38,56,74,0.06)")
                .set("box-sizing", "border-box")
                .set("overflow", "hidden")
                .set("min-width", "0");

        return card;
    }

    // BORROWING INFORMATION

    private boolean isActiveBorrow(Borrow borrow) {

        return borrow.getStatus() != null
                && !borrow.getStatus().equalsIgnoreCase("Returned");
    }

    private VerticalLayout createDueList() {

        VerticalLayout dueList = new VerticalLayout();

        dueList.setPadding(true);
        dueList.setSpacing(true);
        dueList.setWidthFull();

        dueList.getStyle()
                .set("background", cardBackground)
                .set("border-radius", "14px")
                .set("padding", "20px")
                .set("box-shadow", "0 4px 12px rgba(38,56,74,0.06)")
                .set("box-sizing", "border-box")
                .set("overflow", "hidden")
                .set("min-width", "0");

        List<Borrow> activeBorrows = borrowService.getAllBorrows()
                .stream()
                .filter(this::isActiveBorrow)
                .sorted(Comparator.comparing(
                        Borrow::getDueDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(10)
                .toList();

        if (activeBorrows.isEmpty()) {

            Paragraph empty = new Paragraph(
                    t(
                            "No active borrowing records.",
                            "در حال حاضر هیچ کتاب امانت‌گرفته‌شده‌ای وجود ندارد."
                    )
            );

            empty.getStyle().set("color", mutedColor);

            dueList.add(empty);

            return dueList;
        }

        for (Borrow borrow : activeBorrows) {

            String status = "Due Soon";

            if (borrow.getDueDate() != null
                    && borrow.getDueDate().isBefore(LocalDate.now())) {

                status = "Overdue";
            }

            dueList.add(createDueRow(
                    borrow.getMemberName(),
                    borrow.getBookTitle(),
                    borrow.getDueDate(),
                    status
            ));
        }

        return dueList;
    }

    private HorizontalLayout createDueRow(
            String member,
            String book,
            LocalDate dueDate,
            String status) {

        VerticalLayout information = new VerticalLayout();

        information.setPadding(false);
        information.setSpacing(false);

        information.getStyle()
                .set("min-width", "0")
                .set("flex", "1 1 180px");

        H3 memberName = new H3(
                member != null ? member : "-");

        memberName.getStyle()
                .set("color", textColor)
                .set("font-size", "15px")
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        Paragraph bookName = new Paragraph(
                (book != null ? book : "-")
                        + " | "
                        + t("Due date: ", "تاریخ برگشت: ")
                        + (dueDate != null ? dueDate.toString() : "-")
        );

        bookName.getStyle()
                .set("color", mutedColor)
                .set("font-size", "13px")
                .set("margin", "5px 0 0 0")
                .set("overflow-wrap", "anywhere");

        information.add(memberName, bookName);

        String displayStatus = status.equals("Overdue")
                ? t("Overdue", "با تأخیر")
                : t("Due Soon", "نزدیک به موعد");

        Paragraph statusText = new Paragraph(displayStatus);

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

        HorizontalLayout row =
                new HorizontalLayout(information, statusText);

        row.setWidthFull();
        row.setAlignItems(Alignment.CENTER);

        row.getStyle()
                .set("border-bottom", "1px solid #EEEEEE")
                .set("padding", "10px 0")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap")
                .set("gap", "8px")
                .set("min-width", "0");

        return row;
    }

    // QUICK ACTIONS

    private Button createActionButton(
            String text,
            String route) {

        Button button = new Button(text);

        button.setWidthFull();
        button.setMinWidth("0");

        button.getStyle()
                .set("background", accentColor)
                .set("color", WHITE)
                .set("border", "none")
                .set("border-radius", "9px")
                .set("padding", "12px 14px")
                .set("font-size", "13px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("box-sizing", "border-box")
                .set("white-space", "normal")
                .set("overflow-wrap", "anywhere");

        button.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(route))
        );

        return button;
    }

    // COMMON STYLES

    private void styleSectionTitle(H2 title) {

        title.getStyle()
                .set("color", textColor)
                .set("font-size", "21px")
                .set("margin-bottom", "0")
                .set("overflow-wrap", "anywhere");
    }

    private void styleDescription(Paragraph description) {

        description.getStyle()
                .set("color", mutedColor)
                .set("font-size", "14px")
                .set("margin-top", "0")
                .set("overflow-wrap", "anywhere");
    }
}
