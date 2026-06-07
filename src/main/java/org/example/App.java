package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) throws Exception {

        // 📥 настройки Chrome (ВАЖНО для скачивания PDF)
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("plugins.always_open_pdf_externally", true);
        prefs.put("download.default_directory", System.getProperty("user.home") + "\\Downloads");

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);

        try {
            // 🌐 открыть сайт
            driver.get("http://www.papercdcase.com");

            // 📄 читаем файл
            List<String> lines = Files.readAllLines(Paths.get("data/data.txt"));

            String artist = lines.get(0);
            String title = lines.get(1);

            // ✏️ artist + title
            driver.findElement(By.xpath("//input[@name='artist']")).sendKeys(artist);
            driver.findElement(By.xpath("//input[@name='title']")).sendKeys(title);

            // 🎵 треки (track1–track16)
            for (int i = 0; i < Math.min(16, lines.size() - 2); i++) {
                String track = lines.get(i + 2);
                driver.findElement(By.xpath("//input[@name='track" + (i + 1) + "']")).sendKeys(track);
            }

            // 🔘 radio buttons
            driver.findElement(By.xpath("//input[@name='size' and @value='a4']")).click();
            driver.findElement(By.xpath("//input[@name='template' and @value='jewel']")).click();

            // 🚀 submit
            driver.findElement(By.xpath("//input[@name='submit']")).click();

            System.out.println("Форма отправлена, ждём PDF...");

            // ⏳ ждём генерацию
            Thread.sleep(20000);

            // 📁 Downloads
            String downloadPath = System.getProperty("user.home") + "\\Downloads";
            File dir = new File(downloadPath);

            File latestFile = null;
            long startTime = System.currentTimeMillis();

            // 🔎 ищем ТОЛЬКО новый PDF
            while (System.currentTimeMillis() - startTime < 30000) {

                File[] files = dir.listFiles();

                if (files != null) {
                    for (File file : files) {

                        if (file.getName().toLowerCase().endsWith(".pdf")
                                && file.lastModified() > startTime) {

                            latestFile = file;
                            break;
                        }
                    }
                }

                if (latestFile != null) break;

                Thread.sleep(1000);
            }

            // 💾 сохраняем в result
            if (latestFile != null) {

                Path target = Paths.get("result/cd.pdf");

                Files.copy(
                        latestFile.toPath(),
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );

                System.out.println("✅ PDF успешно сохранён в result/cd.pdf");

            } else {
                System.out.println("❌ PDF не найден (проверь скачивание в Chrome)");
            }

        } finally {
            driver.quit();
        }
    }
}
