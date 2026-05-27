package pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import model.userData;

import java.util.Random;
import java.util.UUID;

public class EmailOTPPage {
    private Page page;
    private userData user;
    private final Locator otpFieldBox;
    private final Locator otpErrorFieldBox;
    private final Locator verifyCodeButton;
    private final Locator wrongotpalertBox;

    public EmailOTPPage(Page page, userData user){
        this.page = page;
        this.user = user;

        // Initialize locators
        this.otpFieldBox = page.locator("//*[@id=\"verificationCode\"]");
        this.otpErrorFieldBox = page.locator("//*[@id=\"EmailVerificationControl-Sign_up_Combined\"]/ul/li[2]/div/div");
        this.wrongotpalertBox = page.locator("//*[@id=\"EmailVerificationControl-Sign_up_Combined_error_message\"]");
        this.verifyCodeButton = page.locator("//*[@id=\"EmailVerificationControl-Sign_up_Combined_but_verify_code\"]");
    }

    //page.waitForFunction expects either a JavaScript function string plus an element handle or locator, not a raw XPath string.

   // public void DashboardPage(Page page){
   //     this.page = page;
   // }

        private final String useremailTestbox = "//*[@id=\"email\"]";
        private static final String DOMAIN = "@accaglobal.com";
        private static final String[] firstNames = {"john", "jane", "alex", "rita", "sam", "nina", "leo", "mike", "sara", "tom"};
        private static final String[] lastNames = {"doe", "smith", "brown", "patel", "lee", "white", "black", "green", "king", "young"};
        private static final Random RANDOM = new Random();
        public String successMsg = "//*[@id=\"EmailVerificationControl-Sign_up_Combined_success_message\"]" ;

        public static String randomEmail() {
            // Pick random first and last name
            String first = firstNames[RANDOM.nextInt(firstNames.length)];
            String last = lastNames[RANDOM.nextInt(lastNames.length)];

            // Generate random 3-digit number
            int number = 100 + RANDOM.nextInt(900);

            // Generate short unique ID from UUID
            String uniqueId = UUID.randomUUID().toString().substring(0, 8);

            // Build email
            return first + last + number + uniqueId + DOMAIN;
        }

