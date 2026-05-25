package autotest.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object a kosár oldalhoz (cart.html).
 */
public class CartPage extends BasePage {

    private final By cartRows         = By.cssSelector("tr.success");
    private final By deleteLinks      = By.xpath("//a[text()='Delete']");
    private final By placeOrderBtn    = By.xpath("//button[text()='Place Order']");
    private final By totalAmount      = By.id("totalp");

    // Place Order modal
    private final By orderModal       = By.id("orderModal");
    private final By orderName        = By.id("name");
    private final By orderCard        = By.id("card");
    private final By orderMonth       = By.id("month");
    private final By orderYear        = By.id("year");
    private final By purchaseBtn      = By.xpath("//button[text()='Purchase']");

    // Confirmation
    private final By confirmationHeader = By.cssSelector(".sweet-alert h2");
    private final By confirmOkBtn       = By.cssSelector(".sweet-alert button.confirm");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void navigate() {
        driver.get("https://www.demoblaze.com/cart.html");
        sleep(2000); // AJAX tábla betöltése
    }

    // -----------------------------------------------------------------------
    // Kosár tartalom
    // -----------------------------------------------------------------------

    /**
     * Igaz, ha a megadott nevű termék szerepel a kosárban.
     */
    public boolean isProductInCart(String productName) {
        try {
            List<WebElement> rows = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(cartRows));
            return rows.stream()
                    .anyMatch(row -> row.getText().contains(productName));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * A kosár összes sorának száma.
     */
    public int getCartRowCount() {
        try {
            return driver.findElements(cartRows).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Az első termék törlése a kosárból.
     */
    public void deleteFirstItem() {
        try {
            // Várjuk, hogy a törlés linkek megjelenjenek
            List<WebElement> links = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(deleteLinks));

            if (!links.isEmpty()) {
                // Görgessünk a törlés linkhez
                WebElement deleteLink = links.get(0);
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView(true);", deleteLink);
                sleep(500);

                deleteLink.click();
                sleep(2000); // AJAX frissítés bevárása
            }
        } catch (TimeoutException e) {
            // Nincs termék a kosárban
        }
    }

    /**
     * Megvárja, hogy a kosár üres legyen (max 5 mp).
     */
    public boolean isCartEmpty() {
        try {
            wait.until(driver -> driver.findElements(cartRows).isEmpty());
            return true;
        } catch (TimeoutException e) {
            return driver.findElements(cartRows).isEmpty();
        }
    }

    // -----------------------------------------------------------------------
    // Kosár összege
    // -----------------------------------------------------------------------

    public String getTotalAmount() {
        try {
            return waitForVisible(totalAmount).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    // -----------------------------------------------------------------------
    // Place Order folyamat
    // -----------------------------------------------------------------------

    public void clickPlaceOrder() {
        click(placeOrderBtn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(orderModal));
    }

    public void fillOrderForm(String name, String card, String month, String year) {
        type(orderName, name);
        type(orderCard, card);
        type(orderMonth, month);
        type(orderYear, year);
    }

    public void submitPurchase() {
        click(purchaseBtn);
    }

    public String getConfirmationMessage() {
        return getText(confirmationHeader);
    }

    public void acceptConfirmation() {
        click(confirmOkBtn);
    }
}