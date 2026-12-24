
package com.example;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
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

    private final Dialog mobileMenu = new Dialog();

    private Button toggleButton;
    private H1 dashboardTitle;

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
                .set("min-width", "0")
                .set("box-sizing", "border-box");

        createSidebar();
        createMobileMenu();
        createMainContent();

        add(sidebar, content);

        setFlexGrow(1, content);

        // Important: content uses only the remaining available width.
        content.getStyle()
                .set("flex", "1 1 0")
                .set("width", "0")
                .set("min-width", "0")
                .set("max-width", "100%")
                .set("box-sizing", "border-box");

        content.setHeightFull();
    }

    // RESPONSIVE LAYOUT

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);

        var ui = event.getUI();

        ui.getPage().retrieveExtendedClientDetails(details ->
                applyResponsiveLayout(details.getWindowInnerWidth()));

        ui.getPage().addBrowserWindowResizeListener(resizeEvent ->
                applyResponsiveLayout(resizeEvent.getWidth()));
    }

    private void applyResponsiveLayout(int width) {

        if (dashboardTitle == null || toggleButton == null) {
            return;
        }

        if (width < 600) {

            // PHONE

            sidebar.setVisible(false);

            content.getStyle()
                    .set("padding", width < 380 ? "12px" : "16px")
                    .set("gap", "14px")
                    .set("width", "0")
                    .set("min-width", "0")
                    .set("max-width", "100%");

            dashboardTitle.getStyle()
                    .set("font-size", width < 380 ? "19px" : "22px");

            toggleButton.setVisible(true);

        } else if (width < 1024) {

            // TABLET

            mobileMenu.close();

            sidebar.setVisible(true);
            sidebar.setWidth("210px");

            sidebar.getStyle()
                    .set("width", "210px")
                    .set("min-width", "210px")
                    .set("max-width", "210px")
                    .set("flex-shrink", "0");

            content.getStyle()
                    .set("padding", "20px")
                    .set("gap", "16px")
                    .set("width", "0")
                    .set("min-width", "0");

            dashboardTitle.getStyle()
                    .set("font-size", "25px");

            toggleButton.setVisible(false);

        } else {

            // DESKTOP

            mobileMenu.close();

            sidebar.setVisible(true);
            sidebar.setWidth("250px");

            sidebar.getStyle()
                    .set("width", "250px")
                    .set("min-width", "250px")
                    .set("max-width", "250px")
                    .set("flex-shrink", "0");

            content.getStyle()
                    .set("padding", "30px")
                    .set("gap", "20px")
                    .set("width", "0")
                    .set("min-width", "0");

            dashboardTitle.getStyle()
                    .set("font-size", "30px");

            toggleButton.setVisible(false);
        }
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

        createMenuItems(sidebar);
    }

    private void createMenuItems(VerticalLayout menu) {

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
                .set("letter-spacing", "2px");

        menu.add(
                logo,
                menuLabel,
                createMenuButton(
                        t("⌂   Dashboard", "⌂   داشبورد"), ""),
                createMenuButton(
                        t("▤   Books", "▤   کتاب‌ها"), "books"),
                createMenuButton(
                        t("♙   Members", "♙   اعضا"), "members"),
                createMenuButton(
                        t("⇄   Borrow & Return", "⇄   امانت و برگشت"),
                        "borrow-return"),
                createMenuButton(
                        t("⚙   Settings", "⚙   تنظیمات"), "settings")
        );
    }

    private Button createMenuButton(String text, String route) {

        Button button = new Button(text);

        button.setWidthFull();

        button.getStyle()
                .set("background", "transparent")
                .set("color", WHITE)
                .set("text-align", "left")
                .set("border", "none")
                .set("border-radius", "10px")
                .set("padding", "14px")
                .set("font-size", "14px")
                .set("font-weight", "500")
                .set("cursor", "pointer")
                .set("box-sizing", "border-box")
                .set("white-space", "normal");

        button.addClickListener(event ->
                getUI().ifPresent(ui -> {

                    mobileMenu.close();

                    if (route.isEmpty()) {
                        ui.navigate(MainView.class);
                    } else {
                        ui.navigate(route);
                    }
                })
        );

        return button;
    }

    // MOBILE MENU

    private void createMobileMenu() {

        mobileMenu.setWidth("min(280px, 85vw)");
        mobileMenu.setHeightFull();
        mobileMenu.setModal(true);
        mobileMenu.setDraggable(false);
        mobileMenu.setResizable(false);

        VerticalLayout menu = new VerticalLayout();

        menu.setSizeFull();
        menu.setPadding(true);
        menu.setSpacing(true);

        menu.getStyle()
                .set("background", accentColor)
                .set("padding", "25px 15px")
                .set("box-sizing", "border-box")
                .set("overflow-y", "auto");

        createMenuItems(menu);

        mobileMenu.add(menu);
    }

    // MAIN CONTENT

    private void createMainContent() {

        content.setHeightFull();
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
                .set("cursor", "pointer")
                .set("flex-shrink", "0");

        toggleButton.setVisible(false);

        toggleButton.addClickListener(event -> mobileMenu.open());

        dashboardTitle = new H1(
                t("Library Dashboard", "داشبورد کتابخانه"));

        dashboardTitle.getStyle()
                .set("color", textColor)
                .set("font-size", "30px")
                .set("margin", "0")
                .set("overflow-wrap", "anywhere")
                .set("min-width", "0");

        HorizontalLayout header =
                new HorizontalLayout(toggleButton, dashboardTitle);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        header.getStyle()
                .set("flex-wrap", "wrap")
                .set("gap", "10px")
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
                .set("overflow-wrap", "anywhere")
                .set("max-width", "100%");

        FormLayout statistics = createStatistics();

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

        FormLayout actions = createActions();

        content.add(
                header,
                subtitle,
                statistics,
                dueTitle,
                dueDescription,
                dueList,
                actionsTitle,
                actions
        );
    }

    // STATISTICS

    private FormLayout createStatistics() {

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

        FormLayout statistics = new FormLayout();

        statistics.setWidthFull();

        statistics.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0px", 1),
                new FormLayout.ResponsiveStep("480px", 2),
                new FormLayout.ResponsiveStep("1024px", 4)
        );

        statistics.getStyle()
                .set("gap", "12px")
                .set("width", "100%")
                .set("min-width", "0")
                .set("box-sizing", "border-box");

        statistics.add(
                createCard(
                        t("Total Books", "مجموع کتاب‌ها"),
                        String.valueOf(totalBooks), BLUE),
                createCard(
                        t("Total Members", "مجموع اعضا"),
                        String.valueOf(totalMembers), "#B4D7CD"),
                createCard(
                        t("Borrowed Books", "کتاب‌های امانتی"),
                        String.valueOf(borrowedBooks), accentColor),
                createCard(
                        t("Available Books", "کتاب‌های موجود"),
                        String.valueOf(availableBooks), "#8DBFA8")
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

        card.setWidthFull();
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
                .set("min-width", "0")
                .set("max-width", "100%");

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
                .set("min-width", "0")
                .set("max-width", "100%");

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
        row.setJustifyContentMode(JustifyContentMode.BETWEEN);

        row.getStyle()
                .set("border-bottom", "1px solid #EEEEEE")
                .set("padding", "10px 0")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap")
                .set("gap", "8px")
                .set("min-width", "0")
                .set("max-width", "100%");

        return row;
    }

    // QUICK ACTIONS

    private FormLayout createActions() {

        FormLayout actions = new FormLayout();

        actions.setWidthFull();

        actions.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0px", 1),
                new FormLayout.ResponsiveStep("700px", 3)
        );

        actions.getStyle()
                .set("gap", "12px")
                .set("min-width", "0")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        actions.add(
                createActionButton(
                        t("Manage Books", "مدیریت کتاب‌ها"), "books"),
                createActionButton(
                        t("Manage Members", "مدیریت اعضا"), "members"),
                createActionButton(
                        t("Borrow & Return", "امانت و برگشت"),
                        "borrow-return")
        );

        return actions;
    }

    private Button createActionButton(
            String text,
            String route) {

        Button button = new Button(text);

        button.setWidthFull();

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
