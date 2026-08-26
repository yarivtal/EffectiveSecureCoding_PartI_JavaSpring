public final class OperatingSystem {
    private OperatingSystem() {
    }

    static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
