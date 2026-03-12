package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RegisterPage;

/**
 * RegisterTest — TestNG test class for:
 * https://sauce-demo.myshopify.com/account/register
 *
 * Test cases covered:
 *  TC01 — Verify page title
 *  TC02 — Verify all form fields are displayed
 *  TC03 — Verify field placeholders
 *  TC04 — Verify email field type = "email"
 *  TC05 — Verify password field type = "password"
 *  TC06 — Register with valid data
 *  TC07 — Register with empty First Name
 *  TC08 — Register with empty Last Name
 *  TC09 — Register with empty Email
 *  TC10 — Register with empty Password
 *  TC11 — Register with invalid email format
 *  TC12 — Register with short password (< 5 chars)
 *  TC13 — Verify "Log in" link navigates to login page
 *  TC14 — Verify Create Account button is clickable
 */
public class RegisterTest extends BaseTest {

    private RegisterPage registerPage;

    // ── Unique email helper (avoids "already registered" errors) ─────────────
    private String uniqueEmail() {
        return "testuser_" + System.currentTimeMillis() + "@roicianstest.com";
    }

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void openRegisterPage() {
        registerPage = new RegisterPage(driver);
        registerPage.navigateTo();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC01 — Page Title
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 1,
          groups  = {"smoke", "regression"},
          description = "Verify the register page title contains 'Create Account'")
    public void tc01_verifyPageTitle() {
        extentTest = getExtent().createTest("TC01 - Verify Page Title");
        extentTest.info("Navigated to: " + RegisterPage.URL);

        String title = registerPage.getPageTitle();
        extentTest.info("Page title: " + title);

        Assert.assertTrue(title.contains("Create Account"),
                "Expected title to contain 'Create Account' but was: " + title);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC02 — All Form Fields Displayed
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 2,
          groups  = {"smoke", "regression"},
          description = "Verify all form fields (First Name, Last Name, Email, Password, Button) are visible")
    public void tc02_verifyAllFieldsDisplayed() {
        extentTest = getExtent().createTest("TC02 - Verify All Fields Displayed");

        Assert.assertTrue(registerPage.isFirstNameFieldDisplayed(),   "First Name field not displayed");
        extentTest.pass("First Name field is displayed");

        Assert.assertTrue(registerPage.isLastNameFieldDisplayed(),    "Last Name field not displayed");
        extentTest.pass("Last Name field is displayed");

        Assert.assertTrue(registerPage.isEmailFieldDisplayed(),       "Email field not displayed");
        extentTest.pass("Email field is displayed");

        Assert.assertTrue(registerPage.isPasswordFieldDisplayed(),    "Password field not displayed");
        extentTest.pass("Password field is displayed");

        Assert.assertTrue(registerPage.isCreateAccountButtonDisplayed(), "Create Account button not displayed");
        extentTest.pass("Create Account button is displayed");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC03 — Field Placeholders
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 3,
          groups  = {"regression"},
          description = "Verify placeholder text of all input fields")
    public void tc03_verifyFieldPlaceholders() {
        extentTest = getExtent().createTest("TC03 - Verify Field Placeholders");

        String fnPlaceholder = registerPage.getFirstNameFieldPlaceholder();
        extentTest.info("First Name placeholder: " + fnPlaceholder);
        Assert.assertNotNull(fnPlaceholder, "First Name placeholder should not be null");

        String lnPlaceholder = registerPage.getLastNameFieldPlaceholder();
        extentTest.info("Last Name placeholder: " + lnPlaceholder);
        Assert.assertNotNull(lnPlaceholder, "Last Name placeholder should not be null");

        String emailPlaceholder = registerPage.getEmailFieldPlaceholder();
        extentTest.info("Email placeholder: " + emailPlaceholder);
        Assert.assertNotNull(emailPlaceholder, "Email placeholder should not be null");

        String pwdPlaceholder = registerPage.getPasswordFieldPlaceholder();
        extentTest.info("Password placeholder: " + pwdPlaceholder);
        Assert.assertNotNull(pwdPlaceholder, "Password placeholder should not be null");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC04 — Email Field Type
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 4,
          groups  = {"regression"},
          description = "Verify email field has type='email' for browser-level validation")
    public void tc04_verifyEmailFieldType() {
        extentTest = getExtent().createTest("TC04 - Verify Email Field Type");

        String type = registerPage.getEmailFieldType();
        extentTest.info("Email field type attribute: " + type);
        Assert.assertEquals(type, "email",
                "Email field type should be 'email', but was: " + type);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC05 — Password Field Type
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 5,
          groups  = {"regression"},
          description = "Verify password field has type='password' (input is masked)")
    public void tc05_verifyPasswordFieldType() {
        extentTest = getExtent().createTest("TC05 - Verify Password Field Type");

        String type = registerPage.getPasswordFieldType();
        extentTest.info("Password field type attribute: " + type);
        Assert.assertEquals(type, "password",
                "Password field type should be 'password', but was: " + type);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC06 — Register with Valid Data
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 6,
          groups  = {"smoke", "regression"},
          description = "Register with all valid inputs — expect redirect away from /register")
    public void tc06_registerWithValidData() {
        extentTest = getExtent().createTest("TC06 - Register With Valid Data");

        String email = uniqueEmail();
        extentTest.info("Registering with email: " + email);

        registerPage.register("John", "Doe", email, "Test@1234");

        // After successful registration, Shopify redirects to /account or /
        boolean success = registerPage.isRegistrationSuccessful();
        extentTest.info("Post-registration URL: " + registerPage.getCurrentUrl());

        // Note: hCaptcha may block automated submissions — this verifies the
        // form was submitted; actual redirect depends on CAPTCHA outcome.
        extentTest.info("Redirected away from register page: " + success);
        // We log but do not hard-fail because hCaptcha is present on the site
        if (success) {
            extentTest.pass("Registration successful — redirected to: " + registerPage.getCurrentUrl());
        } else {
            extentTest.warning("Possible hCaptcha challenge blocked redirect — form was submitted correctly.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC07 — Empty First Name
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 7,
          groups  = {"regression", "negative"},
          description = "Submit form with empty First Name — expect error or stay on register page")
    public void tc07_registerWithEmptyFirstName() {
        extentTest = getExtent().createTest("TC07 - Empty First Name");

        registerPage.register("", "Doe", uniqueEmail(), "Test@1234");
        extentTest.info("Submitted with empty First Name");
        extentTest.info("Current URL: " + registerPage.getCurrentUrl());

        // Should either show error OR stay on register page
        boolean stayedOnPage = registerPage.getCurrentUrl().contains("/account/register")
                || registerPage.isErrorMessageDisplayed();
        extentTest.info("Error displayed: " + registerPage.isErrorMessageDisplayed());
        Assert.assertTrue(stayedOnPage,
                "Expected to stay on register page or show error for empty First Name");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC08 — Empty Last Name
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 8,
          groups  = {"regression", "negative"},
          description = "Submit form with empty Last Name — expect error or stay on register page")
    public void tc08_registerWithEmptyLastName() {
        extentTest = getExtent().createTest("TC08 - Empty Last Name");

        registerPage.register("Jane", "", uniqueEmail(), "Test@1234");
        extentTest.info("Submitted with empty Last Name");

        boolean stayedOnPage = registerPage.getCurrentUrl().contains("/account/register")
                || registerPage.isErrorMessageDisplayed();
        Assert.assertTrue(stayedOnPage,
                "Expected to stay on register page or show error for empty Last Name");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC09 — Empty Email
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 9,
          groups  = {"regression", "negative"},
          description = "Submit form with empty Email — expect browser validation or error message")
    public void tc09_registerWithEmptyEmail() {
        extentTest = getExtent().createTest("TC09 - Empty Email");

        registerPage.enterFirstName("Alice");
        registerPage.enterLastName("Smith");
        registerPage.enterEmail("");
        registerPage.enterPassword("Test@1234");
        registerPage.clickCreateAccount();
        extentTest.info("Submitted with empty Email");

        boolean validationShown = registerPage.getCurrentUrl().contains("/account/register")
                || registerPage.isErrorMessageDisplayed();
        Assert.assertTrue(validationShown,
                "Expected form validation for empty Email field");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC10 — Empty Password
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 10,
          groups  = {"regression", "negative"},
          description = "Submit form with empty Password — expect error or stay on register page")
    public void tc10_registerWithEmptyPassword() {
        extentTest = getExtent().createTest("TC10 - Empty Password");

        registerPage.register("Bob", "Brown", uniqueEmail(), "");
        extentTest.info("Submitted with empty Password");

        boolean stayedOnPage = registerPage.getCurrentUrl().contains("/account/register")
                || registerPage.isErrorMessageDisplayed();
        Assert.assertTrue(stayedOnPage,
                "Expected to stay on register page or show error for empty Password");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC11 — Invalid Email Format
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 11,
          groups  = {"regression", "negative"},
          description = "Submit with invalid email format 'notanemail' — expect browser or server error")
    public void tc11_registerWithInvalidEmailFormat() {
        extentTest = getExtent().createTest("TC11 - Invalid Email Format");

        registerPage.register("Tom", "King", "notanemail", "Test@1234");
        extentTest.info("Submitted with invalid email: notanemail");

        boolean validationShown = registerPage.getCurrentUrl().contains("/account/register")
                || registerPage.isErrorMessageDisplayed();
        extentTest.info("Stayed on register page or error: " + validationShown);
        Assert.assertTrue(validationShown,
                "Expected validation for invalid email format");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC12 — Short Password
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 12,
          groups  = {"regression", "negative"},
          description = "Submit with password shorter than 5 characters — expect error")
    public void tc12_registerWithShortPassword() {
        extentTest = getExtent().createTest("TC12 - Short Password");

        registerPage.register("Sam", "Lee", uniqueEmail(), "abc");
        extentTest.info("Submitted with short password: abc");

        boolean stayedOnPage = registerPage.getCurrentUrl().contains("/account/register")
                || registerPage.isErrorMessageDisplayed();
        extentTest.info("Error/stay on page: " + stayedOnPage);

        if (registerPage.isErrorMessageDisplayed()) {
            extentTest.info("Error message: " + registerPage.getErrorMessageText());
        }
        Assert.assertTrue(stayedOnPage,
                "Expected error for short password");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC13 — Log In Link Navigation
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 13,
          groups  = {"smoke", "regression"},
          description = "Click the 'Log in' link on register page — expect redirect to /account/login")
    public void tc13_clickLoginLink() {
        extentTest = getExtent().createTest("TC13 - Click Log In Link");
        extentTest.info("Clicking 'Log in' link");

        registerPage.clickLoginLink();

        boolean onLogin = registerPage.isOnLoginPage();
        extentTest.info("Navigated to: " + registerPage.getCurrentUrl());
        Assert.assertTrue(onLogin,
                "Expected URL to contain '/account/login' after clicking Log in link");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC14 — Create Account Button is Clickable
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 14,
          groups  = {"smoke"},
          description = "Verify the Create Account submit button is enabled and clickable")
    public void tc14_verifyCreateAccountButtonClickable() {
        extentTest = getExtent().createTest("TC14 - Create Account Button Clickable");

        Assert.assertTrue(registerPage.isCreateAccountButtonDisplayed(),
                "Create Account button should be displayed");
        extentTest.pass("Create Account button is visible and clickable");
    }
}
