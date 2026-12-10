package engine.input;

public record KeyEvent(
    Key key, char character, boolean pressed,
    boolean shift, boolean ctrl, boolean alt
) {
    public enum Key {
        NONE, UNKNOWN, ESCAPE, ENTER, BACKSPACE, TAB, SPACE, UP, DOWN, LEFT, RIGHT,
        A, B, C, D, E, F, G, H, I, J, K, L, M, N, O, P, Q, R, S, T, U, V, W, X, Y, Z,
        NUM_0, NUM_1, NUM_2, NUM_3, NUM_4, NUM_5, NUM_6, NUM_7, NUM_8, NUM_9,
        F1, F2, F3, F4, F5, F6, F7, F8, F9, F10, F11, F12, SCROLL_LOCK, PAUSE,
        INSERT, DELETE, HOME, END, PAGE_UP, PAGE_DOWN, CAPS_LOCK, NUM_LOCK, PRINT_SCREEN,
        CONTEXT_MENU, LEFT_SHIFT, RIGHT_SHIFT, LEFT_CTRL, RIGHT_CTRL, LEFT_ALT, RIGHT_ALT,
    }


    public interface Event {
    
        
    }

}