import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) throws IOException, InterruptedException {

        // ── 1. Load data from data/data.txt ──────────────────────────────────
        Map<String, String> data = loadData("data/data.txt");

        String artist = data.getOrDefault("artist", "");
        String title  = data.getOrDefault("title",  "");

        // ── 2. Configure ChromeDriver ─────────────────────────────────────────
        // If chromedriver is NOT on PATH, uncomment and set the path below:
        // System.setProperty("webdriver.chrome.driver", "C:/path/to/chromedriver.exe");

        Path resultDir = Paths.get("result");
        if (!Files.exists(resultDir)) {
            Files.createDirectories(resultDir);
        }

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", resultDir.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        // options.addArguments("--headless=new"); // uncomment to run without window

        WebDriver driver = new ChromeDriver(options);

        try {
            // ── 3. Open the page ──────────────────────────────────────────────
            driver.get("http://www.papercdcase.com/index.php");
            Thread.sleep(3000);

            // ── 4. Fill Artist ────────────────────────────────────────────────
            // XPath confirmed from page source: <input type="text" name="artist" ...>
            WebElement artistField = driver.findElement(By.name("artist"));
            artistField.clear();
            artistField.sendKeys(artist);

            // ── 5. Fill Title ─────────────────────────────────────────────────
            WebElement titleField = driver.findElement(By.name("title"));
            titleField.clear();
            titleField.sendKeys(title);

            // ── 6. Fill Tracks ────────────────────────────────────────────────
            // The page has 18 track fields. They are individual inputs named
            // song1, song2, ... song18  OR  indexed by table row position.
            // We use a robust approach: find all text inputs in the form,
            // skip artist (index 0) and title (index 1), rest are tracks.
            //
            // Strategy A: try By.name("song1") .. By.name("song18") first.
            // Strategy B: fallback to positional text inputs.

            boolean tracksFilledByName = fillTracksByName(driver, data);
            if (!tracksFilledByName) {
                System.out.println("Falling back to positional track filling...");
                fillTracksByPosition(driver, data);
            }

            // ── 7. Select Paper = A4 ─────────────────────────────────────────
            // Try both possible values: "a4" and "A4"
            clickRadioSafely(driver, new String[]{
                "//input[@name='papersize' and @value='a4']",
                "//input[@name='papersize' and @value='A4']",
                "//input[@name='paper' and @value='a4']",
                "//input[@name='paper' and @value='A4']"
            });

            // ── 8. Select Type = Jewel Case ───────────────────────────────────
            clickRadioSafely(driver, new String[]{
                "//input[@name='casetype' and @value='jewel']",
                "//input[@name='casetype' and @value='Jewel']",
                "//input[@name='type' and @value='jewel']",
                "//input[@name='type' and @value='Jewel Case']"
            });

            Thread.sleep(500);

            // ── 9. Submit form ────────────────────────────────────────────────
            WebElement btn = findSubmitButton(driver);
            System.out.println("Clicking submit button: " + btn.getAttribute("value"));
            btn.submit();

            // ── 10. Wait for PDF download ─────────────────────────────────────
            System.out.println("Waiting for PDF download...");
            Thread.sleep(7000);

            renameDownloadedPdf(resultDir);
            System.out.println("Done! PDF saved to result/cd.pdf");

        } finally {
            driver.quit();
        }
    }

    // ── Fill tracks by individual name (song1..song18) ────────────────────────
    private static boolean fillTracksByName(WebDriver driver, Map<String, String> data) {
        try {
            // Test if song1 exists
            driver.findElement(By.name("song1"));
            for (int i = 1; i <= 18; i++) {
                String val = data.getOrDefault("track" + i, "");
                if (!val.isEmpty()) {
                    try {
                        WebElement f = driver.findElement(By.name("song" + i));
                        f.clear();
                        f.sendKeys(val);
                    } catch (Exception ignored) {}
                }
            }
            System.out.println("Tracks filled using By.name(\"song1\"..\"song18\")");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ── Fill tracks by position among all text inputs in the form ─────────────
    // artist=pos[0], title=pos[1], tracks=pos[2..19]
    private static void fillTracksByPosition(WebDriver driver, Map<String, String> data) {
        List<WebElement> inputs = driver.findElements(
            By.xpath("//form//input[@type='text']")
        );
        System.out.println("Total text inputs found: " + inputs.size());
        // inputs[0] = artist, inputs[1] = title, inputs[2..] = tracks
        for (int i = 0; i < 18 && (i + 2) < inputs.size(); i++) {
            String val = data.getOrDefault("track" + (i + 1), "");
            if (!val.isEmpty()) {
                inputs.get(i + 2).clear();
                inputs.get(i + 2).sendKeys(val);
            }
        }
        System.out.println("Tracks filled using positional approach");
    }

    // ── Click first matching radio button from a list of XPaths ──────────────
    private static void clickRadioSafely(WebDriver driver, String[] xpaths) {
        for (String xpath : xpaths) {
            try {
                WebElement el = driver.findElement(By.xpath(xpath));
                if (!el.isSelected()) el.click();
                System.out.println("Clicked: " + xpath);
                return;
            } catch (Exception ignored) {}
        }
        System.out.println("WARNING: could not find radio button for: " + xpaths[0]);
    }

    // ── Find submit button ────────────────────────────────────────────────────
    private static WebElement findSubmitButton(WebDriver driver) {
        String[] xpaths = {
            "//input[@type='submit']",
            "//input[@type='image']",
            "//button[@type='submit']",
            "//button[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'create')]"
        };
        for (String xpath : xpaths) {
            try {
                return driver.findElement(By.xpath(xpath));
            } catch (Exception ignored) {}
        }
        throw new RuntimeException("Submit button not found!");
    }

    // ── Load key=value data file ──────────────────────────────────────────────
    private static Map<String, String> loadData(String filePath) throws IOException {
        Map<String, String> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int idx = line.indexOf('=');
                if (idx > 0) {
                    map.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
                }
            }
        }
        return map;
    }

    // ── Rename downloaded PDF to cd.pdf ───────────────────────────────────────
    private static void renameDownloadedPdf(Path resultDir) throws IOException {
        Path target = resultDir.resolve("cd.pdf");
        if (Files.exists(target)) Files.delete(target);
        try (var stream = Files.list(resultDir)) {
            stream.filter(p -> p.toString().endsWith(".pdf"))
                  .findFirst()
                  .ifPresent(p -> {
                      try {
                          Files.move(p, target);
                          System.out.println("Renamed " + p.getFileName() + " -> cd.pdf");
                      } catch (IOException e) {
                          System.err.println("Could not rename: " + e.getMessage());
                      }
                  });
        }
    }
}
