package Tests;
import org.testng.annotations.Test;

import base.BaseTest;
import model.userData;
import pages.ACCA_LoginPage;
import pages.EmailOTPPage;
import pages.SignupPage;

public class ACCA_Signup extends BaseTest {

    @Test
    void emailTest() {
        userData user = new userData();
        ACCA_LoginPage login = new ACCA_LoginPage(page, user);
        EmailOTPPage email = new EmailOTPPage(page, user);
        SignupPage signup = new SignupPage(page, user);
        test.info("Navigating to signup page");
        email.addValidEmail();
        signup.addSignupDetail();
       // test.pass("Successfully Signup to ACCA portal");
    }

    /*@Test
    void test1() {
        test.skip("Skipping this Test");
        throw new SkipException("Skipping this Test");
    }*/

}
/* 🔄 Flow of Execution
TestNG Runner starts

When you run FirstTest as a TestNG test (right‑click → Run with TestNG), TestNG controls the lifecycle.

@BeforeMethod in BaseTest executes first

setup() runs before each @Test method.

It creates a Playwright instance, launches Chromium, and opens a new page.

At this point, page, browser, and playwright are ready for use.

Your @Test method runs (verifyTitle)

Navigates to https://google.com/ncr.

If the cookie consent button is visible, it clicks “Accept All”.

Prints confirmation and the page title.

All of this uses the page object created in BaseTest.

@AfterMethod in BaseTest executes

After the test finishes, teardown() runs.

It closes the browser and Playwright, cleaning up resources.

⚡ Parallel Path: main() Method
If you run FirstTest directly as a Java application (instead of TestNG), the main() method executes.

This creates its own Playwright instance, launches Chromium, navigates to Google, prints the title, and closes the browser.

Important: In this path, TestNG lifecycle (@BeforeMethod / @AfterMethod) is not used — it’s just plain Java execution.

✅ Summary
When run with TestNG:
Flow = setup() → verifyTitle() → teardown().

When run with main():
Flow = main() only, independent of TestNG.
*/