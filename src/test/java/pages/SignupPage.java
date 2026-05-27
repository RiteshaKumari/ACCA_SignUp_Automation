package pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import model.userData;

import java.util.Random;
import java.util.UUID;

public class SignupPage {
    private Page page;
    private userData user;
    private final String passwordFieldBox;
    private final String firstName;
    private final String lastName;
    private final Locator checkbox;

    public SignupPage(Page page, userData user){
        this.page = page;
        this.user = user;
        this.passwordFieldBox ="//*[@id=\"newPassword\"]";
        this.firstName = "//*[@id=\"givenName\"]";
        this.lastName = "//*[@id=\"surname\"]";
        this.checkbox = page.locator("//*[@id=\"tou_true\"]");
    }

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";
    private static final Random RANDOM = new Random();

    // Generate a random string of given length
    private static String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    // Infinite random first name
    public static String randomFirstName() {
        // Use 5–8 random letters
        return randomString(5 + RANDOM.nextInt(4));
    }

    // Infinite random last name
    public static String randomLastName() {
        // Generate UUID, strip out digits, keep only a–z
        String lettersOnly = UUID.randomUUID()
                .toString()
                .replaceAll("[^a-z]", ""); // remove digits and hyphens
        // Take first 6 characters
        return lettersOnly.substring(0, Math.min(lettersOnly.length(), 6));
    }

    // Combine into full name
    public static String randomFullName() {
        return randomFirstName() + " " + randomLastName();
    }

   public void addSignupDetail() {
       try {
           String password = "Tester@123456";
           user.setPassword(password);
           page.fill(passwordFieldBox, password);
           page.fill(firstName, randomFirstName());
           page.fill(lastName, randomLastName());
           checkbox.check();

           page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue")).click();
       } catch (PlaywrightException e) {
           if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
               System.out.println("Browser was closed by user: " + e.getMessage());
               throw new RuntimeException("Browser closed during signup", e);
           } else if (e.getMessage() != null && e.getMessage().contains("Element click intercepted")) {
               System.out.println("Element click was intercepted by user: " + e.getMessage());
               try {
                   showErrorPopup("Click Interrupted", "User clicked on the page during automation. Please retry.");
               } catch (Exception popupEx) {
                   System.out.println("Failed to show popup: " + popupEx.getMessage());
               }
               throw new RuntimeException("Element click intercepted", e);
           } else if (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection")) {
               System.out.println("Network error occurred: " + e.getMessage());
               try {
                   showErrorPopup("Network Error", "Network connection lost. Please check your connection and retry.");
               } catch (Exception popupEx) {
                   System.out.println("Failed to show popup: " + popupEx.getMessage());
               }
               throw new RuntimeException("Network error", e);
           } else {
               System.out.println("Playwright error: " + e.getMessage());
               throw e;
           }
       }

       try {
           // Wait for automatic navigation to complete
           System.out.println("Navigating to ACCA Home page");
           try {
               page.waitForSelector("//*[@id=\"mainContent\"]/div[1]/div/div/h1/span",
                       new Page.WaitForSelectorOptions().setTimeout(500000)
               );
           } catch (PlaywrightException e) {
               if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                   System.out.println("Browser was closed while waiting for navigation: " + e.getMessage());
                   throw new RuntimeException("Browser closed during navigation", e);
               } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                   System.out.println("Network error during navigation: " + e.getMessage());
                   showErrorPopup("Network Error", "Network connection lost during navigation. Please retry.");
                   throw new RuntimeException("Network error during navigation", e);
               }
               throw e;
           }
           System.out.println("Successfully navigating to ACCA Home page");

           try {
               try {
                   page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
                   page.waitForFunction("() => typeof Swal !== 'undefined'");
                   page.evaluate("() => Swal.fire({ " +
                           "icon: 'success', " +
                           "title: 'Signup Successful', " +
                           "text: 'Your account has been created successfully with emailID - " + user.getEmail() + "!', " +
                           "position: 'center', " +
                           "showConfirmButton: true, " +
                           "timer: 50000 " +
                           "})");
                   System.out.println("Success popup displayed...");
                   try {
                       page.navigate(
                               "https://myacca-tst03.powerappsportals.com/personal-account/my-details/",
                               new Page.NavigateOptions().setTimeout(20000)
                       );
                      // page.waitForTimeout(120000); // 2min
                   } catch (PlaywrightException e) {
                       if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                           System.out.println("Browser was closed during navigation: " + e.getMessage());
                           throw new RuntimeException("Browser closed after signup", e);
                       } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                           System.out.println("Network error during navigation: " + e.getMessage());
                           throw new RuntimeException("Network error during navigation", e);
                       }
                       throw e;
                   }
               } catch (PlaywrightException e) {
                   if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                       System.out.println("Browser was closed during popup display: " + e.getMessage());
                       throw new RuntimeException("Browser closed during popup", e);
                   }
                   throw e;
               }
           } catch (Exception popupException) {
               System.out.println("Failed to show success popup: " + popupException.getMessage());
           }

       } catch (Exception e) {
           // If navigation fails or times out, show failure popup
           System.out.println("Navigation failed: " + e.getMessage());
           
           try {
               page.addScriptTag(new Page.AddScriptTagOptions().setUrl("https://cdn.jsdelivr.net/npm/sweetalert2@11"));
               page.waitForFunction("() => typeof Swal !== 'undefined'");
               page.evaluate("() => Swal.fire({ " +
                       "icon: 'error', " +
                       "title: 'Signup Failed', " +
                       "text: 'Navigation did not complete successfully.', " +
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
           
           try {
               page.navigate(
                       "https://myacca-tst03.powerappsportals.com/",
                       new Page.NavigateOptions().setTimeout(120000)
               );
           } catch (PlaywrightException navEx) {
               if (navEx.getMessage() != null && (navEx.getMessage().contains("Target closed") || navEx.getMessage().contains("Browser has been closed"))) {
                   System.out.println("Browser was closed during recovery navigation: " + navEx.getMessage());
               } else if (navEx.getMessage() != null && (navEx.getMessage().contains("net::") || navEx.getMessage().contains("Network") || navEx.getMessage().contains("connection"))) {
                   System.out.println("Network error during recovery navigation: " + navEx.getMessage());
               }
           }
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
       } catch (Exception e) {
           System.out.println("Failed to show error popup: " + e.getMessage());
       }
   }
}
