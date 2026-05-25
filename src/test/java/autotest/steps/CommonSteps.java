package autotest.steps;

import io.cucumber.java.hu.Adott;
import io.cucumber.java.hu.Amikor;
import io.cucumber.java.hu.Akkor;
import autotest.TestContext;
import autotest.pages.CartPage;
import autotest.pages.HomePage;
import autotest.pages.ProductPage;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Közös lépések – Background + kosárba helyezés segédlépés.
 */
public class CommonSteps {

    private final TestContext context;
    private final HomePage homePage;
    private final ProductPage productPage;
    private final CartPage cartPage;

    public CommonSteps(TestContext context) {
        this.context = context;
        this.homePage    = new HomePage(context.getDriver());
        this.productPage = new ProductPage(context.getDriver());
        this.cartPage    = new CartPage(context.getDriver());
    }

    // -----------------------------------------------------------------------
    // Background
    // -----------------------------------------------------------------------

    @Adott("Az {string} oldalon vagyok")
    public void azOldalon(String url) {
        homePage.navigateTo(url);
    }

    // -----------------------------------------------------------------------
    // Kosárba helyezés (Given lépés – előfeltétel)
    // -----------------------------------------------------------------------

    @Adott("Van egy termék a kosaramban")
    public void vanEgyTermekAKosaramban() {
        // Samsung galaxy s6-ot tesszük a kosárba alapból
        homePage.navigateTo("https://www.demoblaze.com");
        homePage.clickProductByName("Samsung galaxy s6");
        productPage.addToCartAndAcceptAlert();
        // Visszamegyünk a főoldalra
        homePage.navigateTo("https://www.demoblaze.com");
    }

    // -----------------------------------------------------------------------
    // Cart oldal (Given lépés)
    // -----------------------------------------------------------------------

    @Adott("A {string} oldalon vagyok")
    public void aKosarOldalon(String oldal) {
        if (oldal.equalsIgnoreCase("Cart")) {
            cartPage.navigate();
        }
    }
}