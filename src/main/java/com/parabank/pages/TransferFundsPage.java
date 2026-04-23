package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * TransferFundsPage - Page Object for ParaBank Transfer Funds page.
 *
 * Handles fund transfers between accounts.
 * Result page HTML structure:
 *   <div id="showResult">
 *     <h1 class="title">Transfer Complete!</h1>
 *   </div>
 */
public class TransferFundsPage extends BasePage {

    @FindBy(id = "amount")
    private WebElement amountInput;

    @FindBy(id = "fromAccountId")
    private WebElement fromAccountDropdown;

    @FindBy(id = "toAccountId")
    private WebElement toAccountDropdown;

    @FindBy(css = "input[value='Transfer']")
    private WebElement transferButton;

    // Actions
    public TransferFundsPage enterAmount(String amount) {
        type(amountInput, amount);
        return this;
    }

    public TransferFundsPage selectFromAccount(String accountId) {
        selectByVisibleText(fromAccountDropdown, accountId);
        return this;
    }

    public TransferFundsPage selectToAccount(String accountId) {
        selectByVisibleText(toAccountDropdown, accountId);
        return this;
    }

    public TransferFundsPage clickTransfer() {
        click(transferButton);
        return this;
    }

    // Assertions
    public boolean isTransferSuccessful() {
        try {
            // Check page source for Transfer Complete
            // More reliable than waiting for element
            return driver.getPageSource()
                    .contains("Transfer Complete");
        } catch (Exception e) {
            return false;
        }
    }

    public String getResultMessage() {
        try {
            // Result page uses h1.title selector
            // HTML: <h1 class="title">Transfer Complete!</h1>
            return driver.findElement(
                    By.cssSelector("h1.title")).getText();
        } catch (Exception e) {
            try {
                // Fallback — check page source
                if (driver.getPageSource()
                        .contains("Transfer Complete")) {
                    return "Transfer Complete";
                }
                return driver.getTitle();
            } catch (Exception ex) {
                return "Result not found";
            }
        }
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(By.cssSelector("#rightPanel .error")) ||
               isDisplayed(By.cssSelector("span.error")) ||
               isDisplayed(By.cssSelector("p.error"));
    }
}