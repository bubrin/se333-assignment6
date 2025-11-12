package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DeleteCartTest {
    static Playwright playwright;
    static Browser browser;
    BrowserContext context;
    Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false)
                .setSlowMo(100));
    }

    @AfterAll
    static void closeBrowser() {
        browser.close();
        playwright.close();
    }

    @BeforeEach
    void createContext() {
        context = browser.newContext(new Browser.NewContextOptions()
                .setRecordVideoDir(java.nio.file.Paths.get("videos/"))
                .setRecordVideoSize(1280, 720));
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    @Test
    @DisplayName("TestCase-PickupInfo")
    void testDeleteCart() {
        /*
         * Set up:
         * Search earbuds and enter to see search results
         * */
        page.navigate("https://depaul.bncollege.com/");

        Locator searchBox = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Search"));
        searchBox.fill("earbuds");
        searchBox.press("Enter");
        //Wait to load
        page.waitForLoadState(LoadState.NETWORKIDLE);

        /*
         * Choose Filters:
         * Brand -> JBL
         * Color -> Black
         * Price -> Over $50
         */
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("brand")).click();
        page.getByText("brand JBL").first().click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Color")).click();
        page.getByText("Color Black").click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Price")).click();
        page.getByText("Price Over $50").click();
        //Wait to load
        page.waitForLoadState(LoadState.NETWORKIDLE);

        //Select product: JBL Quantum True Wireless
        page.getByTitle("JBL Quantum True Wireless").first().click();
        //wait for page to load in
        page.waitForSelector(".bned-pdp-container .product-main-info .name");

        /*
         * Instructions: AssertThat product name, SKU number, the price, and the product description.
         * */
        assertThat(page.locator(".bned-pdp-container .product-main-info .name"))
                .hasText("JBL Quantum True Wireless Noise Cancelling Gaming Earbuds- Black");

        assertThat(page.locator(".bned-price-container .bned-price-container-inner .price"))
                .hasText("$164.98");

        assertThat(page.locator(".bned-pdp-container .product-main-info .sku span"))
                .hasText("668972707");

        assertThat(page.locator(".bned-pdp-container .product-main-info .description p"))
                .isVisible();

        //Add 1 product to cart
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add to cart")).click();
        Locator itemCount = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Cart 1 items"))
                .locator(".nav-items-total").first();

        //Pause here and wait for the cart icon to reflect the change
        itemCount.waitFor(new Locator.WaitForOptions()
                .setTimeout(10000)
                .setState(WaitForSelectorState.VISIBLE));
        //Instructions: AssertThat “1 Items" in cart
        assertThat(itemCount).hasText("1");

        //Go to cart
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Cart 1 items")).click();
        Locator title = page.getByText("Your Shopping Cart (1 Item)").nth(1);
        assertThat(title).hasText("Your Shopping Cart (1 Item)");

        /*
         * Instructions:
         * - AssertThat you are at cart: “Your Shopping Cart”
         * - AssertThat the product name (JBL Quantum True Wireless Noise Cancelling Gaming
         *   Earbuds- Black), quantity (1), and price ($164.98).
         *
         * */
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("JBL Quantum True Wireless")))
                .isVisible();
        Locator qty = page.getByText("(1 Item)").nth(1);
        assertThat(qty).hasText("(1 Item)");
        assertThat(page.getByText("$").first()).isVisible();

        //Select "FAST In-Store Pickup"
        page.getByText("FAST In-Store PickupDePaul").click();
        assertThat(page.getByText("FAST In-Store PickupDePaul")).isVisible();

        /*
         * Instructions:
         *  AssertThat sidebar subtotal (164.98), handling (3.00), taxes (value is “TBD”), and estimated total (167.98).
         * */
        assertThat(page.getByText("$").nth(1)).hasText("$164.98");
        assertThat(page.getByText("$3.00", new Page.GetByTextOptions().setExact(true))).hasText("$3.00");
        assertThat(page.getByText("TBD")).isVisible();
        assertThat(page.getByText("$167.98")).isVisible();

        /*----------------------------
         * Promo code
         * Instructions:
         *  Enter promo code TEST and click APPLY (code doesn’t exist so it should fail).
         *  AssertThat promo code reject message is displayed
         * */

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter Promo Code")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter Promo Code")).fill("TEST");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Apply Promo Code")).click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        //Instructions: AssertThat promo code reject message is displayed
        assertThat(page.getByText("The coupon code entered is")).isVisible();

        //Instructions: Click "PROCEED TO CHECKOUT"
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Proceed To Checkout")).first().click();

        /* ---------------------------------------------------
         * Instructions:  TestCase Create Account Page
         * AssertThat “Create Account” label is present.
         * Select “Proceed as Guest”
         * */
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Create Account"))).isVisible();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Proceed As Guest")).click();

        /* ---------------------------------------------------
         *  TestCase Contact Information Page
         * - AssertThat you are at Contact Information page
         * - Enter a first name, a last name, an email address, a phone number
         * - AssertThat sidebar subtotal (149.98), handling (2.00), taxes (value is “TBD”), and estimated total (151.98).
         * - Click CONTINUE
         *
         * */
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Contact Information"))).isVisible();

        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("First Name (required)")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("First Name (required)")).fill("Sofia");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Last Name (required)")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Last Name (required)")).fill("Barrios");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Email address (required)")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Email address (required)")).fill("optout@depaul.edu");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Phone Number (required)")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Phone Number (required)")).fill("1234567890");

        assertThat(page.getByText("$164.98").nth(2)).isVisible();
        assertThat(page.getByText("$3.00").nth(3)).isVisible();
        assertThat(page.getByText("TBD").nth(2)).isVisible();
        assertThat(page.getByText("$167.98").nth(1)).isVisible();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue")).click();

        /*
         *  TestCase Pickup Information
         * - AssertThat Contact Information: name, email, and phone are correct.
         * - AssertThat Pick Up location (DePaul University Loop Campus & SAIC)
         * - AssertThat selected Pickup Person (“I’ll pick them up”)
         * - AssertThat Sidebar order subtotal (149.98), handling (2.00), taxes (value is “TBD”), and estimated total (151.98).
         * - AssertThat pickup item and price are correct.
         * -Click CONTINUE
         *
         *
         * */
        page.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(page.getByText("Sofia")).isVisible();
        assertThat(page.getByText("Barrios")).isVisible();
        assertThat(page.getByText("optout@depaul.edu")).isVisible();
        assertThat(page.getByText("11234567890")).isVisible();

        assertThat(page.locator("#bnedPickupPersonForm").getByText("DePaul University Loop Campus")).isVisible();
        assertThat(page.getByText("I'll pick them up")).isEnabled();

        assertThat(page.getByText("$164.98").nth(2)).isVisible();
        assertThat(page.getByText("$3.00").nth(3)).isVisible();
        assertThat(page.getByText("TBD").nth(2)).isVisible();
        assertThat(page.getByText("$167.98").nth(1)).isVisible();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue")).click();

        /* -----------------------------------------------
         * TestCase Payment Information
         * - AssertThat Sidebar order subtotal (164.98), handling (3.00), taxes (17.22), and total (185.20).
         * - AssertThat pickup item and price are correct.
         * - Click “< BACK TO CART”> (upper-right of page).
         * */

        page.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(page.getByText("$164.98").nth(2)).isVisible();
        assertThat(page.getByText("$3.00").nth(3)).isVisible();
        assertThat(page.getByText("$17.22").nth(1)).isVisible();
        assertThat(page.getByText("$185.20").nth(1)).isVisible();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("JBL Quantum True Wireless")).nth(1)).isVisible();
        assertThat(page.getByText("$164.98").nth(3)).isVisible();


        /*
        *  7. TestCase Your Shopping Cart
        * - Delete product from cart.
        * - AssertThat your cart is empty.
        * - Close window
        * */
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Back to cart")).click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Remove product JBL Quantum")).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Your cart is empty"))).isVisible();
    }

}




