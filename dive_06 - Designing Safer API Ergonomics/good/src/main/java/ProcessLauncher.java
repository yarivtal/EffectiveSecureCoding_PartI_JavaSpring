import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;

public final class ProcessLauncher {
    public Process start(
            PathSandbox executionSandbox,
            String relativeExecutable,
            List<String> arguments
    ) throws IOException {
        BoxedPath executable =
            executionSandbox.resolve(relativeExecutable);

        List<String> commandLine = new ArrayList<>();
        commandLine.add(executable.toString());
        commandLine.addAll(arguments);

        return new ProcessBuilder(commandLine).inheritIO().start();
    }
}
