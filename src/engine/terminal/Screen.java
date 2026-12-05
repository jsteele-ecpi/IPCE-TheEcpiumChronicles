package engine.terminal;

import java.util.Arrays;

public final class Screen {

    private final int width;
    private final int height;
    private final Pixel[][] buffer;

    public Screen(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                "Screen dimensions must be positive."
            );
        }

        this.width = width;
        this.height = height;
        this.buffer = new Pixel[height][width];

        clear();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public void clear() {
        fill(new Pixel(' '));
    }

    public void fill(Pixel pixel) {
        for (Pixel[] row : buffer) {
            Arrays.fill(row, pixel);
        }
    }

    // convenient shorthand for filling the screen with a single character
    public void fill(char character) {
        fill(new Pixel(character));
    }

    public void put(int x, int y, Pixel pixel) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        buffer[y][x] = pixel;
    }

    
    public void write(int x, int y, String text) {
        if (text == null) { return; }

        int column = x;

        for (int codePoint : text.codePoints().toArray()) {
            if (Character.isBmpCodePoint(codePoint)) {
                put(column, y, new Pixel((char) codePoint));
            } else {
                put(column, y, new Pixel('?'));
            }

            column++;
        }
    }

    public void write(int x, int y, String text, int color) {
        if (text == null) {
            return;
        }

        for (int i = 0; i < text.length(); i++) {
            put(x + i, y, new Pixel(text.charAt(i), color));
        }
    }


    public void art(int x, int y, String artwork) {
        if (artwork == null || artwork.isEmpty()) {
            return;
        }

        String[] lines = artwork.split("\\R", -1);

        for (int row = 0; row < lines.length; row++) {
            write(x, y + row, lines[row]);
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
            for (int x = 0; x < width; x++) {
                result.append(buffer[y][x].symbol());
            }

            if (y < height - 1) {
                result.append('\n');
            }
        }

        return result.toString();
    }

    public Pixel get(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IndexOutOfBoundsException(
                "Pixel coordinates outside screen."
            );
        }

        return buffer[y][x];
    }
}

