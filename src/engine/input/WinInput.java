package engine.input;

import java.util.Map;
import engine.input.KeyEvent.Key;
import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;

public final class WinInput implements AutoCloseable {

    private static final Linker LINKER = Linker.nativeLinker();
    private static final SymbolLookup KERNEL =
        SymbolLookup.libraryLookup( "kernel32", Arena.global());

    private static final int KEY_EVENT = 0x0001;
    private static final int STD_INPUT_HANDLE = -10;
    private static final int ENABLE_LINE_INPUT = 0x0002;
    private static final int ENABLE_ECHO_INPUT = 0x0004;
    private static final int ENABLE_MOUSE_INPUT = 0x0010;
    private static final int ENABLE_WINDOW_INPUT = 0x0008;

    private static final Map<Integer, Key> KEYS = Map.ofEntries(
       
        // Windows Virtual-Key Codes:
        // https://learn.microsoft.com/en-us/windows/win32/inputdev/virtual-key-codes
        
        Map.entry(0x08, Key.BACKSPACE), Map.entry(0x09, Key.TAB),
        Map.entry(0x0D, Key.ENTER), Map.entry(0x1B, Key.ESCAPE),
        Map.entry(0x20, Key.SPACE), Map.entry(0x5D, Key.CONTEXT_MENU),

        Map.entry(0x21, Key.PAGE_UP), Map.entry(0x22, Key.PAGE_DOWN),
        Map.entry(0x23, Key.END), Map.entry(0x24, Key.HOME),
        Map.entry(0x25, Key.LEFT), Map.entry(0x26, Key.UP),
        Map.entry(0x27, Key.RIGHT), Map.entry(0x28, Key.DOWN),
        Map.entry(0x2C, Key.PRINT_SCREEN), Map.entry(0x2D, Key.INSERT),
        Map.entry(0x2E, Key.DELETE),

        Map.entry(0x30, Key.NUM_0), Map.entry(0x31, Key.NUM_1),
        Map.entry(0x32, Key.NUM_2), Map.entry(0x33, Key.NUM_3),
        Map.entry(0x34, Key.NUM_4), Map.entry(0x35, Key.NUM_5),
        Map.entry(0x36, Key.NUM_6), Map.entry(0x37, Key.NUM_7),
        Map.entry(0x38, Key.NUM_8), Map.entry(0x39, Key.NUM_9),

        Map.entry(0x41, Key.A), Map.entry(0x42, Key.B), Map.entry(0x43, Key.C),
        Map.entry(0x44, Key.D), Map.entry(0x45, Key.E), Map.entry(0x46, Key.F),
        Map.entry(0x47, Key.G), Map.entry(0x48, Key.H), Map.entry(0x49, Key.I),
        Map.entry(0x4A, Key.J), Map.entry(0x4B, Key.K), Map.entry(0x4C, Key.L),
        Map.entry(0x4D, Key.M), Map.entry(0x4E, Key.N), Map.entry(0x4F, Key.O),
        Map.entry(0x50, Key.P), Map.entry(0x51, Key.Q), Map.entry(0x52, Key.R),
        Map.entry(0x53, Key.S), Map.entry(0x54, Key.T), Map.entry(0x55, Key.U),
        Map.entry(0x56, Key.V), Map.entry(0x57, Key.W), Map.entry(0x58, Key.X),
        Map.entry(0x59, Key.Y), Map.entry(0x5A, Key.Z),

        Map.entry(0x70, Key.F1), Map.entry(0x71, Key.F2),
        Map.entry(0x72, Key.F3), Map.entry(0x73, Key.F4),
        Map.entry(0x74, Key.F5), Map.entry(0x75, Key.F6),
        Map.entry(0x76, Key.F7), Map.entry(0x77, Key.F8),
        Map.entry(0x78, Key.F9), Map.entry(0x79, Key.F10),
        Map.entry(0x7A, Key.F11), Map.entry(0x7B, Key.F12),

        Map.entry(0x90, Key.NUM_LOCK), Map.entry(0x91, Key.SCROLL_LOCK),
        Map.entry(0x14, Key.CAPS_LOCK), Map.entry(0x13, Key.PAUSE),

        Map.entry(0xA0, Key.LEFT_SHIFT), Map.entry(0xA1, Key.RIGHT_SHIFT),
        Map.entry(0xA2, Key.LEFT_CTRL), Map.entry(0xA3, Key.RIGHT_CTRL),
        Map.entry(0xA4, Key.LEFT_ALT), Map.entry(0xA5, Key.RIGHT_ALT)

    );

    private Key translate(int virtualKey) {
        return KEYS.getOrDefault(virtualKey, Key.UNKNOWN);
    }

