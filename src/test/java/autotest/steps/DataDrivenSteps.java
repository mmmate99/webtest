package autotest.steps;

import io.cucumber.java.hu.Adott;
import io.cucumber.java.hu.Amikor;
import io.cucumber.java.hu.Akkor;
import autotest.TestContext;
import autotest.pages.CartPage;
import autotest.pages.HomePage;
import autotest.pages.ProductPage;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Lépésdefiníciók az "adatvezérelt.feature" fájlhoz (Scenario Outline-ok).
 *
 * Outline-ok:
 *  1. Kategória váltás ellenőrzése
 *  2. Bejelentkezési folyamat validációja
 *  3. Regisztrációs hibaellenőrzés
 *  4. Termék árának ellenőrzése a listában
 *  5. Több termék kosárba tétele egymás után
 */
public class DataDrivenSteps {

    private final TestContext context;
    private final HomePage homePage;
    private final ProductPage productPage;
    private final CartPage cartPage;

    public DataDrivenSteps(TestContext context) {
        this.context     = context;
        this.homePage    = new HomePage(context.getDriver());
        this.productPage = new ProductPage(context.getDriver());
        this.cartPage    = new CartPage(context.getDriver());
    }

    // ===================================================================
    // Outline 1 – Kategória váltás ellenőrzése
    // ===================================================================

    @Amikor("A kategóriák közül kiválasztom a {string} opciót")
    public void aKategoriaKozulKivalasztom(String kategoria) {
        homePage.selectCategory(kategoria);
    }

    @Akkor("Csak {string} típusú termékeknek kell megjelenniük")
    public void csakAdottTipusuTermekek(String elsoTermek) {
        String elsoNev = homePage.getFirstProductName();
        assertEquals(elsoTermek, elsoNev,
                "Az első termék neve nem egyezik! Várt: '" + elsoTermek +
                        "', kapott: '" + elsoNev + "'");
    }

    // ===================================================================
    // Outline 2 – Bejelentkezési folyamat validációja
    // ===================================================================

    @Amikor("Megadom a felhasználónevet: {string} és a jelszót: {string}")
    public void megadomAFelhasznalonetEsJelszot(String user, String pass) {
        homePage.fillLoginForm(user, pass);
    }

    @Amikor("A {string} gombra kattintok")
    public void aGombraKattintok(String gombNev) {
        switch (gombNev) {
            case "Log in"  -> homePage.submitLogin();
            case "Sign up" -> homePage.submitSignup();
            default        -> throw new IllegalArgumentException("Ismeretlen gomb: " + gombNev);
        }
    }

    @Akkor("A hibaüzenetnek {string} szöveget kell tartalmaznia")
    public void aHibauzenetnek(String elvaratSzoveg) {
        String alertSzoveg = homePage.getLoginAlertAndAccept();
        assertTrue(alertSzoveg.contains(elvaratSzoveg),
                "Az alert nem tartalmazza: '" + elvaratSzoveg + "', kapott: '" + alertSzoveg + "'");
    }

    // ===================================================================
    // Outline 3 – Regisztrációs hibaellenőrzés
    // ===================================================================

    @Amikor("Megadom a regisztrációs nevet: {string} és jelszót: {string}")
    public void megadomARegisztraciósNevet(String user, String pass) {
        homePage.fillSignupForm(user, pass);
    }

    @Akkor("Megjelenik a hiba: {string}")
    public void megjelenikaHiba(String elvaratHiba) {
        String alertSzoveg = homePage.getSignupAlertAndAccept();
        assertTrue(alertSzoveg.contains(elvaratHiba),
                "A signup alert nem tartalmazza: '" + elvaratHiba + "', kapott: '" + alertSzoveg + "'");
    }

    // ===================================================================
    // Outline 4 – Termék árának ellenőrzése a listában
    // ===================================================================

    @Amikor("A főoldalon megkeresem a {string} nevű elemet")
    public void aFooldalon_megkeresem(String termekNev) {
        // Eltároljuk a nevet, hogy az Akkor lépésben is elérhető legyen
        context.setLastProductName(termekNev);
        // Biztosítjuk, hogy a főoldalon vagyunk
        homePage.navigateTo("https://www.demoblaze.com");
        // Várjuk, hogy a terméklista betöltődjön
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Akkor("Az árának {string} értékűnek kell lennie")
    public void azAranakErtekuNekKell(String elvaratAr) {
        String termekNev = context.getLastProductName();
        String arSzoveg = homePage.getProductPriceByName(termekNev);

        // Az ár formátuma lehet "$820" vagy "820"
        String tisztitottAr = arSzoveg.replace("$", "").trim();
        String tisztitottElvart = elvaratAr.replace("$", "").trim();

        assertEquals(tisztitottElvart, tisztitottAr,
                "Termék ár nem egyezik! Várt: '" + elvaratAr + "', kapott: '" + arSzoveg + "'");
    }

    // ===================================================================
    // Outline 5 – Több termék kosárba tétele egymás után
    // ===================================================================

    @Amikor("Kiválasztom a {string} terméket és a kosárba teszem")
    public void kivalasztomEsKosarba(String termekNev) {
        homePage.navigateTo("https://www.demoblaze.com");
        homePage.clickProductByName(termekNev);
        productPage.addToCartAndAcceptAlert();
    }

    @Amikor("Visszatérek a főoldalra")
    public void visszaterekAFooldalra() {
        homePage.navigateTo("https://www.demoblaze.com");
    }

    @Akkor("A kosár összértékének tartalmaznia kell a {string} árát")
    public void aKosarOsszertekeTargalmaz(String termekNev) {
        cartPage.navigate();
        assertTrue(cartPage.isProductInCart(termekNev),
                "A kosárban nem található: '" + termekNev + "'");
    }
}