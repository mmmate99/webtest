package autotest.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object a Demoblaze főoldalához és a navigációs elemekhez.
 */
public class HomePage extends BasePage {

    // -----------------------------------------------------------------------
    // Locators – navigáció
    // -----------------------------------------------------------------------
    private final By navContact    = By.linkText("Contact");
    private final By navAboutUs    = By.linkText("About us");
    private final By navCart       = By.linkText("Cart");
    private final By navLogin      = By.id("login2");
    private final By navSignup     = By.id("signin2");

    // -----------------------------------------------------------------------
    // Locators – Contact modal
    // -----------------------------------------------------------------------
    private final By contactModal      = By.id("exampleModal");
    private final By contactEmail      = By.id("recipient-email");
    private final By contactName       = By.id("recipient-name");
    private final By contactMessage    = By.id("message-text");
    private final By contactSendBtn    = By.xpath("//button[text()='Send message']");

    // -----------------------------------------------------------------------
    // Locators – About Us modal
    // -----------------------------------------------------------------------
    private final By aboutUsModal      = By.id("videoModal");
    private final By aboutUsCloseBtn   = By.xpath("//div[@id='videoModal']//button[@class='close']");
    private final By videoPlayer       = By.id("example-video_html5_api");

    // -----------------------------------------------------------------------
    // Locators – Login modal
    // -----------------------------------------------------------------------
    private final By loginModal        = By.id("logInModal");
    private final By loginUsername     = By.id("loginusername");
    private final By loginPassword     = By.id("loginpassword");
    private final By loginBtn          = By.xpath("//button[text()='Log in']");

    // -----------------------------------------------------------------------
    // Locators – Signup modal
    // -----------------------------------------------------------------------
    private final By signupModal       = By.id("signInModal");
    private final By signupUsername    = By.id("sign-username");
    private final By signupPassword    = By.id("sign-password");
    private final By signupBtn         = By.xpath("//button[text()='Sign up']");

    // -----------------------------------------------------------------------
    // Locators – Kategóriák & termékek
    // -----------------------------------------------------------------------
    private final By categoryPhones    = By.xpath("//a[text()='Phones']");
    private final By categoryLaptops   = By.xpath("//a[text()='Laptops']");
    private final By categoryMonitors  = By.xpath("//a[text()='Monitors']");
    private final By productCards      = By.cssSelector(".card-title a");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // -----------------------------------------------------------------------
    // Navigáció
    // -----------------------------------------------------------------------

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void openContactModal() {
        click(navContact);
        wait.until(ExpectedConditions.visibilityOfElementLocated(contactModal));
    }

    public void openAboutUsModal() {
        click(navAboutUs);
        wait.until(ExpectedConditions.visibilityOfElementLocated(aboutUsModal));
    }

    public void goToCart() {
        click(navCart);
    }

    public void openLoginModal() {
        click(navLogin);
        wait.until(ExpectedConditions.visibilityOfElementLocated(loginModal));
    }

    public void openSignupModal() {
        click(navSignup);
        wait.until(ExpectedConditions.visibilityOfElementLocated(signupModal));
    }

    // -----------------------------------------------------------------------
    // Contact modal
    // -----------------------------------------------------------------------

    public void fillContactForm(String email, String name, String message) {
        type(contactEmail, email);
        type(contactName, name);
        type(contactMessage, message);
    }

    public void sendContactMessage() {
        click(contactSendBtn);
    }

    // -----------------------------------------------------------------------
    // About Us modal
    // -----------------------------------------------------------------------