    // MethodHandles's for Windows API functions
    private static final MethodHandle GET_STDIN = function(
        "GetStdHandle",
        FunctionDescriptor.of(
            ValueLayout.ADDRESS, ValueLayout.JAVA_INT
        )
    );

    private static final MethodHandle GET_MODE = function(
        "GetConsoleMode",
        FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.ADDRESS
        )
    );

    private static final MethodHandle SET_MODE = function(
        "SetConsoleMode",
        FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT
        )
    );

    private static final MethodHandle EVENT_COUNT = function(
        "GetNumberOfConsoleInputEvents",
        FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.ADDRESS
        )
    );

    private static final MethodHandle READ_EVENT = function(
        "ReadConsoleInputW",
        FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS
        )
    );

    private final Arena arena = Arena.ofConfined();
    private final MemorySegment handle;
    private final int originalMode;
    private final MemorySegment count;
    private final MemorySegment read;
    private final MemorySegment event;
    private boolean closed;

    public WinInput() {
        try {
            handle = (MemorySegment) GET_STDIN.invokeExact(
                STD_INPUT_HANDLE
            );

            MemorySegment mode = arena.allocate(ValueLayout.JAVA_INT);

            if ((int) GET_MODE.invokeExact(handle, mode) == 0) {
                throw new IllegalStateException("Unable to read console mode.");
            }

            // save the original mode so we can restore it later
            originalMode = mode.get(ValueLayout.JAVA_INT, 0);

            // allocate {REUSABLE} memory for count, read, and event segments
            // count and read are single integers, event is a struct of 20 bytes
            count = arena.allocate(ValueLayout.JAVA_INT);
            read = arena.allocate(ValueLayout.JAVA_INT);
            event = arena.allocate(20, 4);

            int raw = originalMode
                // disable line, echo, mouse, and window input
                & ~ENABLE_LINE_INPUT & ~ENABLE_ECHO_INPUT
                & ~ENABLE_MOUSE_INPUT & ~ENABLE_WINDOW_INPUT;

            // set the console mode to raw input
            if ((int) SET_MODE.invokeExact(handle, raw) == 0) {
                throw new IllegalStateException("Unable to configure console input.");
            }

        } catch (Throwable e) {
            arena.close();
            throw new IllegalStateException(
                "[ERR]Unable to initialize Windows input.", e
            );
        }
    }

    public KeyEvent poll() {
        if (closed) {
            throw new IllegalStateException("Input has already been closed.");
        }

        try {

            while (true) {
                if ((int) EVENT_COUNT.invokeExact(handle, count) == 0) {
                    throw new IllegalStateException(
                        "Unable to check console events."
                    );
                }

                if (count.get(ValueLayout.JAVA_INT, 0) == 0) { return null; }

                if ((int) READ_EVENT.invokeExact(
                        handle, event, 1, read) == 0) {
                    throw new IllegalStateException(
                        "Unable to read console event."
                    );
                }

                if (read.get(ValueLayout.JAVA_INT, 0) == 0) { return null; }

                int type = event.get(ValueLayout.JAVA_SHORT, 0) & 0xFFFF;
                if (type != KEY_EVENT) { continue; }

                int keyDown = event.get(ValueLayout.JAVA_INT, 4);
                if (keyDown == 0) { continue; }

                int virtualKey = event.get(ValueLayout.JAVA_SHORT, 10) & 0xFFFF;
                char character = event.get(ValueLayout.JAVA_CHAR, 14);
                int state = event.get(ValueLayout.JAVA_INT, 16);

                Key key = translate(virtualKey);

                // masks for shift, ctrl, and alt states
                boolean shift = (state & 0x10) != 0;
                boolean ctrl = (state & 0x0C) != 0;
                boolean alt = (state & 0x03) != 0;

                return new KeyEvent(key, character, true, shift, ctrl, alt);
            }

        } catch (Throwable e) {
            throw new IllegalStateException("Windows input polling failed.", e);
        }
    }

    @Override
    public void close() {
        if (closed) { return; }
        closed = true;

        try {
            int result = (int) SET_MODE.invokeExact(handle, originalMode);

            if (result == 0) { throw new IllegalStateException(
                    "Unable to restore console mode."
                );
            }

        } catch (Throwable e) {
            throw new IllegalStateException(
                "Windows input cleanup failed.", e
            );
        } finally { arena.close(); }
    }

    private static MethodHandle function(
            String name,
            FunctionDescriptor descriptor
    ) {
        return LINKER.downcallHandle(
            KERNEL.find(name).orElseThrow(), descriptor
        );
    }
}
