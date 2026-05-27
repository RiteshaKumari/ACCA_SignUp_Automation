package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import model.userData;

public class ACCA_LoginPage {
    private Page page;
    private userData user;
    private final String usernameTestbox ="//*[@id=\"signInName\"]";
    private final String passwordTestbox ="//*[@id=\"password\"]";
    private final String loginButon ="//*[@id=\"next\"]";


    public ACCA_LoginPage(Page page, userData user){
        this.page = page;
        this.user = user;
    }

    public void login(){
        try {
            String usernameValue = user.getEmail(); // getting null
            String passwordValue = user.getPassword(); //getting null
            System.out.println("usernameValue:" + usernameValue);
            System.out.println("passwordValue: " + passwordValue);
            page.fill(usernameTestbox,usernameValue);
            page.fill(passwordTestbox,passwordValue);
            page.click(loginButon);

            System.out.println("successfully login after signup...");
            try {
                page.waitForSelector("//*[@id=\"navbarContent\"]/ul[2]/li/ul/li[2]/a",
                        new Page.WaitForSelectorOptions().setTimeout(300000)
                );
            } catch (PlaywrightException e) {
                if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                    System.out.println("Browser was closed while waiting for navbar: " + e.getMessage());
                    throw new RuntimeException("Browser closed during login", e);
                } else if (e.getMessage() != null && (e.getMessage().contains("net::") || e.getMessage().contains("Network") || e.getMessage().contains("connection"))) {
                    System.out.println("Network error during login: " + e.getMessage());
                    showErrorPopup("Network Error", "Network connection lost during login. Please retry.");
                    throw new RuntimeException("Network error during login", e);
                }
                throw e;
            }
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("My details")).click();
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && (e.getMessage().contains("Target closed") || e.getMessage().contains("Browser has been closed"))) {
                System.out.println("Browser was closed by user: " + e.getMessage());
                throw new RuntimeException("Browser closed during login", e);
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
