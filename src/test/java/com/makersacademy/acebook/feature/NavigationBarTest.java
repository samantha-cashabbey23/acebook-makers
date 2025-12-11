package com.makersacademy.acebook.feature;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class NavigationBarTest {

    WebDriver driver;

    @Before
    public void setup() {
        driver = new ChromeDriver();
    }

    @After
    public void tearDown() {
        driver.close();
    }


    // Test for non logged in users
    @Test
    public void navbarLoadsOnHomepage() {
        driver.get("http://localhost:8080/");
        WebElement navbar = driver.findElement(By.className("topnav"));
        Assert.assertTrue(navbar.isDisplayed());
    }
    // test for navbar for loggedin users - can't be done as euth0 page comes up.
    /* @Test
    public void navbarLoadsOnWelcomePageForSignedInUsers() {
        driver.get("http://localhost:8080/welcome");

        WebElement navbar = driver.findElement(By.className("topnav"));

        Assert.assertTrue(navbar.isDisplayed());
    }
*/

    // test to show navbar has right elements
    @Test
    public void navbarContainsLogoSearchBarAndSignInButton() {
        driver.get("http://localhost:8080/");
        WebElement logo = driver.findElement(By.className("logo-placeholder"));
        Assert.assertTrue(logo.isDisplayed());
        WebElement searchBar = driver.findElement(By.className("search-input"));
        Assert.assertTrue(searchBar.isDisplayed());
        WebElement signInBtn = driver.findElement(By.className("btn-login"));
        Assert.assertTrue(signInBtn.isDisplayed());
    }

    //Signin/Signup button works and auth0 form appears

    @Test
    public void clickingSignInButtonRedirectsToAuth0Login() throws InterruptedException {
        driver.get("http://localhost:8080/");
        WebElement signInButton = driver.findElement(By.className("btn-login"));
        Assert.assertTrue(signInButton.isDisplayed());
        signInButton.click();
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("auth0.com"));
    }

}
