
package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route("members")
public class MemberView extends VerticalLayout {

    private final MemberService memberService;
    private final LibrarySettingsService settingsService;

    private final Grid<Member> grid = new Grid<>(Member.class, false);

    private final H1 totalMembers = new H1("0");
    private final H1 activeMembers = new H1("0");
    private final H1 inactiveMembers = new H1("0");

    private final Dialog memberDialog = new Dialog();

    private final TextField nameField = new TextField();
    private final EmailField emailField = new EmailField();
    private final TextField phoneField = new TextField();

    private final ComboBox<String> membershipField = new ComboBox<>();
    private final ComboBox<String> statusField = new ComboBox<>();

    private Grid.Column<Member> idColumn;
    private Grid.Column<Member> nameColumn;
    private Grid.Column<Member> emailColumn;
    private Grid.Column<Member> phoneColumn;
    private Grid.Column<Member> membershipColumn;
    private Grid.Column<Member> statusColumn;
    private Grid.Column<Member> actionsColumn;

    private HorizontalLayout header;
    private HorizontalLayout statistics;

    private Member editingMember;

    private String language = "English";
    private String accentColor = "#F47321";
    private boolean darkTheme = false;

    public MemberView(
            MemberService memberService,
            LibrarySettingsService settingsService) {

        this.memberService = memberService;
        this.settingsService = settingsService;

        loadSettings();
        applyAppearance();

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        nameField.setLabel(t("Full Name", "نام کامل"));
        emailField.setLabel(t("Email Address", "آدرس ایمیل"));
        phoneField.setLabel(t("Phone Number", "شماره تلفن"));
        membershipField.setLabel(t("Membership Type", "نوع عضویت"));
        statusField.setLabel(t("Status", "وضعیت"));

        nameField.setWidthFull();
        emailField.setWidthFull();
        phoneField.setWidthFull();
        membershipField.setWidthFull();
        statusField.setWidthFull();

        createGrid();

        add(
                createHeader(),
                createSubtitle(),
                createStatistics(),
                createTableTitle(),
                grid
        );

        setFlexGrow(1, grid);

        refreshMembers();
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

    private void applyResponsiveLayout(int width) {

        boolean mobile = width < 600;
        boolean tablet = width >= 600 && width < 1024;

        getStyle().set(
                "padding",
                mobile ? "12px" : tablet ? "20px" : "30px"
        );

        setSpacing(!mobile);

        if (header != null) {
            header.setFlexWrap(FlexComponent.FlexWrap.WRAP);
            header.setAlignItems(FlexComponent.Alignment.CENTER);
        }

        if (statistics != null) {
            statistics.setFlexWrap(FlexComponent.FlexWrap.WRAP);
        }

        if (idColumn != null) {
            idColumn.setVisible(!mobile);
        }

        if (emailColumn != null) {
            emailColumn.setVisible(!mobile);
        }

        if (phoneColumn != null) {
            phoneColumn.setVisible(!mobile);
        }

        if (membershipColumn != null) {
            membershipColumn.setVisible(!mobile);
        }

        if (nameColumn != null) {
            nameColumn.setVisible(true);
        }

        if (statusColumn != null) {
            statusColumn.setVisible(true);
        }

        if (actionsColumn != null) {
            actionsColumn.setVisible(true);
        }

        grid.getStyle().set("min-width", "0");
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
                .set("box-sizing", "border-box");

        grid.getStyle()
                .set("background", cardBackground)
                .set("color", textColor)
                .set("border", "1px solid " + borderColor)
                .set("border-radius", "12px")
                .set("min-width", "0");

        memberDialog.getElement().getStyle()
                .set("background", cardBackground)
                .set("color", textColor);

        totalMembers.getStyle().set("color", accentColor);
        activeMembers.getStyle().set("color", accentColor);
        inactiveMembers.getStyle().set("color", accentColor);
    }

    private HorizontalLayout createHeader() {

        Button backButton = new Button(t("← Dashboard", "← داشبورد"));
        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        H1 pageTitle = new H1(t("Members Management", "مدیریت اعضا"));

        pageTitle.getStyle()
                .set("color", darkTheme ? "#F8FAFC" : "#26384A")
                .set("margin", "0")
                .set("font-size", "clamp(20px, 4vw, 30px)");

        Button addButton = new Button(t("+ Add New Member", "+ افزودن عضو"));
        styleButton(addButton);
        addButton.addClickListener(event -> openAddDialog());

        header = new HorizontalLayout(backButton, pageTitle, addButton);

        header.setWidthFull();
        header.setFlexWrap(FlexComponent.FlexWrap.WRAP);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        header.expand(pageTitle);

        return header;
    }

    private Paragraph createSubtitle() {

        Paragraph subtitle = new Paragraph(
                t(
                        "Manage library members and membership information.",
                        "اعضای کتابخانه و اطلاعات عضویت را مدیریت کنید."
                )
        );

        subtitle.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B");

        return subtitle;
    }

    private HorizontalLayout createStatistics() {

        statistics = new HorizontalLayout();
        statistics.setWidthFull();
        statistics.setFlexWrap(FlexComponent.FlexWrap.WRAP);

        statistics.add(
                createCard(t("Total Members", "مجموع اعضا"), totalMembers),
                createCard(t("Active Members", "اعضای فعال"), activeMembers),
                createCard(t("Inactive Members", "اعضای غیرفعال"), inactiveMembers)
        );

        return statistics;
    }

    private VerticalLayout createCard(String heading, H1 number) {

        H2 title = new H2(heading);

        title.getStyle()
                .set("color", darkTheme ? "#CBD5E1" : "#64748B")
                .set("font-size", "15px");

        number.getStyle()
                .set("color", accentColor)
                .set("font-size", "28px")
                .set("margin", "0");

        VerticalLayout card = new VerticalLayout(title, number);

        card.setPadding(true);
        card.setSpacing(false);
        card.setFlexGrow(1);

        card.getStyle()
                .set("background", darkTheme ? "#1E293B" : "white")
                .set("border", "1px solid " + (darkTheme ? "#334155" : "#B4D7CD"))
                .set("border-radius", "12px")
                .set("padding", "16px")
                .set("box-sizing", "border-box")
                .set("min-width", "180px");

        return card;
    }

    private H2 createTableTitle() {

        H2 title = new H2(t("All Members", "تمام اعضا"));

        title.getStyle()
                .set("color", darkTheme ? "#F8FAFC" : "#26384A")
                .set("font-size", "20px");

        return title;
    }

    private void createGrid() {

        idColumn = grid.addColumn(Member::getId)
                .setHeader(t("Member ID", "شناسه عضو"))
                .setAutoWidth(true);

        nameColumn = grid.addColumn(Member::getFullName)
                .setHeader(t("Full Name", "نام کامل"))
                .setAutoWidth(true)
                .setFlexGrow(1);

        emailColumn = grid.addColumn(Member::getEmail)
                .setHeader(t("Email", "ایمیل"))
                .setAutoWidth(true);

        phoneColumn = grid.addColumn(Member::getPhone)
                .setHeader(t("Phone", "تلفن"))
                .setAutoWidth(true);

        membershipColumn = grid.addColumn(Member::getMembership)
                .setHeader(t("Membership", "عضویت"))
                .setAutoWidth(true);

        statusColumn = grid.addColumn(Member::getStatus)
                .setHeader(t("Status", "وضعیت"))
                .setAutoWidth(true);

        actionsColumn = grid.addComponentColumn(member -> {

            Button editButton = new Button(t("Edit", "ویرایش"));
            styleButton(editButton);
            editButton.addClickListener(event -> openEditDialog(member));

            Button deleteButton = new Button(t("Delete", "حذف"));
            deleteButton.getStyle()
                    .set("background", "#DC2626")
                    .set("color", "white")
                    .set("border-radius", "6px");

            deleteButton.addClickListener(event -> confirmDelete(member));

            HorizontalLayout actions = new HorizontalLayout(
                    editButton,
                    deleteButton
            );

            actions.setSpacing(true);
            actions.setFlexWrap(FlexComponent.FlexWrap.WRAP);

            return actions;

        }).setHeader(t("Actions", "عملیات"));

        grid.setWidthFull();
        grid.setAllRowsVisible(false);
    }

    private void configureFields() {

        membershipField.setItems("Basic", "Standard", "Premium");
        statusField.setItems("Active", "Inactive");
    }

    private void openAddDialog() {

        editingMember = null;
        memberDialog.removeAll();

        nameField.clear();
        emailField.clear();
        phoneField.clear();

        configureFields();

        membershipField.setValue("Standard");
        statusField.setValue("Active");

        showMemberForm(
                t("Add New Member", "افزودن عضو جدید"),
                t("Save Member", "ذخیره عضو")
        );
    }

    private void openEditDialog(Member member) {

        editingMember = member;
        memberDialog.removeAll();

        configureFields();

        nameField.setValue(member.getFullName() == null ? "" : member.getFullName());
        emailField.setValue(member.getEmail() == null ? "" : member.getEmail());
        phoneField.setValue(member.getPhone() == null ? "" : member.getPhone());

        membershipField.setValue(member.getMembership());
        statusField.setValue(member.getStatus());

        showMemberForm(
                t("Edit Member", "ویرایش عضو"),
                t("Update Member", "به‌روزرسانی عضو")
        );
    }

    private void showMemberForm(String headingText, String buttonText) {

        H2 heading = new H2(headingText);

        Button saveButton = new Button(buttonText);
        styleButton(saveButton);
        saveButton.addClickListener(event -> saveMember());

        Button cancelButton = new Button(t("Cancel", "لغو"));
        cancelButton.addClickListener(event -> memberDialog.close());

        HorizontalLayout buttons = new HorizontalLayout(
                saveButton,
                cancelButton
        );

        buttons.setWidthFull();
        buttons.setFlexWrap(FlexComponent.FlexWrap.WRAP);

        VerticalLayout form = new VerticalLayout(
                heading,
                nameField,
                emailField,
                phoneField,
                membershipField,
                statusField,
                buttons
        );

        form.setWidthFull();
        form.setPadding(true);
        form.setSpacing(true);

        memberDialog.setWidth("min(95vw, 420px)");
        memberDialog.setMaxWidth("95vw");
        memberDialog.removeAll();
        memberDialog.add(form);
        memberDialog.open();
    }

    private void saveMember() {

        String name = nameField.getValue().trim();
        String email = emailField.getValue().trim();
        String phone = phoneField.getValue().trim();

        String membership = membershipField.getValue();
        String status = statusField.getValue();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()
                || membership == null || status == null) {

            Notification.show(t(
                    "Please fill in all fields.",
                    "لطفاً تمام بخش‌ها را تکمیل کنید."
            ));
            return;
        }

        if (emailField.isInvalid()) {
            Notification.show(t(
                    "Please enter a valid email address.",
                    "لطفاً یک آدرس ایمیل معتبر وارد کنید."
            ));
            return;
        }

        boolean duplicateEmail = memberService.getAllMembers().stream()
                .anyMatch(member ->
                        member.getEmail() != null
                                && member.getEmail().equalsIgnoreCase(email)
                                && (editingMember == null
                                || !member.getId().equals(editingMember.getId()))
                );

        if (duplicateEmail) {
            Notification.show(t(
                    "This email is already registered.",
                    "این ایمیل قبلاً ثبت شده است."
            ));
            return;
        }

        if (editingMember == null) {

            Member newMember = new Member(
                    name,
                    email,
                    phone,
                    null,
                    membership,
                    status
            );

            memberService.saveMember(newMember);

            Notification.show(t(
                    "Member added successfully!",
                    "عضو موفقانه اضافه شد!"
            ));

        } else {

            editingMember.setFullName(name);
            editingMember.setEmail(email);
            editingMember.setPhone(phone);
            editingMember.setMembership(membership);
            editingMember.setStatus(status);

            memberService.saveMember(editingMember);

            Notification.show(t(
                    "Member updated successfully!",
                    "اطلاعات عضو موفقانه به‌روزرسانی شد!"
            ));
        }

        memberDialog.close();
        refreshMembers();
    }

