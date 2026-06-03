package com.mycompany.app;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

final class PaperCdCasePage {
    private static final String PAGE_URL = "http://www.papercdcase.com/";

    private final WebDriver driver;

    PaperCdCasePage(WebDriver driver) {
        this.driver = driver;
    }

    void open() {
        driver.get(PAGE_URL);
    }

    void fillCover(AlbumCoverData cover) {
        type(By.name("artist"), cover.artist());
        type(By.name("title"), cover.title());

        List<WebElement> trackFields = driver.findElements(By.cssSelector("input[name^='track']"));
        for (int i = 0; i < cover.tracks().size() && i < trackFields.size(); i++) {
            WebElement field = trackFields.get(i);
            field.clear();
            field.sendKeys(cover.tracks().get(i));
        }
    }

    void selectA4JewelCase() {
        selectRadio(By.xpath("//input[@name='size' and @value='a4']"));
        selectRadio(By.xpath("//input[@name='template' and @value='jewel']"));
    }

    void submit() {
        driver.findElement(By.name("submit")).submit();
    }

    private void type(By locator, String value) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(value);
    }

    private void selectRadio(By locator) {
        WebElement radio = driver.findElement(locator);
        if (!radio.isSelected()) {
            radio.click();
        }
    }
}
