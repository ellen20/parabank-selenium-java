package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import java.util.List;

public class AccountOverviewPage extends BasePage {

    @FindBy(css = "#rightPanel h1")
    private WebElement pageHeader;

    @FindBy(css = "#accountTable tbody tr")
    private List<WebElement> accountRows;

    @FindBy(linkText = "Transfer Funds")
    private WebElement transferFundsLink;

    @FindBy(linkText = "Open New Account")
    private WebElement openNewAccountLink;

    @FindBy(linkText = "Log Out")
    private WebElement logoutLink;

    // Actions
    public TransferFundsPage clickTransferFunds() {
        click(transferFundsLink);
        return new TransferFundsPage();
    }

    public OpenAccountPage clickOpenNewAccount() {
        click(openNewAccountLink);
        return new OpenAccountPage();
    }

    public LoginPage logout() {
        click(logoutLink);
        return new LoginPage();
    }

    // Assertions
    public boolean isLoggedIn() {
        try {
            return getText(pageHeader).contains("Accounts Overview");
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageHeader() {
        return getText(pageHeader);
    }

    public int getAccountCount() {
        return accountRows.size();
    }

    public boolean hasAccounts() {
        return !accountRows.isEmpty();
    }
}