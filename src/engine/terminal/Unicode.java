package engine.terminal;

public final class Unicode {

    private Unicode() {}

    // Blocks
    public static final char FULL = '\u2588';
    public static final char UPPER = '\u2580';
    public static final char LOWER = '\u2584';
    public static final char LEFT = '\u258C';
    public static final char RIGHT = '\u2590';

    // Shades
    public static final char LIGHT = '\u2591';
    public static final char MEDIUM = '\u2592';
    public static final char DARK = '\u2593';

    // Braille
    public static final int BRAILLE_BASE = 0x2800;

    public static char braille(int dots) {
        return (char) (BRAILLE_BASE | (dots & 0xFF));
    }
}
