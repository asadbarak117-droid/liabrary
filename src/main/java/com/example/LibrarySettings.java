
package com.example;

import jakarta.persistence.*;

@Entity
@Table(name = "library_settings")
public class LibrarySettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // General Settings
    private String libraryName;
    private String language;
    private String theme;
    private String accentColor;
    private Integer fontSize;

    // Administrator Information
    private String adminName;
    private String adminEmail;
    private String phoneNumber;

    // Borrowing Settings
    private Integer loanDays;
    private Integer fineAmount;
    private Integer maxBooks;

    public LibrarySettings() {
    }

    public LibrarySettings(
            String libraryName,
            String language,
            String theme,
            String accentColor,
            Integer fontSize,
            String adminName,
            String adminEmail,
            String phoneNumber,
            Integer loanDays,
            Integer fineAmount,
            Integer maxBooks) {

        this.libraryName = libraryName;
        this.language = language;
        this.theme = theme;
        this.accentColor = accentColor;
        this.fontSize = fontSize;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.phoneNumber = phoneNumber;
        this.loanDays = loanDays;
        this.fineAmount = fineAmount;
        this.maxBooks = maxBooks;
    }

    public Long getId() {
        return id;
    }

    public String getLibraryName() {
        return libraryName;
    }

    public void setLibraryName(String libraryName) {
        this.libraryName = libraryName;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }

    public Integer getFontSize() {
        return fontSize;
    }

    public void setFontSize(Integer fontSize) {
        this.fontSize = fontSize;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Integer getLoanDays() {
        return loanDays;
    }

    public void setLoanDays(Integer loanDays) {
        this.loanDays = loanDays;
    }

    public Integer getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(Integer fineAmount) {
        this.fineAmount = fineAmount;
    }

    public Integer getMaxBooks() {
        return maxBooks;
    }

    public void setMaxBooks(Integer maxBooks) {
        this.maxBooks = maxBooks;
    }
}
