package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * RegisterPage — Page Object Model for:
 * https://sauce-demo.myshopify.com/account/register
 *
 * Encapsulates all locators and actions for the Create Account form.
 */
public class RegisterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ── URL ───────────────────────────────────────────────────────────────────
    public static final String URL = "https://sauce-demo.myshopify.com/account/register";

    // ── Locators (PageFactory @FindBy) ────────────────────────────────────────

    @FindBy(id = "FirstName")
    private WebElement firstNameField;

    @FindBy(id = "LastName")
    private WebElement lastNameField;

    @FindBy(id = "Email")
    private WebElement emailField;

    @FindBy(id = "CreatePassword")
    private WebElement passwordField;

    @FindBy(css = "input[type='submit'], button[type='submit']")
    private WebElement createAccountBtn;

    // Login link ("Already have an account? Log in")
    @FindBy(linkText = "Log in")
    private WebElement loginLink;

    // Success indicator: account page heading after successful registration
    @FindBy(css = "h1, .account-title, h2")
    private WebElement pageHeading;

    // Error message container (Shopify shows errors in a ul.errors or .form-errors)
    @FindBy(css = "ul.errors li, .errors li, .form-message--error")
    private WebElement errorMessage;

    // ── Constructor ───────────────────────────────────────────────────────────
    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
        PageFactory.initElements(driver, this);
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    public void navigateTo() {
        driver.get(URL);
        wait.until(ExpectedConditions.titleContains("Create Account"));
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public void enterFirstName(String firstName) {
        wait.until(ExpectedConditions.visibilityOf(firstNameField));
        firstNameField.clear();
        firstNameField.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        lastNameField.clear();
        lastNameField.sendKeys(lastName);
    }

    public void enterEmail(String email) {
        emailField.clear();
        emailField.sendKeys(email);
    }

    public void enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
    }

    public void clickCreateAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(createAccountBtn));
        createAccountBtn.click();
    }

    /** Full registration in one call */
    public void register(String firstName, String lastName, String email, String password) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        clickCreateAccount();
    }

    public void clickLoginLink() {
        wait.until(ExpectedConditions.elementToBeClickable(loginLink));
        loginLink.click();
    }

    // ── Getters / Verifications ───────────────────────────────────────────────

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** True if the page contains the registration form */
    public boolean isRegisterFormDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(firstNameField));
            return firstNameField.isDisplayed()
                    && lastNameField.isDisplayed()
                    && emailField.isDisplayed()
                    && passwordField.isDisplayed()
                    && createAccountBtn.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns true if an error message element is shown */
    public boolean isErrorMessageDisplayed() {
        try {
            return errorMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns the text of the first error message */
    public String getErrorMessageText() {
        try {
            wait.until(ExpectedConditions.visibilityOf(errorMessage));
            return errorMessage.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** True once redirected away from the register page (successful signup) */
    public boolean isRegistrationSuccessful() {
        try {
            wait.until(ExpectedConditions.not(
                    ExpectedConditions.urlContains("/account/register")
            ));
            return !driver.getCurrentUrl().contains("/account/register");
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns true if the login page is displayed (after clicking Log in link) */
    public boolean isOnLoginPage() {
        try {
            wait.until(ExpectedConditions.urlContains("/account/login"));
            return driver.getCurrentUrl().contains("/account/login");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isFirstNameFieldDisplayed() {
        return firstNameField.isDisplayed();
    }

    public boolean isLastNameFieldDisplayed() {
        return lastNameField.isDisplayed();
    }

    public boolean isEmailFieldDisplayed() {
        return emailField.isDisplayed();
    }

    public boolean isPasswordFieldDisplayed() {
        return passwordField.isDisplayed();
    }

    public boolean isCreateAccountButtonDisplayed() {
        return createAccountBtn.isDisplayed();
    }

    public String getFirstNameFieldPlaceholder() {
        return firstNameField.getAttribute("placeholder");
    }

    public String getLastNameFieldPlaceholder() {
        return lastNameField.getAttribute("placeholder");
    }

    public String getEmailFieldPlaceholder() {
        return emailField.getAttribute("placeholder");
    }

    public String getPasswordFieldPlaceholder() {
        return passwordField.getAttribute("placeholder");
    }

    /** Returns the value currently typed in the Email field */
    public String getEmailFieldValue() {
        return emailField.getAttribute("value");
    }

    /** Check that the email input type is "email" (browser-level validation) */
    public String getEmailFieldType() {
        return emailField.getAttribute("type");
    }

    /** Check that the password input type is "password" */
    public String getPasswordFieldType() {
        return passwordField.getAttribute("type");
    }
}
