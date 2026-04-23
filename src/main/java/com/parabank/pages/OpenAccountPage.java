package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class OpenAccountPage extends BasePage {

    @FindBy(id = "type")
    private WebElement accountTypeDropdown;

    @FindBy(id = "fromAccountId")
    private WebElement fromAccountDropdown;

    @FindBy(css = "input[value='Open New Account']")
    private WebElement openAccountButton;

    @FindBy(css = "#rightPanel h1")
    private WebElement resultHeader;

    @FindBy(id = "newAccountId")
    private WebElement newAccountId;

    // Actions
    public OpenAccountPage selectAccountType(String type) {
        selectByVisibleText(accountTypeDropdown, type);
        return this;
    }

    public OpenAccountPage selectFromAccount(String accountId) {
        selectByVisibleText(fromAccountDropdown, accountId);
        return this;
    }

    public OpenAccountPage clickOpenAccount() {
        click(openAccountButton);
        return this;
    }

    // Assertions
    public boolean isAccountOpened() {
        try {
            return getText(resultHeader).contains("Account Opened");
        } catch (Exception e) {
            return false;
        }
    }

    public String getNewAccountId() {
        return getText(newAccountId);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(By.cssSelector("#rightPanel .error"));
    }
}