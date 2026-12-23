
package com.example;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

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

    private static final String CREAM = "#FFEEB3";
    private static final String BLUE = "#8EA8C3";
    private static final String DARK = "#26384A";
    private static final String MUTED = "#64748B";
    private static final String WHITE = "#FFFFFF";

    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final LibrarySettingsService settingsService;

    private boolean sidebarOpen = true;

    private final VerticalLayout sidebar = new VerticalLayout();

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
                .set("overflow", "hidden");

        createSidebar();

        VerticalLayout content = createMainContent();

        add(sidebar, content);
        setFlexGrow(1, content);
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

        boolean dark =
                "Dark".equalsIgnoreCase(currentTheme);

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
                .set("flex-shrink", "0");

        H2 logo = new H2("📚 NEDA LIBRARY");

        logo.getStyle()
                .set("color", WHITE)
                .set("font-size", "21px")
                .set("font-weight", "bold")
                .set("margin", "0 0 30px 0");

        Paragraph menuLabel = new Paragraph(
                t("MAIN MENU", "منوی اصلی")
        );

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
                        ""
                ),
                createMenuButton(
                        t("▤   Books", "▤   کتاب‌ها"),
                        false,
                        "books"
                ),
                createMenuButton(
                        t("♙   Members", "♙   اعضا"),
                        false,
                        "members"
                ),
                createMenuButton(
                        t("⇄   Borrow & Return", "⇄   امانت و برگشت"),
                        false,
                        "borrow-return"
                ),
                createMenuButton(
                        t("⚙   Settings", "⚙   تنظیمات"),
                        false,
                        "settings"
                )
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

    // MAIN CONTENT

    private VerticalLayout createMainContent() {

        VerticalLayout content = new VerticalLayout();

        content.setSizeFull();
        content.setPadding(true);
        content.setSpacing(true);

        content.getStyle()
                .set("background", background)
                .set("padding", "30px")
                .set("overflow", "auto")
                .set("box-sizing", "border-box");

        Button toggleButton = new Button("☰");

        toggleButton.getStyle()
                .set("background", accentColor)
                .set("color", WHITE)
                .set("border-radius", "10px")
                .set("font-size", "20px")
                .set("border", "none");

        toggleButton.addClickListener(event -> {
            sidebarOpen = !sidebarOpen;
            sidebar.setVisible(sidebarOpen);
        });

        H1 title = new H1(
                t("Library Dashboard", "داشبورد کتابخانه")
        );

        title.getStyle()
                .set("color", textColor)
                .set("font-size", "30px")
                .set("margin", "0");

        HorizontalLayout header =
                new HorizontalLayout(toggleButton, title);

        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);
        header.setWidthFull();

        Paragraph subtitle = new Paragraph(
                t(
                        "Welcome back! Here is your library overview.",
                        "خوش آمدید! اینجا نمای کلی کتابخانه شما است."
                )
        );

        subtitle.getStyle()
                .set("color", mutedColor)
                .set("font-size", "15px");

        HorizontalLayout statistics = createStatistics();

        H2 dueTitle = new H2(
                t("Books Due for Return", "کتاب‌های قابل برگشت")
        );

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
                t("Quick Actions", "دسترسی سریع")
        );

        styleSectionTitle(actionsTitle);

        HorizontalLayout actions = new HorizontalLayout();

        actions.setWidthFull();
        actions.setSpacing(true);

        Button booksButton = createActionButton(
                t("Manage Books", "مدیریت کتاب‌ها"),
                "books"
        );

        Button membersButton = createActionButton(
                t("Manage Members", "مدیریت اعضا"),
                "members"
        );

        Button borrowButton = createActionButton(
                t("Borrow & Return", "امانت و برگشت"),
                "borrow-return"
        );

        actions.add(booksButton, membersButton, borrowButton);

        actions.setFlexGrow(1, booksButton);
        actions.setFlexGrow(1, membersButton);
        actions.setFlexGrow(1, borrowButton);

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

        return content;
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
                        "Available".equalsIgnoreCase(book.getStatus())
                )
                .count();

        HorizontalLayout statistics = new HorizontalLayout();

        statistics.setWidthFull();
        statistics.setSpacing(true);

        VerticalLayout booksCard = createCard(
                t("Total Books", "مجموع کتاب‌ها"),
                String.valueOf(totalBooks),
                BLUE
        );

        VerticalLayout membersCard = createCard(
                t("Total Members", "مجموع اعضا"),
                String.valueOf(totalMembers),
                "#B4D7CD"
        );

        VerticalLayout borrowedCard = createCard(
                t("Borrowed Books", "کتاب‌های امانتی"),
                String.valueOf(borrowedBooks),
                accentColor
        );

        VerticalLayout availableCard = createCard(
                t("Available Books", "کتاب‌های موجود"),
                String.valueOf(availableBooks),
                "#8DBFA8"
        );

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
            String borderColor) {

        H2 heading = new H2(title);

        heading.getStyle()
                .set("color", mutedColor)
                .set("font-size", "15px")
                .set("margin", "0");

        H1 number = new H1(value);

        number.getStyle()
                .set("color", accentColor)
                .set("font-size", "30px")
                .set("margin", "12px 0 0 0");

        VerticalLayout card =
                new VerticalLayout(heading, number);

        card.setPadding(true);
        card.setSpacing(false);
        card.setMinWidth("150px");

        card.getStyle()
                .set("background", cardBackground)
                .set("border", "1px solid " + borderColor)
                .set("border-radius", "14px")
                .set("padding", "20px")
                .set("box-shadow",
                        "0 4px 12px rgba(38,56,74,0.06)")
                .set("box-sizing", "border-box");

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
                .set("box-shadow",
                        "0 4px 12px rgba(38,56,74,0.06)")
                .set("box-sizing", "border-box");

        List<Borrow> activeBorrows = borrowService.getAllBorrows()
                .stream()
                .filter(this::isActiveBorrow)
                .sorted(Comparator.comparing(
                        Borrow::getDueDate,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .limit(10)
                .toList();

        if (activeBorrows.isEmpty()) {

            Paragraph empty = new Paragraph(
                    t(
                            "No active borrowing records.",
                            "در حال حاضر کتاب امانت‌گرفته‌شده‌ای وجود ندارد."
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

        H3 memberName = new H3(
                member != null ? member : "-"
        );

        memberName.getStyle()
                .set("color", textColor)
                .set("font-size", "15px")
                .set("margin", "0");

        Paragraph bookName = new Paragraph(
                (book != null ? book : "-")
                        + " | "
                        + t("Due date: ", "تاریخ برگشت: ")
                        + (dueDate != null ? dueDate.toString() : "-")
        );

        bookName.getStyle()
                .set("color", mutedColor)
                .set("font-size", "13px")
                .set("margin", "5px 0 0 0");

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
                .set("box-sizing", "border-box");

        return row;
    }

    // QUICK ACTIONS

    private Button createActionButton(
            String text,
            String route) {

        Button button = new Button(text);

        button.setWidth("180px");
button.setMinWidth("180px");
        button.getStyle()
                .set("background", accentColor)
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

    // COMMON STYLES

    private void styleSectionTitle(H2 title) {

        title.getStyle()
                .set("color", textColor)
                .set("font-size", "21px")
                .set("margin-bottom", "0");
    }

    private void styleDescription(Paragraph description) {

        description.getStyle()
                .set("color", mutedColor)
                .set("font-size", "14px")
                .set("margin-top", "0");
    }
}