    private void confirmDelete(Member member) {

        Dialog confirmation = new Dialog();

        H2 heading = new H2(t("Delete Member?", "حذف عضو؟"));

        Paragraph message = new Paragraph(
                t(
                        "Are you sure you want to delete ",
                        "آیا مطمئن هستید که می‌خواهید این عضو را حذف کنید: "
                ) + member.getFullName() + "?"
        );

        Button confirmButton = new Button(t("Delete", "حذف"));

        confirmButton.getStyle()
                .set("background", "#DC2626")
                .set("color", "white");

        confirmButton.addClickListener(event -> {

            memberService.deleteMember(member.getId());

            confirmation.close();
            refreshMembers();

            Notification.show(t(
                    "Member deleted successfully!",
                    "عضو موفقانه حذف شد!"
            ));
        });

        Button cancelButton = new Button(t("Cancel", "لغو"));
        cancelButton.addClickListener(event -> confirmation.close());

        confirmation.add(
                heading,
                message,
                new HorizontalLayout(confirmButton, cancelButton)
        );

        confirmation.setWidth("min(95vw, 420px)");
        confirmation.open();
    }

    private void refreshMembers() {

        List<Member> members = memberService.getAllMembers();

        grid.setItems(members);

        long active = members.stream()
                .filter(member -> "Active".equals(member.getStatus()))
                .count();

        long inactive = members.stream()
                .filter(member -> "Inactive".equals(member.getStatus()))
                .count();

        totalMembers.setText(String.valueOf(members.size()));
        activeMembers.setText(String.valueOf(active));
        inactiveMembers.setText(String.valueOf(inactive));
    }

    private void styleButton(Button button) {

        button.getStyle()
                .set("background", accentColor)
                .set("color", "white")
                .set("border-radius", "8px")
                .set("font-weight", "bold");
    }
}
