package autotest.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.github.bonigarcia.wdm.WebDriverManager;
import autotest.TestContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void setUp() {
        // WebDriverManager automatikusan letölti a megfelelő ChromeDrivert
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        // Alap beállítások
        options.addArguments("--remote-allow-origins=*"); // Engedélyezzük a távoli kapcsolatokat
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-popup-blocking");

        // Ha fej nélkül szeretnéd futtatni, vedd ki a kommentet
        // options.addArguments("--headless");

        try {
            WebDriver driver = new ChromeDriver(options);
            driver.manage().window().maximize();
            context.setDriver(driver);
        } catch (Exception e) {
            System.err.println("Nem sikerült elindítani a Chrome böngészőt: " + e.getMessage());
            throw new RuntimeException("Chrome driver indítási hiba", e);
        }
    }

    @After
    public void tearDown() {
        WebDriver driver = context.getDriver();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                System.err.println("Hiba a böngésző leállításakor: " + e.getMessage());
            }
        }
    }
}