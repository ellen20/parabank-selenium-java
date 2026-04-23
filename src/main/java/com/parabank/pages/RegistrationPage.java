package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class RegistrationPage extends BasePage {

    @FindBy(id = "customer.firstName")
    private WebElement firstNameInput;

    @FindBy(id = "customer.lastName")
    private WebElement lastNameInput;

    @FindBy(id = "customer.address.street")
    private WebElement streetInput;

    @FindBy(id = "customer.address.city")
    private WebElement cityInput;

    @FindBy(id = "customer.address.state")
    private WebElement stateInput;

    @FindBy(id = "customer.address.zipCode")
    private WebElement zipCodeInput;

    @FindBy(id = "customer.phoneNumber")
    private WebElement phoneInput;

    @FindBy(id = "customer.ssn")
    private WebElement ssnInput;

    @FindBy(id = "customer.username")
    private WebElement usernameInput;

    @FindBy(id = "customer.password")
    private WebElement passwordInput;

    @FindBy(id = "repeatedPassword")
    private WebElement confirmPasswordInput;

    @FindBy(css = "input[value='Register']")
    private WebElement registerButton;

    @FindBy(css = "#rightPanel h1")
    private WebElement welcomeHeader;

    // Actions
    public RegistrationPage open() {
        navigateTo("/register.htm");
        return this;
    }

    public RegistrationPage fillPersonalInfo(String firstName, String lastName,
                                              String street, String city,
                                              String state, String zip,
                                              String phone, String ssn) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(streetInput, street);
        type(cityInput, city);
        type(stateInput, state);
        type(zipCodeInput, zip);
        type(phoneInput, phone);
        type(ssnInput, ssn);
        return this;
    }

    public RegistrationPage fillCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        type(confirmPasswordInput, password);
        return this;
    }

    public AccountOverviewPage submitRegistration() {
        click(registerButton);
        return new AccountOverviewPage();
    }

    public RegistrationPage submitWithError() {
        click(registerButton);
        return this;
    }

    // Assertions
    public boolean isRegistrationSuccessful() {
        try {
            return getText(welcomeHeader).contains("Welcome");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(By.cssSelector("#rightPanel .error"));
    }
}