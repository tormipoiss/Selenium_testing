package com.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class GoogleTest {
    WebDriver driver = new ChromeDriver();
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

    @AfterEach
    public void finish() {
        driver.close();
        driver.quit();
    }

    @Test
    void sampleAppLogin() {
        driver.get("http://uitestingplayground.com/sampleapp");
        WebElement input = driver.findElement(By.cssSelector("input[placeholder='User Name']"));
        input.sendKeys("Tormi");
        driver.findElement(By.cssSelector("input[placeholder='********']")).sendKeys("pwd");
        driver.findElement(By.id("login")).click();

        String name = input.getAttribute("value");
        WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginstatus")));;
        assertTrue(msg.getText().contains("Welcome, " + name + "!"));
    }

    @Test
    void sampleAppLogout() {
        driver.get("http://uitestingplayground.com/sampleapp");
        WebElement input = driver.findElement(By.cssSelector("input[placeholder='User Name']"));
        input.sendKeys("Tormi");
        driver.findElement(By.cssSelector("input[placeholder='********']")).sendKeys("pwd");
        driver.findElement(By.id("login")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginstatus")));
        driver.findElement(By.id("login")).click();
        WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginstatus")));
        assertTrue(msg.getText().contains("User logged out."));
    }

    @Test
    void dynamicID() {
        driver.get("http://uitestingplayground.com/dynamicid");
        driver.findElement(By.xpath("//button[normalize-space(.)='Button with Dynamic ID']")).click();
        assertTrue(true);
    }

    @Test
    void classAttribute() {
        driver.get("http://uitestingplayground.com/classattr");
        driver.findElement(By.cssSelector("button.btn-primary")).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        assertTrue(alert.getText().toLowerCase().contains("primary"));
        alert.accept();
    }

    @Test
    void hiddenLayers() {
        driver.get("http://uitestingplayground.com/hiddenlayers");
        WebElement green = driver.findElement(By.cssSelector("#greenButton"));
        green.click();
        assertThrows(org.openqa.selenium.ElementClickInterceptedException.class,
        () -> driver.findElement(By.cssSelector("#greenButton")).click());
    }

    @Test
    void loadDelay() {
        driver.get("http://uitestingplayground.com/loaddelay");
        WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("button.btn")));
        assertTrue(btn.isDisplayed());
    }

    @Test
    void ajaxData() {
        driver.get("http://uitestingplayground.com/ajax");
        driver.findElement(By.cssSelector("#ajaxButton")).click();
        // 10 seconds is not enough
        WebElement msg = new WebDriverWait(driver, Duration.ofSeconds(20))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content p")));
        assertTrue(msg.getText().contains("Data loaded with AJAX get request."));
    }

    @Test
    void textInput() {
        driver.get("http://uitestingplayground.com/textinput");
        driver.findElement(By.cssSelector("#newButtonName")).sendKeys("Hello");
        driver.findElement(By.cssSelector("#updatingButton")).click();
        assertEquals("Hello", driver.findElement(By.cssSelector("#updatingButton")).getText());
    }

    @Test
    void scrollbars() {
        driver.get("http://uitestingplayground.com/scrollbars");
        WebElement btn = driver.findElement(By.cssSelector("#hidingButton"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", btn);
        btn.click();
        assertTrue(true);
    }

    @Test
    void overlappedElement() {
        driver.get("http://uitestingplayground.com/overlapped");
        WebElement input = driver.findElement(By.cssSelector("#name"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", input);
        input.sendKeys("abc");
        assertEquals("abc", input.getAttribute("value"));
    }

    @Test
    void visibility() {
        driver.get("http://uitestingplayground.com/visibility");
        driver.findElement(By.cssSelector("#hideButton")).click();
        assertEquals(0, driver.findElements(By.cssSelector("#removedButton")).size());
    }

    @Test
    void clickTurnsToSuccess() {
        driver.get("http://uitestingplayground.com/click");
        WebElement btn = driver.findElement(By.cssSelector("#badButton"));
        btn.click();
        wait.until(ExpectedConditions.attributeContains(By.cssSelector("#badButton"), "class", "btn-success"));
        WebElement successBtn = driver.findElement(By.cssSelector("#badButton"));
        assertTrue(successBtn.getAttribute("class").contains("btn-success"));
    }

    @Test
    void progressBar() {
        driver.get("http://uitestingplayground.com/progressbar");
        driver.findElement(By.cssSelector("#startButton")).click();

        WebElement bar = driver.findElement(By.cssSelector("#progressBar"));
        int current = 0;
        long end = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < end) {
            current = Integer.parseInt(bar.getAttribute("aria-valuenow"));
            if (current >= 75) break;
        }
        driver.findElement(By.cssSelector("#stopButton")).click();

        int stopped1 = Integer.parseInt(bar.getAttribute("aria-valuenow"));
        try { Thread.sleep(250); } catch (InterruptedException ignored) {}
        int stopped2 = Integer.parseInt(bar.getAttribute("aria-valuenow"));
        assertTrue(stopped1 >= 75 && stopped1 == stopped2);
    }

    @Test
    void mouseOver() {
        driver.get("http://uitestingplayground.com/mouseover");
        Actions actions = new Actions(driver);

        WebElement link = driver.findElement(By.cssSelector("a[title='Click me']"));
        actions.moveToElement(link).perform();
        WebElement link2 = driver.findElement(By.cssSelector("a[title='Active Link']"));
        link2.click();
        actions.moveToElement(link2).perform();
        link2.click();

        WebElement count = driver.findElement(By.cssSelector("#clickCount"));
        assertTrue(count.getText().trim().endsWith("2"));
    }

    @Test
    void shadowDom() {
        driver.get("http://uitestingplayground.com/shadowdom");
        WebElement host = driver.findElement(By.cssSelector("guid-generator"));
        SearchContext shadow = host.getShadowRoot();
        shadow.findElement(By.cssSelector("#buttonGenerate")).click();
        WebElement input = shadow.findElement(By.cssSelector("#editField"));
        assertFalse(input.getAttribute("value").isEmpty());
    }

    // @Test
    // void seleniumTest() {
    //     String title = driver.getTitle();
    //     assertTrue(title.toLowerCase().contains("web form"));
    // }

    // @Test
    // void userNamePasswordTest() {
    //     driver.findElement(By.id("my-text-id")).sendKeys("Tormi");
    //     driver.findElement(By.name("my-password")).sendKeys("1234");
    //     driver.findElement(By.cssSelector("button[type='submit']")).click();

    //     WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(5));
    //     WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("message")));;
    //     assertTrue(msg.getText().contains("Received!"));
    // }

    // @Test
    // void selectDropdown() {
    //     Select select = new Select(driver.findElement(By.name("my-select")));
    //     select.selectByVisibleText("Two");
    //     assertEquals("2", select.getFirstSelectedOption().getAttribute("value"));
    // }

    // @Test
    // void radioSelect() {
    //     WebElement r1 = driver.findElement(By.id("my-radio-1"));
    //     WebElement r2 = driver.findElement(By.id("my-radio-2"));
    //     r2.click();
    //     assertTrue(r2.isSelected());
    //     assertFalse(r1.isSelected());
    // }

    // @Test
    // void range() {
    //     WebElement range = driver.findElement(By.name("my-range"));
    //     range.sendKeys(Keys.ARROW_RIGHT);
    //     String v = range.getAttribute("value");
    //     assertNotNull(v);
    //     assertTrue(Integer.parseInt(v) > 0);
    // }

    // @Test
    // void titleTetest() {
    //     driver.get("https://www.google.com");
    //     String title = driver.getTitle();
    //     assertTrue(title.toLowerCase().contains("google"));
    //     driver.quit();
    // }
}