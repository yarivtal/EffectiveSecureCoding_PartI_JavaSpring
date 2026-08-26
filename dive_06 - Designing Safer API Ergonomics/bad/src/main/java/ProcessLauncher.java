import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ProcessLauncher {
    public Process start(
            String executable,
            List<String> arguments
    ) throws IOException {
        List<String> commandLine = new ArrayList<>();
        commandLine.add(executable);
        commandLine.addAll(arguments);

        return new ProcessBuilder(commandLine).inheritIO().start();
    }
}
