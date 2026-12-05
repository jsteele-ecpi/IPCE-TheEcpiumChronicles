package engine.dialogue;

import engine.terminal.Screen;

import java.util.Arrays;
import java.util.Objects;

public final class Portrait {

    private final String[] lines;
    private final int width;
    private final int height;

    public Portrait(String... lines) {
        Objects.requireNonNull(lines, "Portrait lines cannot be null.");

        this.lines = Arrays.copyOf(lines, lines.length);

        for (String line : this.lines) {
            Objects.requireNonNull(line, "Portrait line cannot be null.");
        }

        this.height = lines.length;
        this.width = Arrays.stream(lines)
                .mapToInt(String::length)
                .max()
                .orElse(0);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public void draw(Screen screen, int x, int y) {
        Objects.requireNonNull(screen);

        for (int row = 0; row < height; row++) {
            screen.write(x, y + row, lines[row]);
        }
    }
}
