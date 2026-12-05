package engine.input;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;

public final class WinInput {

    private static final Linker LINKER = Linker.nativeLinker();

    private static final SymbolLookup KERNEL =
        SymbolLookup.libraryLookup(
            "kernel32",
            Arena.global()
        );

    private static final MethodHandle GET_STDIN =
        function(
            "GetStdHandle",
            FunctionDescriptor.of(
                ValueLayout.ADDRESS,
                ValueLayout.JAVA_INT
            )
        );

    private static final MethodHandle GET_MODE =
        function(
            "GetConsoleMode",
            FunctionDescriptor.of(
                ValueLayout.JAVA_INT,
                ValueLayout.ADDRESS,
                ValueLayout.ADDRESS
            )
        );

    private static final MethodHandle SET_MODE =
        function(
            "SetConsoleMode",
            FunctionDescriptor.of(
                ValueLayout.JAVA_INT,
                ValueLayout.ADDRESS,
                ValueLayout.JAVA_INT
            )
        );

    private static MethodHandle function(
            String name,
            FunctionDescriptor descriptor
    ) {
        return LINKER.downcallHandle(
            KERNEL.find(name).orElseThrow(),
            descriptor
        );
    }

    private static final int STD_INPUT_HANDLE = -10;
    private static final int ENABLE_LINE_INPUT = 0x0002;
    private static final int ENABLE_ECHO_INPUT = 0x0004;

    public static void test() throws Throwable {

        try (Arena arena = Arena.ofConfined()) {

            MemorySegment handle =
                (MemorySegment) GET_STDIN.invokeExact(
                    STD_INPUT_HANDLE
                );

            MemorySegment mode =
                arena.allocate(ValueLayout.JAVA_INT);

            int result = (int) GET_MODE.invokeExact(
                handle,
                mode
            );

            if (result == 0) {
                throw new IllegalStateException(
                    "Unable to read console mode."
                );
            }

            int original = mode.get(
                ValueLayout.JAVA_INT, 0
            );

            int raw = original
                & ~ENABLE_LINE_INPUT
                & ~ENABLE_ECHO_INPUT;

            result = (int) SET_MODE.invokeExact(
                handle,
                raw
            );

            if (result == 0) {
                throw new IllegalStateException(
                    "Unable to set console mode."
                );
            }

            try {
                System.out.println(
                    "Press a key (no Enter required)."
                );

                int key = System.in.read();

                System.out.println(
                    "\nKey code: " + key
                );

                Thread.sleep(10000);

            } finally {
                SET_MODE.invokeExact(handle, original);
            }
        }
    }
}

