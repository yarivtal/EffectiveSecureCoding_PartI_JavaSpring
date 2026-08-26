import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ProcessLauncher {
    public Process start(
            ServerTrustedCommand command,
            List<String> arguments
    ) throws IOException {
        List<String> commandLine = new ArrayList<>();
        commandLine.add(command.executable());
        commandLine.addAll(arguments);

        return new ProcessBuilder(commandLine).inheritIO().start();
    }
}