    public boolean isVideoPlayerDisplayed() {
        try {
            return waitForVisible(videoPlayer).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void closeAboutUsModal() {
        click(aboutUsCloseBtn);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(aboutUsModal));
        // A videó leállítása JS-sel, hogy ne zavarja a következő teszteket
        try {
            ((JavascriptExecutor) driver)
                    .executeScript("var v = document.getElementById('example-video_html5_api'); if(v) v.pause();");
        } catch (Exception ignored) {}
    }

    // -----------------------------------------------------------------------
    // Login
    // -----------------------------------------------------------------------

    public void fillLoginForm(String username, String password) {
        type(loginUsername, username);
        type(loginPassword, password);
    }

    public void submitLogin() {
        click(loginBtn);
    }

    /**
     * Visszaadja a bejelentkezési hiba alert szövegét és elfogadja.
     */
    public String getLoginAlertAndAccept() {
        return getAlertTextAndAccept();
    }

    // -----------------------------------------------------------------------
    // Signup
    // -----------------------------------------------------------------------

    public void fillSignupForm(String username, String password) {
        type(signupUsername, username);
        type(signupPassword, password);
    }

    public void submitSignup() {
        click(signupBtn);
    }

    public String getSignupAlertAndAccept() {
        return getAlertTextAndAccept();
    }

    // -----------------------------------------------------------------------
    // Kategóriák
    // -----------------------------------------------------------------------

    public void selectCategory(String category) {
        // Kategória-specifikus "jelzőtermék" amit biztosan tartalmaz a lista
        String expectedFirstProduct = switch (category) {
            case "Phones"   -> "Samsung galaxy s6";
            case "Laptops"  -> "Sony vaio i5";
            case "Monitors" -> "Apple monitor 24";
            default -> throw new IllegalArgumentException("Ismeretlen kategória: " + category);
        };

        switch (category) {
            case "Phones"   -> click(categoryPhones);
            case "Laptops"  -> click(categoryLaptops);
            case "Monitors" -> click(categoryMonitors);
        }

        // Várjuk, hogy a kategória első terméke megjelenjen a listában
        By expectedProduct = By.xpath(
                "//a[@class='hrefch' and normalize-space(text())='" + expectedFirstProduct + "']"
        );
        wait.until(ExpectedConditions.visibilityOfElementLocated(expectedProduct));
        sleep(500);
    }

    public void clickProductByName(String name) {
        By nextButton = By.id("next2");
        int maxPages = 5;

        for (int page = 0; page < maxPages; page++) {
            // Várunk, hogy legalább egy termék megjelenjen
            wait.until(ExpectedConditions.presenceOfElementLocated(productCards));
            sleep(2000);

            List<WebElement> allLinks = driver.findElements(productCards);
            for (WebElement link : allLinks) {
                if (link.getText().trim().equals(name)) {
                    ((JavascriptExecutor) driver)
                            .executeScript("arguments[0].scrollIntoView({block:'center'});", link);
                    sleep(300);
                    link.click();
                    return;
                }
            }

            // Nem volt ezen az oldalon – lapozás
            List<WebElement> nextBtns = driver.findElements(nextButton);
            if (nextBtns.isEmpty() || !nextBtns.get(0).isDisplayed()) break;

            // Az aktuális kártyák listájának első elemét elmentjük referenciának
            String firstCardBefore = allLinks.isEmpty() ? "" : allLinks.get(0).getText().trim();

            nextBtns.get(0).click();

            // Várjuk, hogy az első kártya szövege megváltozzon → új oldal betöltve
            try {
                wait.until(driver -> {
                    try{
                        List<WebElement> cards = driver.findElements(productCards);
                        if (cards.isEmpty()) return false;
                        String firstNow = cards.get(0).getText().trim();
                        return !firstNow.isEmpty() && !firstNow.equals(firstCardBefore);
                    }catch(StaleElementReferenceException e) {
                        return false;
                    }
                });
            } catch (TimeoutException te) {
                sleep(2500); // fallback
            }
        }
        throw new NoSuchElementException("Nem található termék: " + name);
    }


    public String getProductPriceByName(String productName) {
        By nextButton = By.id("next2");
        int maxPages = 5;

        for (int page = 0; page < maxPages; page++) {
            wait.until(ExpectedConditions.presenceOfElementLocated(productCards));

            // Itt is a 'contains' a biztonságosabb
            By priceLocator = By.xpath("//a[contains(text(),'" + productName + "')]/ancestor::div[@class='card-block']//h5");

            try {
                WebElement priceEl = driver.findElement(priceLocator);
                return priceEl.getText().trim();
            } catch (NoSuchElementException e) {
                if (!handlePagination(nextButton)) break;
            }
        }
        throw new NoSuchElementException("Nem található termék ára: " + productName);
    }

    // Segédmetódus a lapozáshoz, hogy ne ismételd a kódot
    private boolean handlePagination(By nextButton) {
        try {
            List<WebElement> nextButtons = driver.findElements(nextButton);
            if (nextButtons.isEmpty() || !nextButtons.get(0).isDisplayed()) return false;

            WebElement next = nextButtons.get(0);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", next);
            sleep(500);
            next.click();
            wait.until(ExpectedConditions.stalenessOf(next));
            sleep(1000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Az első látható termék neve a rácsban.
     */
    public String getFirstProductName() {
        List<WebElement> cards = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
        return cards.get(0).getText().trim();
    }
}