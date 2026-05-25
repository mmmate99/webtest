package autotest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object az egyes termék-oldalakhoz.
 */
public class ProductPage extends BasePage {

    private final By addToCartBtn = By.xpath("//a[text()='Add to cart']");
    private final By productTitle = By.cssSelector("h2.name");
    private final By productPrice = By.cssSelector("h3.price-container");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public String getProductTitle() {
        return getText(productTitle);
    }

    public String getProductPrice() {
        return getText(productPrice);
    }

    public void addToCart() {
        click(addToCartBtn);
    }

    /**
     * Rákattint a "Add to cart" gombra, majd elfogadja a "Product added" alertet.
     */
    public String addToCartAndAcceptAlert() {
        addToCart();
        return getAlertTextAndAccept();
    }
}