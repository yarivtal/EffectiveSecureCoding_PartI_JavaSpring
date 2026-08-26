import java.io.IOException;
import java.util.List;

public final class App {
    private App() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        final String mockImageConverter = OperatingSystem.isWindows() ? "cmd.exe" : "ls";
        List<String> converterArguments = OperatingSystem.isWindows()
            ? List.of("/c", "dir")
            : List.of("-l", ".");

        Process process = new ProcessLauncher().start(
            new ServerTrustedCommand(mockImageConverter),
            converterArguments
        );

        System.exit(process.waitFor());
    }
}

final class OperatingSystem {
    private OperatingSystem() {
    }

    static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
