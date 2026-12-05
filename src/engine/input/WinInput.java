package engine.input;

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

    public int poll() {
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

                if (count.get(ValueLayout.JAVA_INT, 0) == 0) { return -1; }

                if ((int) READ_EVENT.invokeExact(
                        handle, event, 1, read) == 0) {
                    throw new IllegalStateException(
                        "Unable to read console event."
                    );
                }

                if (read.get(ValueLayout.JAVA_INT, 0) == 0) { return -1; }

                int type = event.get(ValueLayout.JAVA_SHORT, 0) & 0xFFFF;
                if (type != KEY_EVENT) { continue; }

                int keyDown = event.get(ValueLayout.JAVA_INT, 4);
                if (keyDown == 0) { continue; }

                int key = event.get(ValueLayout.JAVA_SHORT, 14) & 0xFFFF;
                if (key != 0) { return key; }

                // Virtual-key code for non-character keys.
                return event.get(ValueLayout.JAVA_SHORT, 10) & 0xFFFF;
            }

        } catch (Throwable e) {
            throw new IllegalStateException(
                "Windows input polling failed.", e
            );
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
