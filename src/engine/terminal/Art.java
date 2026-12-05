package engine.terminal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Art {

    private final List<String> lines;
    private final int width;
    private final int height;

    private Art(List<String> lines) {
        this.lines = List.copyOf(lines);
        this.height = lines.size();
        this.width = lines.stream()
            .mapToInt(String::length)
            .max().orElse(0);
    }

    // Load ASCII art from a text file and create an Art object.
    public static Art load(String filename) throws IOException {
        return new Art(Files.readAllLines(
            Path.of(filename), StandardCharsets.UTF_8
        ));
    }

    public int width() { return width;}
    public int height() { return height; }

    public void draw(Screen screen, int x, int y) {
        for (int row = 0; row < height; row++) {
            screen.write(x, y + row, lines.get(row));
        }
    }

    public void center(Screen screen) {
        int x = (screen.width() - width) / 2;
        int y = (screen.height() - height) / 2;

        draw(screen, x, y);
    }

    public void center(Screen screen, int y) {
        int x = (screen.width() - width) / 2;
        draw(screen, x, y);
    }
}
