
package engine.launch;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TermLaunch extends Launch {

    public enum Mode {
        WINDOW,
        TAB
    }

    private final Mode mode;
    private String title;
    private Path directory;
    private List<String> command = List.of();
    private boolean keepOpen;
    private int cols = 80;
    private int rows = 25;

    public TermLaunch(Mode mode) {
        this.mode = java.util.Objects.requireNonNull(mode);
    }

    public TermLaunch title(String title) {
        checkConfigurable();
        this.title = title;
        return this;
    }

    public TermLaunch directory(Path directory) {
        checkConfigurable();
        this.directory = directory;
        return this;
    }

    public TermLaunch command(String... command) {
        checkConfigurable();

        if (command == null || command.length == 0) {
            throw new IllegalArgumentException(
                "A command must be provided."
            );
        }

        this.command = List.copyOf(Arrays.asList(command));
        return this;
    }

    public TermLaunch keepOpen(boolean keepOpen) {
        checkConfigurable();
        this.keepOpen = keepOpen;
        return this;
    }

    @Override
    protected Process createProcess() throws IOException {
        if (!System.getProperty("os.name")
                .toLowerCase(java.util.Locale.ROOT)
                .contains("win")) {
            throw new UnsupportedOperationException(
                "Windows Terminal is required."
            );
        }

        List<String> args = new ArrayList<>();

        args.add("wt.exe");
        if (mode == Mode.WINDOW) {
            args.add("-w");
            args.add("new");
            args.add("--size");
            args.add(cols + "," + rows);
            args.add("new-tab");
        } else {
            args.add("new-tab");
        }

        if (title != null && !title.isBlank()) {
            args.add("--title");
            args.add(title);
        }

        if (directory != null) {
            args.add("--startingDirectory");
            args.add(directory.toAbsolutePath().toString());
        }

        if (keepOpen) {
            args.add("cmd.exe");
            args.add("/k");
            args.addAll(command.isEmpty()
                ? List.of("echo Terminal ready")
                : command);
        } else if (!command.isEmpty()) {
            args.addAll(command);
        }

        return new ProcessBuilder(args).start();
    }

    private void checkConfigurable() {
        if (wasAttempted()) {
            throw new IllegalStateException(
                "Cannot configure a launcher after launch."
            );
        }
    }
}
