package engine.input;

import java.util.Locale;

public final class Input implements AutoCloseable {

    private final WinInput backend;

    public Input() {
        String os = System.getProperty("os.name")
                .toLowerCase(Locale.ROOT);

        if (os.contains("win")) {
            backend = new WinInput();
        } else {
            throw new UnsupportedOperationException(
                "Unsupported operating system: " + os
            );
        }
    }

    public KeyEvent poll() { return backend.poll(); }

    @Override
    public void close() { backend.close(); }

}
