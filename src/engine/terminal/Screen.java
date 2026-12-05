
package engine.terminal;

import java.util.Arrays;

public final class Screen {

    private final int width;
    private final int height;
    private final char[][] buffer;

    public Screen(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                "Screen dimensions must be positive."
            );
        }

        this.width = width;
        this.height = height;
        this.buffer = new char[height][width];

        clear();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public void clear() {
        fill(' ');
    }

    public void fill(char character) {
        for (char[] row : buffer) {
            Arrays.fill(row, character);
        }
    }

    public void put(int x, int y, char character) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        buffer[y][x] = character;
    }

    public void write(int x, int y, String text) {
        if (text == null) {
            return;
        }

        for (int i = 0; i < text.length(); i++) {
            put(x + i, y, text.charAt(i));
        }
    }

    public void center(int y, String text) {
        if (text == null) {
            return;
        }

        int x = (width - text.length()) / 2;
        write(x, y, text);
    }

    public String frame() {
        StringBuilder result =
            new StringBuilder(height * (width + 1));

        for (int y = 0; y < height; y++) {
            result.append(buffer[y]);

            if (y < height - 1) {
                result.append('\n');
            }
        }

        return result.toString();
    }
}

