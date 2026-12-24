
package com.example;

import java.util.List;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route("settings")
public class SettingsView extends VerticalLayout {

    private static final String CREAM = "#FFEEB3";
    private static final String BLUE = "#8EA8C3";
    private static final String ORANGE = "#F47321";
    private static final String DARK = "#26384A";

    private final LibrarySettingsService settingsService;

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

    private HorizontalLayout header;
    private HorizontalLayout actions;

    private String currentTheme = "Light";
    private String currentAccent = ORANGE;
    private int currentFontSize = 16;

    public SettingsView(LibrarySettingsService settingsService) {

        this.settingsService = settingsService;

        loadAppearance();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("padding", "30px")
                .set("font-family", "Arial, sans-serif")
                .set("overflow", "auto")
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        createForm();

        loadSettingsFromDatabase();

        addAppearanceListeners();

        applyAppearance();
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);

        event.getUI().getPage().retrieveExtendedClientDetails(
                details -> applyResponsiveLayout(
                        details.getWindowInnerWidth()
                )
        );

        event.getUI().getPage().addBrowserWindowResizeListener(
                resizeEvent -> applyResponsiveLayout(resizeEvent.getWidth())
        );
    }

    // RESPONSIVE LAYOUT

    private void applyResponsiveLayout(int width) {

        boolean mobile = width < 600;
        boolean tablet = width >= 600 && width < 1024;

        getStyle().set(
                "padding",
                mobile ? "12px" : tablet ? "20px" : "30px"
        );

        if (header != null) {
            header.setFlexWrap(FlexComponent.FlexWrap.WRAP);
            header.setAlignItems(FlexComponent.Alignment.CENTER);
        }

        if (actions != null) {
            actions.setFlexWrap(FlexComponent.FlexWrap.WRAP);
            actions.setWidthFull();

            if (mobile) {
                resetButton.setWidthFull();
                saveButton.setWidthFull();
            } else {
                resetButton.setWidth(null);
                saveButton.setWidth(null);
            }
        }

        if (generalCard != null) {
            generalCard.setWidthFull();
        }

        if (adminCard != null) {
            adminCard.setWidthFull();
        }

        if (borrowingCard != null) {
            borrowingCard.setWidthFull();
        }
    }

    // CREATE FORM

    private void createForm() {

        Button backButton = new Button("← Dashboard");

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(MainView.class))
        );

        pageTitle = new H1("Settings");

        pageTitle.getStyle()
                .set("margin", "0")
                .set("font-size", "clamp(22px, 4vw, 32px)");

        header = new HorizontalLayout(backButton, pageTitle);

        header.setAlignItems(Alignment.CENTER);
        header.setSpacing(true);
        header.setWidthFull();
        header.setFlexWrap(FlexComponent.FlexWrap.WRAP);

        subtitle = new Paragraph(
                "Manage your library system preferences."
        );

        // GENERAL SETTINGS

        generalTitle = createSectionTitle("General Settings");

        libraryName = new TextField("Library Name");
        libraryName.setWidthFull();

        language = new ComboBox<>("Language");
        language.setItems("English", "Dari", "Pashto");
        language.setWidthFull();

        theme = new ComboBox<>("Appearance Theme");
        theme.setItems("Light", "Dark");
        theme.setWidthFull();

        accentColor = new ComboBox<>("Primary Color");
        accentColor.setItems(
                "Orange", "Blue", "Green", "Purple", "Red"
        );
        accentColor.setWidthFull();

        fontSize = new IntegerField("Font Size (px)");
        fontSize.setMin(12);
        fontSize.setMax(24);
        fontSize.setStepButtonsVisible(true);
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
        adminName.setWidthFull();

        adminEmail = new EmailField("Email Address");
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

        borrowingTitle = createSectionTitle("Borrowing Settings");

        loanDays = new IntegerField("Loan Duration (Days)");
        loanDays.setMin(1);
        loanDays.setMax(365);
        loanDays.setWidthFull();

        fineAmount = new IntegerField("Fine Per Overdue Day");
        fineAmount.setMin(0);
        fineAmount.setWidthFull();

        maxBooks = new IntegerField("Maximum Books Per Member");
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

        saveButton = new Button(
                "Save Settings",
                event -> saveSettings()
        );

        resetButton = new Button(
                "Reset Defaults",
                event -> resetSettings()
        );

        actions = new HorizontalLayout(resetButton, saveButton);

        actions.setAlignItems(Alignment.CENTER);
        actions.setSpacing(true);
        actions.setFlexWrap(FlexComponent.FlexWrap.WRAP);

        add(
                header,
                subtitle,
                generalCard,
                adminCard,
                borrowingCard,
                actions
        );
    }

    // LOAD DATABASE SETTINGS

    private void loadSettingsFromDatabase() {

        List<LibrarySettings> settingsList =
                settingsService.getAllSettings();

        if (settingsList.isEmpty()) {
            setDefaultValues();
            return;
        }

        LibrarySettings saved = settingsList.get(0);

        libraryName.setValue(valueOrDefault(
                saved.getLibraryName(), "NEDA LIBRARY"
        ));

        language.setValue(valueOrDefault(
                saved.getLanguage(), "English"
        ));

        adminName.setValue(valueOrDefault(
                saved.getAdminName(), "Library Administrator"
        ));

        adminEmail.setValue(valueOrDefault(
                saved.getAdminEmail(), "admin@example.com"
        ));

        phoneNumber.setValue(valueOrDefault(
                saved.getPhoneNumber(), ""
        ));

        loanDays.setValue(
                saved.getLoanDays() != null ? saved.getLoanDays() : 14
        );

        fineAmount.setValue(
                saved.getFineAmount() != null ? saved.getFineAmount() : 5
        );

        maxBooks.setValue(
                saved.getMaxBooks() != null ? saved.getMaxBooks() : 3
        );

        currentTheme = valueOrDefault(saved.getTheme(), "Light");
        currentAccent = valueOrDefault(saved.getAccentColor(), ORANGE);

        currentFontSize = saved.getFontSize() != null
                ? saved.getFontSize() : 16;

        theme.setValue(currentTheme);
        accentColor.setValue(getAccentName(currentAccent));
        fontSize.setValue(currentFontSize);
    }

    private String valueOrDefault(
            String value,
            String defaultValue) {

        return value != null ? value : defaultValue;
    }

    // DEFAULT VALUES

    private void setDefaultValues() {

        libraryName.setValue("NEDA LIBRARY");
        language.setValue("English");

        adminName.setValue("Library Administrator");
        adminEmail.setValue("admin@example.com");
        phoneNumber.clear();

        loanDays.setValue(14);
        fineAmount.setValue(5);
        maxBooks.setValue(3);

        currentTheme = "Light";
        currentAccent = ORANGE;
        currentFontSize = 16;

        theme.setValue("Light");
        accentColor.setValue("Orange");
        fontSize.setValue(16);
    }

    // APPEARANCE LISTENERS

    private void addAppearanceListeners() {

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
                .set("box-sizing", "border-box")
                .set("min-width", "0");

        return card;
    }

    // COLOR CONVERSION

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

    private String getAccentName(String color) {

        if (color == null) return "Orange";

        if (color.equalsIgnoreCase("#3B82F6")) return "Blue";
        if (color.equalsIgnoreCase("#16A34A")) return "Green";
        if (color.equalsIgnoreCase("#9333EA")) return "Purple";
        if (color.equalsIgnoreCase("#DC2626")) return "Red";

        return "Orange";
    }

    // APPLY APPEARANCE

    private void applyAppearance() {

        boolean dark = "Dark".equalsIgnoreCase(currentTheme);

        String background = dark ? "#111827" : CREAM;
        String cardBackground = dark ? "#1F2937" : "#FFFFFF";
        String textColor = dark ? "#F9FAFB" : DARK;
        String mutedColor = dark ? "#CBD5E1" : "#64748B";

        getStyle()
                .set("background", background)
                .set("color", textColor);

        pageTitle.getStyle()
                .set("color", textColor)
                .set("font-size", "clamp(22px, 4vw, " +
                        (currentFontSize + 14) + "px)");

        subtitle.getStyle()
                .set("color", mutedColor)
                .set("font-size", currentFontSize + "px");

        styleCard(generalCard, cardBackground);
        styleCard(adminCard, cardBackground);
        styleCard(borrowingCard, cardBackground);

        styleSection(generalTitle, textColor);
        styleSection(adminTitle, textColor);
        styleSection(borrowingTitle, textColor);

        styleField(libraryName, textColor);
        styleField(adminName, textColor);
        styleField(adminEmail, textColor);
        styleField(phoneNumber, textColor);

        styleField(loanDays, textColor);
        styleField(fineAmount, textColor);
        styleField(maxBooks, textColor);

        styleField(language, textColor);
        styleField(theme, textColor);
        styleField(accentColor, textColor);
        styleField(fontSize, textColor);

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

    private void styleField(Component field, String color) {

        field.getElement().getStyle()
                .set("color", color)
                .set("font-size", currentFontSize + "px");
    }

    // SAVE SETTINGS

    private void saveSettings() {

        if (libraryName.isEmpty()
                || adminName.isEmpty()
                || adminEmail.isEmpty()
                || adminEmail.isInvalid()
                || language.getValue() == null
                || theme.getValue() == null
                || accentColor.getValue() == null
                || loanDays.getValue() == null
                || fineAmount.getValue() == null
                || maxBooks.getValue() == null
                || fontSize.getValue() == null) {

            Notification.show(
                    "Please complete all required fields correctly."
            );
            return;
        }

        try {

            List<LibrarySettings> settingsList =
                    settingsService.getAllSettings();

            LibrarySettings saved = settingsList.isEmpty()
                    ? new LibrarySettings()
                    : settingsList.get(0);

            saved.setLibraryName(libraryName.getValue());
            saved.setLanguage(language.getValue());
            saved.setTheme(currentTheme);
            saved.setAccentColor(currentAccent);
            saved.setFontSize(currentFontSize);

            saved.setAdminName(adminName.getValue());
            saved.setAdminEmail(adminEmail.getValue());
            saved.setPhoneNumber(phoneNumber.getValue());

            saved.setLoanDays(loanDays.getValue());
            saved.setFineAmount(fineAmount.getValue());
            saved.setMaxBooks(maxBooks.getValue());

            settingsService.saveSettings(saved);

            saveAppearance();

            Notification.show("Settings saved successfully!");

            getUI().ifPresent(ui -> ui.navigate(MainView.class));

        } catch (Exception e) {

            Notification.show(
                    "Error saving settings: " + e.getMessage(),
                    5000,
                    Notification.Position.MIDDLE
            );
        }
    }

    // SESSION

    private void saveAppearance() {

        VaadinSession session = VaadinSession.getCurrent();

        if (session == null) return;

        session.setAttribute("libraryTheme", currentTheme);
        session.setAttribute("libraryAccent", currentAccent);
        session.setAttribute("libraryFontSize", currentFontSize);
    }

    private void loadAppearance() {

        VaadinSession session = VaadinSession.getCurrent();

        if (session == null) return;

        Object savedTheme = session.getAttribute("libraryTheme");
        Object savedAccent = session.getAttribute("libraryAccent");
        Object savedFontSize = session.getAttribute("libraryFontSize");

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

    // RESET

    private void resetSettings() {

        setDefaultValues();

        applyAppearance();

        saveSettings();
    }
}
