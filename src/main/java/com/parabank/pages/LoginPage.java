package com.parabank.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    @FindBy(name = "username")
    private WebElement usernameInput;

    @FindBy(name = "password")
    private WebElement passwordInput;

    @FindBy(css = "input[value='Log In']")
    private WebElement loginButton;

    @FindBy(css = ".error")
    private WebElement errorMessage;

    @FindBy(linkText = "Register")
    private WebElement registerLink;

    // Actions
    public LoginPage open() {
        navigateTo("/index.htm");
        return this;
    }

    public AccountOverviewPage loginAs(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return new AccountOverviewPage();
    }

    public LoginPage loginWithInvalidCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return this;
    }

    public RegistrationPage clickRegister() {
        click(registerLink);
        return new RegistrationPage();
    }

    // Assertions
    public boolean isErrorDisplayed() {
        return isDisplayed(org.openqa.selenium.By.cssSelector(".error"));
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isOnLoginPage() {
        return getCurrentUrl().contains("index.htm");
    }
}