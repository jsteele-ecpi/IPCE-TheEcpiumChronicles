package engine.launch;

import java.io.IOException;
import java.util.OptionalInt;

public abstract class Launch {

    private Process process;
    private boolean attempted;

    public final Process launch() throws IOException {
        if (attempted) {
            throw new IllegalStateException(
                "This launcher has already been used."
            );
        }

        attempted = true;
        process = createProcess();

        return process;
    }

    protected abstract Process createProcess()
            throws IOException;

    public final boolean isRunning() {
        return process != null && process.isAlive();
    }

    public final OptionalInt exitCode() {
        if (process == null || process.isAlive()) {
            return OptionalInt.empty();
        }

        return OptionalInt.of(process.exitValue());
    }

    public final boolean wasAttempted() {
        return attempted;
    }

    protected final Process process() {
        return process;
    }
}
