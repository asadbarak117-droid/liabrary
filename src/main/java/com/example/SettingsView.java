
package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.router.Route;

@Route("settings")
public class SettingsView extends VerticalLayout {

    private static final String CREAM = "#FFEEB3";
    private static final String BLUE = "#8EA8C3";
    private static final String ORANGE = "#F47321";
    private static final String DARK = "#26384A";

    private TextField libraryName;
    private TextField adminName;
    private EmailField adminEmail;
    private TextField phoneNumber;

    private IntegerField loanDays;
    private IntegerField fineAmount;
    private IntegerField maxBooks;

    private ComboBox<String> language;
    private ComboBox<String> theme;
    private ComboBox<String> accentColor;
    private IntegerField fontSize;

    private H1 pageTitle;
    private Paragraph subtitle;

    private VerticalLayout generalCard;
    private VerticalLayout adminCard;
    private VerticalLayout borrowingCard;

    private H2 generalTitle;
    private H2 adminTitle;
    private H2 borrowingTitle;

    private Button saveButton;
    private Button resetButton;

    private String currentTheme = "Light";
    private String currentAccent = ORANGE;
    private int currentFontSize = 16;

    public SettingsView() {

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("padding", "30px")
                .set("font-family", "Arial")
                .set("overflow", "auto")
                .set("box-sizing", "border-box");

        // LOAD SAVED APPEARANCE
        loadAppearance();

        // HEADER
        Button backButton = new Button("← Dashboard");

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(MainView.class))
        );

        pageTitle = new H1("Settings");

        pageTitle.getStyle()
                .set("font-size", "30px")
                .set("margin", "0");

        HorizontalLayout header =
                new HorizontalLayout(backButton, pageTitle);

        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);
        header.setWidthFull();

        subtitle = new Paragraph(
                "Manage your library system preferences."
        );

        // GENERAL SETTINGS
        generalTitle = createSectionTitle("General Settings");

        libraryName = new TextField("Library Name");
        libraryName.setValue("NEDA LIBRARY");
        libraryName.setWidthFull();

        language = new ComboBox<>("Language");
        language.setItems("English", "Dari", "Pashto");
        language.setValue("English");
        language.setWidthFull();

        theme = new ComboBox<>("Appearance Theme");
        theme.setItems("Light", "Dark");
        theme.setWidthFull();
        theme.setValue(currentTheme);

        accentColor = new ComboBox<>("Primary Color");
        accentColor.setItems(
                "Orange",
                "Blue",
                "Green",
                "Purple",
                "Red"
        );
        accentColor.setValue("Orange");
        accentColor.setWidthFull();

        fontSize = new IntegerField("Font Size (px)");
        fontSize.setMin(12);
        fontSize.setMax(24);
        fontSize.setStepButtonsVisible(true);
        fontSize.setValue(currentFontSize);
        fontSize.setWidthFull();

        generalCard = createCard();

        generalCard.add(
                generalTitle,
                libraryName,
                language,
                theme,
                accentColor,
                fontSize
        );

        // ADMIN SETTINGS
        adminTitle = createSectionTitle(
                "Administrator Information"
        );

        adminName = new TextField("Administrator Name");
        adminName.setValue("Library Administrator");
        adminName.setWidthFull();

        adminEmail = new EmailField("Email Address");
        adminEmail.setValue("admin@example.com");
        adminEmail.setWidthFull();

        phoneNumber = new TextField("Phone Number");
        phoneNumber.setPlaceholder("Enter phone number");
        phoneNumber.setWidthFull();

        adminCard = createCard();

        adminCard.add(
                adminTitle,
                adminName,
                adminEmail,
                phoneNumber
        );

        // BORROWING SETTINGS
        borrowingTitle = createSectionTitle(
                "Borrowing Settings"
        );

        loanDays = new IntegerField("Loan Duration (Days)");
        loanDays.setValue(14);
        loanDays.setMin(1);
        loanDays.setMax(365);
        loanDays.setWidthFull();

        fineAmount = new IntegerField("Fine Per Overdue Day");
        fineAmount.setValue(5);
        fineAmount.setMin(0);
        fineAmount.setWidthFull();

        maxBooks = new IntegerField(
                "Maximum Books Per Member"
        );
        maxBooks.setValue(3);
        maxBooks.setMin(1);
        maxBooks.setMax(100);
        maxBooks.setWidthFull();

        borrowingCard = createCard();

        borrowingCard.add(
                borrowingTitle,
                loanDays,
                fineAmount,
                maxBooks
        );

        // BUTTONS
        saveButton = new Button("Save Settings");
        resetButton = new Button("Reset Defaults");

        saveButton.addClickListener(event -> saveSettings());
        resetButton.addClickListener(event -> resetSettings());

        HorizontalLayout actions =
                new HorizontalLayout(resetButton, saveButton);

        actions.setAlignItems(Alignment.CENTER);

        add(
                header,
                subtitle,
                generalCard,
                adminCard,
                borrowingCard,
                actions
        );

        // APPLY APPEARANCE IMMEDIATELY
        theme.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                currentTheme = event.getValue();
                applyAppearance();
            }
        });

        accentColor.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                currentAccent = getAccentColor(event.getValue());
                applyAppearance();
            }
        });

        fontSize.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                currentFontSize = event.getValue();
                applyAppearance();
            }
        });

        applyAppearance();
    }

    // SECTION TITLE
    private H2 createSectionTitle(String text) {

        H2 title = new H2(text);

        title.getStyle()
                .set("font-size", "21px")
                .set("margin", "0 0 10px 0");

        return title;
    }

    // CARD DESIGN
    private VerticalLayout createCard() {

        VerticalLayout card = new VerticalLayout();

        card.setPadding(true);
        card.setSpacing(true);
        card.setWidthFull();

        card.getStyle()
                .set("border-radius", "14px")
                .set("padding", "22px")
                .set("box-shadow",
                        "0 4px 12px rgba(38,56,74,0.08)")
                .set("box-sizing", "border-box");

        return card;
    }

    // CHANGE PRIMARY COLOR
    private String getAccentColor(String color) {

        switch (color) {
            case "Blue":
                return "#3B82F6";

            case "Green":
                return "#16A34A";

            case "Purple":
                return "#9333EA";

            case "Red":
                return "#DC2626";

            default:
                return ORANGE;
        }
    }

    // APPLY THEME, COLOR AND FONT SIZE
    private void applyAppearance() {

        boolean dark = "Dark".equals(currentTheme);

        String background = dark ? "#111827" : CREAM;
        String cardBackground = dark ? "#1F2937" : "#FFFFFF";
        String textColor = dark ? "#F9FAFB" : DARK;
        String mutedColor = dark ? "#CBD5E1" : "#64748B";

        getStyle()
                .set("background", background)
                .set("color", textColor);

        pageTitle.getStyle()
                .set("color", textColor)
                .set("font-size", (currentFontSize + 14) + "px");

        subtitle.getStyle()
                .set("color", mutedColor)
                .set("font-size", currentFontSize + "px");

        styleCard(generalCard, cardBackground);
        styleCard(adminCard, cardBackground);
        styleCard(borrowingCard, cardBackground);

        styleSection(generalTitle, textColor);
        styleSection(adminTitle, textColor);
        styleSection(borrowingTitle, textColor);

        // INPUT TEXT SIZE
        styleField(libraryName, textColor, currentFontSize);
        styleField(adminName, textColor, currentFontSize);
        styleField(adminEmail, textColor, currentFontSize);
        styleField(phoneNumber, textColor, currentFontSize);

        styleField(loanDays, textColor, currentFontSize);
        styleField(fineAmount, textColor, currentFontSize);
        styleField(maxBooks, textColor, currentFontSize);

        styleField(language, textColor, currentFontSize);
        styleField(theme, textColor, currentFontSize);
        styleField(accentColor, textColor, currentFontSize);
        styleField(fontSize, textColor, currentFontSize);

        saveButton.getStyle()
                .set("background", currentAccent)
                .set("color", "#FFFFFF")
                .set("border", "none")
                .set("border-radius", "9px")
                .set("padding", "12px 25px")
                .set("font-weight", "bold")
                .set("font-size", currentFontSize + "px");

        resetButton.getStyle()
                .set("background", dark ? "#374151" : BLUE)
                .set("color", dark ? "#FFFFFF" : DARK)
                .set("border", "none")
                .set("border-radius", "9px")
                .set("padding", "12px 25px")
                .set("font-size", currentFontSize + "px");

    }

    private void styleCard(
            VerticalLayout card,
            String background) {

        card.getStyle()
                .set("background", background)
                .set("border", "1px solid " + currentAccent);
    }

    private void styleSection(H2 title, String color) {

        title.getStyle()
                .set("color", color)
                .set("font-size", (currentFontSize + 5) + "px");
    }

    private void styleField(
            com.vaadin.flow.component.Component field,
            String color,
            int size) {

        field.getElement().getStyle()
                .set("color", color)
                .set("font-size", size + "px");
    }

    // SAVE SETTINGS
    private void saveSettings() {

        if (libraryName.isEmpty()
                || adminName.isEmpty()
                || adminEmail.isEmpty()
                || adminEmail.isInvalid()
                || loanDays.getValue() == null
                || fineAmount.getValue() == null
                || maxBooks.getValue() == null
                || fontSize.getValue() == null) {

            Notification.show(
                    "Please complete all required fields correctly."
            );

            return;
        }

        // Save appearance in current user session
        saveAppearance();

        Notification.show("Settings saved successfully!");
    }

    // SAVE APPEARANCE IN SESSION
    private void saveAppearance() {

        VaadinSession.getCurrent().setAttribute(
                "libraryTheme",
                currentTheme
        );

        VaadinSession.getCurrent().setAttribute(
                "libraryAccent",
                currentAccent
        );

        VaadinSession.getCurrent().setAttribute(
                "libraryFontSize",
                currentFontSize
        );
    }



private void loadAppearance() {

    VaadinSession session = VaadinSession.getCurrent();

    if (session == null) {
        return;
    }

    Object savedTheme =
            session.getAttribute("libraryTheme");

    Object savedAccent =
            session.getAttribute("libraryAccent");

    Object savedFontSize =
            session.getAttribute("libraryFontSize");

    if (savedTheme instanceof String) {
        currentTheme = (String) savedTheme;
    }

    if (savedAccent instanceof String) {
        currentAccent = (String) savedAccent;
    }

    if (savedFontSize instanceof Integer) {
        currentFontSize = (Integer) savedFontSize;
    }
}

    // RESET SETTINGS
    private void resetSettings() {

        libraryName.setValue("NEDA LIBRARY");
        adminName.setValue("Library Administrator");
        adminEmail.setValue("admin@example.com");
        phoneNumber.clear();

        loanDays.setValue(14);
        fineAmount.setValue(5);
        maxBooks.setValue(3);

        language.setValue("English");
        theme.setValue("Light");
        accentColor.setValue("Orange");
        fontSize.setValue(16);

        currentTheme = "Light";
        currentAccent = ORANGE;
        currentFontSize = 16;

        saveAppearance();
        applyAppearance();

        Notification.show("Default settings restored.");
    }
}
