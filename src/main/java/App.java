import java.nio.file.Path;
import java.nio.file.Paths;

public class App {

    private static final Path DATA_FILE  = Paths.get("data/data.txt");
    private static final Path RESULT_DIR = Paths.get("result");

    public static void main(String[] args) throws Exception {
        CdCaseData data = new CdCaseDataReader().read(DATA_FILE);
        Path pdf = new CdCaseGenerator(RESULT_DIR).generate(data);
        System.out.println("CD cover saved: " + pdf.toAbsolutePath());
    }
}
