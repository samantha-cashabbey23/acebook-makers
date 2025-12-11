package com.makersacademy.acebook.feature;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.Alert;



public class SearchBarTest {

    WebDriver driver;

    @Before
    public void setup() {
        driver = new ChromeDriver();
    }

    @After
    public void tearDown() {
        driver.close();
    }


    @Test
    public void blurredSearchBarForLoggedOutUsers() {
        driver.get("http://localhost:8080/");

        WebElement blurredWrapper = driver.findElement(By.className("blurred-wrapper"));
        Assert.assertTrue(blurredWrapper.isDisplayed());

        WebElement blurredInput = blurredWrapper.findElement(By.className("search-input"));
        Assert.assertTrue(blurredInput.isDisplayed());
        Assert.assertEquals("true", blurredInput.getAttribute("disabled"));
    }

    @Test
    public void popUpAppearsWhenLoggedOutUsersClick() {
        driver.get("http://localhost:8080/");
        WebElement blurredSearch = driver.findElement(By.className("blurred-wrapper"));
        blurredSearch.click();
        Alert alert = driver.switchTo().alert();   // CREATE THE ALERT VARIABLE
        String alertText = alert.getText();
        Assert.assertEquals("Please sign in or sign up to use search.", alertText);
        alert.accept();
    }




}

