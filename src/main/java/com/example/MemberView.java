
package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route("members")
public class MemberView extends VerticalLayout {

    private final MemberService memberService;

    private final Grid<Member> grid = new Grid<>(Member.class, false);

    private final H1 totalMembers = new H1("0");
    private final H1 activeMembers = new H1("0");
    private final H1 inactiveMembers = new H1("0");

    private final Dialog memberDialog = new Dialog();

    private final TextField nameField = new TextField("Full Name");
    private final EmailField emailField = new EmailField("Email Address");
    private final TextField phoneField = new TextField("Phone Number");

    private final ComboBox<String> membershipField =
            new ComboBox<>("Membership Type");

    private final ComboBox<String> statusField =
            new ComboBox<>("Status");

    private Member editingMember;

    public MemberView(MemberService memberService) {

        this.memberService = memberService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background", "#FFEEB3")
                .set("padding", "30px")
                .set("font-family", "Arial");

        add(
                createHeader(),
                createSubtitle(),
                createStatistics(),
                createTableTitle(),
                createGrid()
        );

        setFlexGrow(1, grid);

        refreshMembers();
    }

    private HorizontalLayout createHeader() {

        Button backButton = new Button("← Dashboard");
        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        backButton.getStyle()
                .set("background", "#8EA8C3")
                .set("color", "#26384A")
                .set("border", "none")
                .set("border-radius", "8px");

        H1 pageTitle = new H1("Members Management");
        pageTitle.getStyle()
                .set("color", "#26384A")
                .set("margin", "0");

        Button addButton = new Button("+ Add New Member");
        addButton.getStyle()
                .set("background", "#F47321")
                .set("color", "white")
                .set("border-radius", "8px");

        addButton.addClickListener(event -> openAddDialog());

        HorizontalLayout header =
                new HorizontalLayout(backButton, pageTitle, addButton);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(pageTitle);

        return header;
    }

    private Paragraph createSubtitle() {

        Paragraph subtitle = new Paragraph(
                "Manage library members and membership information."
        );

        subtitle.getStyle().set("color", "#64748B");

        return subtitle;
    }

    private HorizontalLayout createStatistics() {

        HorizontalLayout statistics = new HorizontalLayout();

        statistics.setWidthFull();

        statistics.add(
                createCard("Total Members", totalMembers),
                createCard("Active Members", activeMembers),
                createCard("Inactive Members", inactiveMembers)
        );

        return statistics;
    }

    private VerticalLayout createCard(String heading, H1 number) {

        H2 title = new H2(heading);

        title.getStyle()
                .set("color", "#64748B")
                .set("font-size", "15px");

        number.getStyle()
                .set("color", "#F47321")
                .set("font-size", "28px");

        VerticalLayout card = new VerticalLayout(title, number);

        card.setPadding(true);
        card.setSpacing(false);
        card.setFlexGrow(1);

        card.getStyle()
                .set("background", "white")
                .set("border", "1px solid #B4D7CD")
                .set("border-radius", "12px")
                .set("padding", "20px");

        return card;
    }

    private H2 createTableTitle() {

        H2 title = new H2("All Members");
        title.getStyle().set("color", "#26384A");

        return title;
    }

    private Grid<Member> createGrid() {

        grid.addColumn(Member::getId)
                .setHeader("Member ID")
                .setAutoWidth(true);

        grid.addColumn(Member::getFullName)
                .setHeader("Full Name")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(Member::getEmail)
                .setHeader("Email")
                .setAutoWidth(true);

        grid.addColumn(Member::getPhone)
                .setHeader("Phone")
                .setAutoWidth(true);

        grid.addColumn(Member::getMembership)
                .setHeader("Membership")
                .setAutoWidth(true);

        grid.addColumn(Member::getStatus)
                .setHeader("Status")
                .setAutoWidth(true);

        grid.addComponentColumn(member -> {

            Button editButton = new Button("Edit");

            editButton.getStyle()
                    .set("background", "#8EA8C3")
                    .set("color", "#26384A")
                    .set("border-radius", "6px");

            editButton.addClickListener(event ->
                    openEditDialog(member)
            );

            Button deleteButton = new Button("Delete");

            deleteButton.getStyle()
                    .set("background", "#DC2626")
                    .set("color", "white")
                    .set("border-radius", "6px");

            deleteButton.addClickListener(event ->
                    confirmDelete(member)
            );

            return new HorizontalLayout(editButton, deleteButton);

        }).setHeader("Actions");

        grid.setWidthFull();

        grid.getStyle()
                .set("background", "white")
                .set("border-radius", "12px");

        return grid;
    }

    private void configureFields() {

        membershipField.setItems(
                "Basic", "Standard", "Premium"
        );

        statusField.setItems(
                "Active", "Inactive"
        );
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

        showMemberForm("Add New Member", "Save Member");
    }

    private void openEditDialog(Member member) {

        editingMember = member;

        memberDialog.removeAll();

        configureFields();

        nameField.setValue(member.getFullName());
        emailField.setValue(member.getEmail());
        phoneField.setValue(member.getPhone());

        membershipField.setValue(member.getMembership());
        statusField.setValue(member.getStatus());

        showMemberForm("Edit Member", "Update Member");
    }

    private void showMemberForm(String headingText, String buttonText) {

        H2 heading = new H2(headingText);

        Button saveButton = new Button(buttonText);
        saveButton.addClickListener(event -> saveMember());

        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(event -> memberDialog.close());

        VerticalLayout form = new VerticalLayout(
                heading,
                nameField,
                emailField,
                phoneField,
                membershipField,
                statusField,
                new HorizontalLayout(saveButton, cancelButton)
        );

        form.setWidth("380px");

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

            Notification.show("Please fill in all fields.");
            return;
        }

        if (emailField.isInvalid()) {
            Notification.show("Please enter a valid email address.");
            return;
        }

        boolean duplicateEmail = memberService.getAllMembers().stream()
                .anyMatch(member ->
                        member.getEmail().equalsIgnoreCase(email)
                                && (editingMember == null
                                || !member.getId().equals(editingMember.getId()))
                );

        if (duplicateEmail) {
            Notification.show("This email is already registered.");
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

            Notification.show("Member added successfully!");

        } else {

            editingMember.setFullName(name);
            editingMember.setEmail(email);
            editingMember.setPhone(phone);
            editingMember.setMembership(membership);
            editingMember.setStatus(status);

            memberService.saveMember(editingMember);

            Notification.show("Member updated successfully!");
        }

        memberDialog.close();
        refreshMembers();
    }

    private void confirmDelete(Member member) {

        Dialog confirmation = new Dialog();

        H2 heading = new H2("Delete Member?");

        Paragraph message = new Paragraph(
                "Are you sure you want to delete "
                        + member.getFullName() + "?"
        );

        Button confirmButton = new Button("Delete");

        confirmButton.getStyle()
                .set("background", "#DC2626")
                .set("color", "white");

        confirmButton.addClickListener(event -> {

            memberService.deleteMember(member.getId());

            confirmation.close();

            refreshMembers();

            Notification.show("Member deleted successfully!");
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(event -> confirmation.close());

        confirmation.add(
                heading,
                message,
                new HorizontalLayout(confirmButton, cancelButton)
        );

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
}