    public void addValidEmail() {
        try {
            page.navigate(
                    "https://myacca-tst03.powerappsportals.com/",
                    new Page.NavigateOptions().setTimeout(120000)
            );

            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Sign in")).click();
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Create Account")).click();
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Email Address")).click();

            // Get the value entered by the user
            String useremailValue = randomEmail();
            user.setEmail(useremailValue);
            page.fill(useremailTestbox,useremailValue);
            System.out.println("User entered email: " + useremailValue);

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Send verification code")).click();
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                System.out.println("Browser was closed by user: " + e.getMessage());
                throw new RuntimeException("Browser closed during email entry", e);
            } else if (e.getMessage() != null && e.getMessage().contains("Element click intercepted")) {
                System.out.println("Element click was intercepted by user: " + e.getMessage());
                showErrorPopup("Click Interrupted", "User clicked on the page during automation. Please retry.");
                throw new RuntimeException("Element click intercepted", e);
            } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                System.out.println("Network error occurred: " + e.getMessage());
                showErrorPopup("Network Error", "Network connection lost. Please check your connection and retry.");
                throw new RuntimeException("Network error", e);
            } else {
                System.out.println("Playwright error: " + e.getMessage());
                throw e;
            }
        }

        // Wait until OTP field is visible (up to 1 minute)
        try {
            otpFieldBox.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                System.out.println("Browser was closed while waiting for OTP field: " + e.getMessage());
                throw new RuntimeException("Browser closed during OTP wait", e);
            } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                System.out.println("Network error during OTP field wait: " + e.getMessage());
                showErrorPopup("Network Error", "Network connection lost while waiting for OTP field. Please retry.");
                throw new RuntimeException("Network error during OTP wait", e);
            }
            throw e;
        }

        // 🔴 Pause here: user manually enters OTP and clicks Verify + Next
        System.out.println("Waiting for user to enter OTP and click Verify...");
       
        try {
            page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
            page.waitForFunction("() => typeof Swal !== 'undefined'");
            page.evaluate("() => Swal.fire({ " +
                    "icon: 'info', " +
                    "title: 'Manual Step!', " +
                    "text: 'Please enter the OTP manually and click Verify Code.', " +
                    "position: 'center', " +
                    "showConfirmButton: false, " +
                    "timer: 2000 " +
                    "})");
            System.out.println("Success popup displayed...");
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                System.out.println("Browser was closed during manual step popup: " + e.getMessage());
                throw new RuntimeException("Browser closed during manual step", e);
            }
            System.out.println("Failed to show manual step popup: " + e.getMessage());
        }
        
        // After user enters OTP and clicks Verify + Next
        try {
            try {
                page.waitForSelector("role=button[name='Continue']",
                        new Page.WaitForSelectorOptions().setTimeout(1200000)
                );
            } catch (PlaywrightException e) {
                if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed while waiting for Continue button: " + e.getMessage());
                    throw new RuntimeException("Browser closed during Continue button wait", e);
                } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                    System.out.println("Network error during Continue button wait: " + e.getMessage());
                    showErrorPopup("Network Error", "Network connection lost while waiting for Continue button. Please retry.");
                    throw new RuntimeException("Network error during Continue button wait", e);
                }
                throw e;
            }
        } catch (Exception e) {
            System.out.println("Continue button not found: " + e.getMessage());
            try {
                page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
                page.waitForFunction("() => typeof Swal !== 'undefined'");
                page.evaluate("() => Swal.fire({ " +
                        "icon: 'error', " +
                        "title: 'Timeout', " +
                        "text: 'Continue button not found. Please check if OTP was entered correctly.', " +
                        "confirmButtonText: 'Retry' " +
                        "})");
            } catch (PlaywrightException popupEx) {
                if (popupEx.getMessage() != null && (popupEx.getMessage().contains("Target closed") || popupEx.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed during error popup: " + popupEx.getMessage());
                } else {
                    System.out.println("Failed to show error popup: " + popupEx.getMessage());
                }
            } catch (Exception popupException) {
                System.out.println("Failed to show error popup: " + popupException.getMessage());
            }
            return;
        }

        // Resume automation
        System.out.println("Entered OTP and clicked Verify...");
        System.out.println("Navigated to next page: " + page.url());

        // Now continue automation on the next page
        // Wait for success message to appear (up to 3 minutes)
        Locator successLocator = page.locator(successMsg);
        try {
            try {
                successLocator.waitFor(new Locator.WaitForOptions().setTimeout(180000));
            } catch (PlaywrightException e) {
                if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed while waiting for success message: " + e.getMessage());
                    throw new RuntimeException("Browser closed during success message wait", e);
                } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                    System.out.println("Network error during success message wait: " + e.getMessage());
                    showErrorPopup("Network Error", "Network connection lost while waiting for success message. Please retry.");
                    throw new RuntimeException("Network error during success message wait", e);
                }
                throw e;
            }
        } catch (Exception e) {
            System.out.println("Success message not found: " + e.getMessage());
            try {
                page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
                page.waitForFunction("() => typeof Swal !== 'undefined'");
                page.evaluate("() => Swal.fire({ " +
                        "icon: 'error', " +
                        "title: 'Signup Failed', " +
                        "text: 'Success message not found. Please check if verification was successful.', " +
                        "confirmButtonText: 'Retry' " +
                        "})");
            } catch (PlaywrightException popupEx) {
                if (popupEx.getMessage() != null && (popupEx.getMessage().contains("Target closed") || popupEx.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed during error popup: " + popupEx.getMessage());
                } else {
                    System.out.println("Failed to show error popup: " + popupEx.getMessage());
                }
            } catch (Exception popupException) {
                System.out.println("Failed to show error popup: " + popupException.getMessage());
            }
            return;
        }

        // Get the text content with error handling
        String successText = null;
        try {
            successText = successLocator.textContent();
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                System.out.println("Browser was closed while getting text content: " + e.getMessage());
                throw new RuntimeException("Browser closed during text content retrieval", e);
            }
            System.out.println("Failed to get text content: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to get text content: " + e.getMessage());
        }

        // Check if it contains the expected message
        if (successText != null && successText.contains("E-mail address verified. You can now continue.")) {
            try {
                page.getByRole(
                        AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Continue")
                ).click();
                System.out.println("Success message verified, clicked Continue.");
            } catch (PlaywrightException e) {
                if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed during Continue click: " + e.getMessage());
                    throw new RuntimeException("Browser closed during Continue click", e);
                } else if (e.getMessage() != null && e.getMessage().contains("Element click intercepted")) {
                    System.out.println("Element click was intercepted by user: " + e.getMessage());
                    showErrorPopup("Click Interrupted", "User clicked on the page during automation. Please retry.");
                    throw new RuntimeException("Element click intercepted", e);
                } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                    System.out.println("Network error during Continue click: " + e.getMessage());
                    showErrorPopup("Network Error", "Network connection lost during Continue click. Please retry.");
                    throw new RuntimeException("Network error during Continue click", e);
                }
                throw e;
            }
        } else {
            try {
                page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
                page.waitForFunction("() => typeof Swal !== 'undefined'");
                page.evaluate("() => Swal.fire({ " +
                        "icon: 'error', " +
                        "title: 'Signup Failed', " +
                        "text: 'Success message not found or text mismatch: ' + (successText != null ? successText : 'null'), " +
                        "confirmButtonText: 'Retry' " +
                        "})");
            } catch (PlaywrightException popupEx) {
                if (popupEx.getMessage() != null && (popupEx.getMessage().contains("Target closed") || popupEx.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed during error popup: " + popupEx.getMessage());
                } else {
                    System.out.println("Failed to show error popup: " + popupEx.getMessage());
                }
            } catch (Exception popupException) {
                System.out.println("Failed to show error popup: " + popupException.getMessage());
            }
            System.out.println("Success message not found or text mismatch: " + successText);
        }

    }

    private void showErrorPopup(String title, String message) {
        try {
            page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
            page.waitForFunction("() => typeof Swal !== 'undefined'");
            page.evaluate("() => Swal.fire({ " +
                    "icon: 'error', " +
                    "title: '" + title + "', " +
                    "text: '" + message + "', " +
                    "confirmButtonText: 'OK' " +
                    "})");
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                System.out.println("Browser was closed during error popup display");
            } else {
                System.out.println("Failed to show error popup: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Failed to show error popup: " + e.getMessage());
        }
    }
}
