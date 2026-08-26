import java.io.IOException;

public final class App {
    private App() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        ImageConversionResult result = new ImageConverter(
            new ProcessLauncher()
        ).convert(ImageConverterEngine.DIRECTORY_LISTING);

        System.out.println("Mock conversion completed with exit code " + result.exitCode());
        System.exit(result.exitCode());
    }
}
