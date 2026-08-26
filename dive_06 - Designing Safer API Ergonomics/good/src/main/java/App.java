import java.io.IOException;
import java.util.List;
import org.owasp.untrust.boxedpath.PathSandbox;

public final class App {
    private App() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        final String mockImageConverter = OperatingSystem.isWindows() ? "cmd.exe" : "ls";
        PathSandbox converterDirectory = PathSandbox.boxroot(
            OperatingSystem.isWindows()
                ? "C:/Windows/System32"
                : "/usr/lib/cargo/bin/coreutils"
        );
        List<String> converterArguments = OperatingSystem.isWindows()
            ? List.of("/c", "dir")
            : List.of("-l", ".");

        Process process = new ProcessLauncher().start(
            converterDirectory,
            mockImageConverter,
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
