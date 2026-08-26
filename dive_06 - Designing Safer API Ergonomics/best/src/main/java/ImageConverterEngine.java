import java.util.List;

public enum ImageConverterEngine {
    DIRECTORY_LISTING(
        OperatingSystem.isWindows() ? "cmd.exe" : "ls",
        OperatingSystem.isWindows()
            ? List.of("/c", "dir")
            : List.of("-l", ".")
    );

    private final String m_relativeExecutable;
    private final List<String> m_arguments;

    ImageConverterEngine(
            String relativeExecutable,
            List<String> arguments
    ) {
        this.m_relativeExecutable = relativeExecutable;
        this.m_arguments = arguments;
    }

    String relativeExecutable() {
        return m_relativeExecutable;
    }

    List<String> arguments() {
        return m_arguments;
    }
}
