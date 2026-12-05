package engine.terminal;

public record Pixel(
    char symbol,
    int foreground
) {
    public static final int DEFAULT_COLOR = 0xEACB86;

    public Pixel(char symbol) {
        this(symbol, DEFAULT_COLOR);
    }
}
