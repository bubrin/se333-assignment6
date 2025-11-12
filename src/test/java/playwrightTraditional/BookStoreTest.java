package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import org.junit.jupiter.api.*;

public class BookStoreTest {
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
    @DisplayName("TestCase-BookStore")
    void testProduct() {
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
        * Filters:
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
        * Verify:
        * - Product name
        * - Price
        * - SKU
        * - description (existence)
        * */
        assertThat(page.locator(".bned-pdp-container .product-main-info .name"))
                .hasText("JBL Quantum True Wireless Noise Cancelling Gaming Earbuds- Black");

        assertThat(page.locator(".bned-price-container .bned-price-container-inner .price"))
                .hasText("$164.98");

        assertThat(page.locator(".bned-pdp-container .product-main-info .sku span"))
                .hasText("668972707");

        assertThat(page.locator(".bned-pdp-container .product-main-info .description p"))
                .isVisible();

        //Add product to cart
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add to cart")).click();
        Locator itemCount = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Cart 1 items"))
                .locator(".nav-items-total").first();
        //Wait for cart to register product has been added
        itemCount.waitFor(new Locator.WaitForOptions()
                .setTimeout(10000)
                .setState(WaitForSelectorState.VISIBLE));
        //Verify cart is reflective of 1 product added
        assertThat(itemCount).hasText("1");

        //Go to cart
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Cart 1 items")).click();
    }
}
