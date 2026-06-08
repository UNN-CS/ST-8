package com.mycompany.app;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;

public class App {
    public static void main(String[] args) {
        System.setProperty("webdriver.edge.driver", "D:\\edgedriver\\edgedriver_win64\\msedgedriver.exe");

        WebDriver driver = new EdgeDriver();

        try {
            System.out.println("=== ST-8: Заполнение формы papercdcase.com ===");

            driver.get("http://www.papercdcase.com");
            Thread.sleep(5000);

            // 1. Artist
            WebElement artist = driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[1]/td[2]/input"));
            artist.clear();
            artist.sendKeys("The Beatles");
            System.out.println("Artist: The Beatles");

            // 2. Title
            WebElement title = driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[2]/td[2]/input"));
            title.clear();
            title.sendKeys("Abbey Road");
            System.out.println("Title: Abbey Road");

            // 3. Треки
            String[] tracks = {
                    "Come Together", "Something", "Maxwell's Silver Hammer",
                    "Oh! Darling", "Octopus's Garden", "I Want You (She's So Heavy)",
                    "Here Comes the Sun", "Because", "You Never Give Me Your Money",
                    "Sun King", "Mean Mr. Mustard", "Polythene Pam",
                    "She Came In Through the Bathroom Window", "Golden Slumbers",
                    "Carry That Weight", "The End"
            };

            for (int i = 0; i < tracks.length; i++) {
                try {
                    WebElement track = driver.findElement(By.name("track" + (i + 1)));
                    track.clear();
                    track.sendKeys(tracks[i]);
                    System.out.println("Track " + (i + 1) + ": " + tracks[i]);
                    Thread.sleep(200);
                } catch (Exception e) {
                    System.out.println("Track " + (i + 1) + " не найден");
                }
            }

            // 4. Jewel case
            WebElement jewel = driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[4]/td[2]/input[2]"));
            if (!jewel.isSelected()) {
                jewel.click();
                System.out.println("Выбран Jewel Case");
            }

            // 5. A4
            WebElement a4 = driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/table/tbody/tr[5]/td[2]/input[2]"));
            if (!a4.isSelected()) {
                a4.click();
                System.out.println("Выбран формат: A4");
            }

            // 6. Кнопка Create
            WebElement submit = driver.findElement(By.xpath("/html/body/table[2]/tbody/tr/td[1]/div/form/p/input"));
            submit.click();
            System.out.println("Кнопка Create CD Case нажата");

            Thread.sleep(5000);
            System.out.println("\n=== ГОТОВО! ===");
            System.out.println("PDF сгенерирован. Сохраните его как result/cd.pdf");

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}