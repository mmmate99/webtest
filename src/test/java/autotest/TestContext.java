package autotest;

import org.openqa.selenium.WebDriver;

/**
 * Megosztott kontextus objektum – a PicoContainer injektálja minden Step-osztályba.
 * Így egyetlen WebDriver-példány fut az egész scenarion keresztül.
 */
public class TestContext {

    private WebDriver driver;
    private String lastProductName;

    public WebDriver getDriver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public String getLastProductName() {
        return lastProductName;
    }

    public void setLastProductName(String lastProductName) {
        this.lastProductName = lastProductName;
    }
}