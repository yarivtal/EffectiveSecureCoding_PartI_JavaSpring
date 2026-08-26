import java.io.IOException;
import org.owasp.untrust.boxedpath.PathSandbox;

public final class ImageConverter {
    private static final PathSandbox IMAGE_CONVERTERS = PathSandbox.boxroot(
        OperatingSystem.isWindows()
            ? "C:/Windows/System32"
            : "/usr/lib/cargo/bin/coreutils"
    );

    private final ProcessLauncher m_processLauncher;

    public ImageConverter(ProcessLauncher processLauncher) {
        this.m_processLauncher = processLauncher;
    }

    public ImageConversionResult convert(
            ImageConverterEngine engine
    ) throws IOException, InterruptedException {
        Process process = m_processLauncher.start(
            IMAGE_CONVERTERS,
            engine.relativeExecutable(),
            engine.arguments()
        );

        return new ImageConversionResult(process.waitFor());
    }
}
