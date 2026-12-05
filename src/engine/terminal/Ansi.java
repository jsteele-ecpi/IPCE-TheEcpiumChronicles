package engine.terminal;

public final class Ansi {

    private static final String ESC = "\u001B[";

    // Screen control
    public static final String CLEAR = ESC + "2J";
    public static final String HOME = ESC + "H";

    // Cursor control
    public static final String HIDE_CURSOR = ESC + "?25l";
    public static final String SHOW_CURSOR = ESC + "?25h";

    // Text formatting
    public static final String RESET = ESC + "0m";
    public static final String BOLD = ESC + "1m";
    public static final String DIM = ESC + "2m";

    // Standard colors
    public static final String BLACK = ESC + "30m";
    public static final String RED = ESC + "31m";
    public static final String GREEN = ESC + "32m";
    public static final String YELLOW = ESC + "33m";
    public static final String BLUE = ESC + "34m";
    public static final String MAGENTA = ESC + "35m";
    public static final String CYAN = ESC + "36m";
    public static final String WHITE = ESC + "37m";

    private Ansi() {
    }

    public static String move(int x, int y) {
        return ESC + (y + 1) + ";" + (x + 1) + "H";
    }

    public static String foreground(int r, int g, int b) {
        return ESC + "38;2;" + rgb(r, g, b) + "m";
    }

    public static String background(int r, int g, int b) {
        return ESC + "48;2;" + rgb(r, g, b) + "m";
    }

    private static String rgb(int r, int g, int b) {
        return channel(r) + ";" + channel(g) + ";" + channel(b);
    }

    private static int channel(int value) {
        return Math.max(0, Math.min(255, value));
    }
}

