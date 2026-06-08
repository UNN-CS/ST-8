import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class PaperCdCasePage {

    private static final By ARTIST_FIELD = By.name("artist");
    private static final By TITLE_FIELD = By.name("title");
    private static final By FORCE_SAVE_AS = By.name("force_saveas");
    private static final By SUBMIT_BUTTON = By.name("submit");
    private static final By PAPER_SIZE_A4 = By.cssSelector("input[name='size'][value='a4']");
    private static final By TEMPLATE_JEWEL = By.cssSelector("input[name='template'][value='jewel']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PaperCdCasePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void waitForForm() {
        wait.until(ExpectedConditions.presenceOfElementLocated(ARTIST_FIELD));
    }

    public void setArtist(String artist) {
        driver.findElement(ARTIST_FIELD).sendKeys(artist);
    }

    public void setTitle(String title) {
        driver.findElement(TITLE_FIELD).sendKeys(title);
    }

    public void setTrack(int index, String trackName) {
        driver.findElement(By.name("track" + index)).sendKeys(trackName);
    }

    public void selectPaperSizeA4() {
        driver.findElement(PAPER_SIZE_A4).click();
    }

    public void selectJewelCase() {
        driver.findElement(TEMPLATE_JEWEL).click();
    }

    public void enableForceSaveAs() {
        WebElement checkbox = driver.findElement(FORCE_SAVE_AS);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

    public void submit() {
        driver.findElement(SUBMIT_BUTTON).click();
    }
}
