import java.nio.file.Files;
import java.nio.file.Path;

public class App {

    public static void main(String[] args) {
        try {
            CdCaseDataReader reader = new CdCaseDataReader();
            CdCaseData data = reader.read(AppConfig.DATA_FILE);

            Path resultDir = AppConfig.RESULT_DIR;
            CdCaseGenerator generator = new CdCaseGenerator(new DownloadWaiter());
            Path output = generator.generate(data, resultDir);

            if (!Files.exists(output)) {
                throw new IllegalStateException("Output PDF was not created: " + output);
            }

            System.out.println("Saved to " + output.toAbsolutePath());
        } catch (Exception exception) {
            System.err.println("Error: " + exception.getMessage());
            exception.printStackTrace(System.err);
            System.exit(1);
        }
    }
}
