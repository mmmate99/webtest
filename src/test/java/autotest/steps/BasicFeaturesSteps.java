package autotest.steps;

import io.cucumber.java.en.When;
import io.cucumber.java.hu.Adott;
import io.cucumber.java.hu.Amikor;
import io.cucumber.java.hu.Akkor;
import autotest.TestContext;
import autotest.pages.CartPage;
import autotest.pages.HomePage;
import autotest.pages.ProductPage;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Lépésdefiníciók az "alapfunkciok.feature" fájlhoz.
 *
 * Scenario-k:
 *  1. Kapcsolati űrlap kitöltése
 *  2. Videó lejátszó ellenőrzése
 *  3. Termék kosárba helyezése vendégként
 *  4. Termék eltávolítása a kosárból
 *  5. Sikeres vásárlás folyamata (E2E)
 */
public class BasicFeaturesSteps {

    private final TestContext context;
    private final HomePage homePage;
    private final ProductPage productPage;
    private final CartPage cartPage;

    private String lastAlertText = "";

    public BasicFeaturesSteps(TestContext context) {
        this.context     = context;
        this.homePage    = new HomePage(context.getDriver());
        this.productPage = new ProductPage(context.getDriver());
        this.cartPage    = new CartPage(context.getDriver());
    }

    // ===================================================================
    // Scenario 1 – Kapcsolati űrlap kitöltése
    // ===================================================================

    @Amikor("Rákattintok a {string} menüpontra")
    public void rakattintokAMenupontra(String menuPont) {
        switch (menuPont) {
            case "Contact"  -> homePage.openContactModal();
            case "About us" -> homePage.openAboutUsModal();
            case "Log in"   -> homePage.openLoginModal();
            case "Sign up"  -> homePage.openSignupModal();
            default         -> throw new IllegalArgumentException("Ismeretlen menüpont: " + menuPont);
        }
    }

    @Amikor("Rákattintok az {string} menüpontra")
    public void rakattintokAzMenupontra(String menuPont) {
        rakattintokAMenupontra(menuPont);  // delegálás a meglévő metódushoz
    }

    @Amikor("Kitöltöm az emailt: {string}, a nevet: {string} és az üzenetet: {string}")
    public void kitoltomAzEmailt(String email, String nev, String uzenet) {
        homePage.fillContactForm(email, nev, uzenet);
    }

    @Amikor("Rákattintok a {string} gombra")
    public void rakattintokAGombra(String gomb) {
        switch (gomb) {
            case "Send message" -> homePage.sendContactMessage();
            case "Add to cart"  -> productPage.addToCart();
            case "Log in"       -> homePage.submitLogin();
            case "Sign up"      -> homePage.submitSignup();
            case "Place Order"  -> cartPage.clickPlaceOrder();
            case "Purchase"     -> cartPage.submitPurchase();
            default             -> throw new IllegalArgumentException("Ismeretlen gomb: " + gomb);
        }
    }

    @Akkor("Megjelenik egy visszaigazoló felugró ablak {string} üzenettel")
    public void megjelenikvissszaigazolasAlert(String elvartSzoveg) {
        String alertSzoveg = homePage.getAlertTextAndAccept();
        assertTrue(alertSzoveg.contains(elvartSzoveg),
                "Alert szövege nem tartalmazza: '" + elvartSzoveg + "', kapott: '" + alertSzoveg + "'");
    }

    // ===================================================================
    // Scenario 2 – Videó lejátszó ellenőrzése
    // ===================================================================

    @Akkor("Egy modális ablaknak kell megjelennie egy videó lejátszóval")
    public void egModalAblakMegjelenik() {
        assertTrue(homePage.isVideoPlayerDisplayed(),
                "A videó lejátszó nem látható az About Us modálban!");
    }

    @Amikor("Bezárom a modális ablakot")
    public void bezaromAModaliAblakot() {
        homePage.closeAboutUsModal();
    }

    // ===================================================================
    // Scenario 3 – Termék kosárba helyezése vendégként
    // ===================================================================

    @Amikor("Kiválasztom a {string} terméket")
    public void kivalasztomATermeket(String termekNev) {
        homePage.clickProductByName(termekNev);
    }

    @Amikor("Rákattintok az {string} gombra")
    public void rakattintokAzAddToCartGombra(String gombSzoveg) {
        if ("Add to cart".equals(gombSzoveg)) {
            productPage.addToCart();
        } else {
            throw new IllegalArgumentException("Ismeretlen gomb: " + gombSzoveg);
        }
    }

    @Akkor("Elfogadom a {string} visszaigazoló üzenetet")
    public void elfogadomAVissszaigazolasUzenetet(String elvart) {
        lastAlertText = productPage.getAlertTextAndAccept();
        assertTrue(lastAlertText.contains(elvart),
                "Az alert nem tartalmazza: '" + elvart + "', kapott: '" + lastAlertText + "'");
    }

    @Akkor("A {string} oldalon látnom kell a {string} terméket")
    public void aKosarOldalon_latnom(String oldal, String termekNev) {
        if ("Cart".equals(oldal)) {
            cartPage.navigate();
            assertTrue(cartPage.isProductInCart(termekNev),
                    "A '" + termekNev + "' termék nem szerepel a kosárban!");
        }
    }

    // ===================================================================
    // Scenario 4 – Termék eltávolítása a kosárból
    // ===================================================================

    @Amikor("A {string} oldalon rákattintok a {string} gombra")
    public void aKosarOldalon_rakattintok(String oldal, String gomb) {
        if ("Cart".equals(oldal) && "Delete".equals(gomb)) {
            cartPage.navigate();
            cartPage.deleteFirstItem();
        }
    }

    @Akkor("A terméknek el kell tűnnie a listából")
    public void aTermekElTunik() {
        assertTrue(cartPage.isCartEmpty(),
                "A kosár nem üres törlés után!");
    }

    // ===================================================================
    // Scenario 5 – Sikeres vásárlás (E2E)
    // ===================================================================

    @Amikor("Kitöltöm a rendelési adatokat \\(Név: {string}, Kártya: {string}, Hónap: {string}, Év: {string}\\)")
    public void kitoltomARendelesiAdatokat(String nev, String kartya, String honap, String ev) {
        cartPage.fillOrderForm(nev, kartya, honap, ev);
    }

    @Akkor("Megjelenik a {string} üzenet")
    public void megjelenikazUzenet(String elvartSzoveg) {
        String visszaigazolas = cartPage.getConfirmationMessage();
        assertTrue(visszaigazolas.contains(elvartSzoveg),
                "A visszaigazoló üzenet nem tartalmazza: '" + elvartSzoveg +
                        "', kapott: '" + visszaigazolas + "'");
        cartPage.acceptConfirmation();
    }
}