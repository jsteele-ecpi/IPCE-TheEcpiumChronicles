package engine.terminal;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;

public final class Crawl {

    private static final int FPS = 120;     // Frames per second
    private static final int RPS = 2; // Rows per second

    private final Screen screen;
    private final Renderer renderer;
    private final List<String> lines;
    //private final long delay;

    public Crawl(
            Screen screen,
            Renderer renderer,
            List<String> lines
            //long delay
    ) {
        // if (delay < 0) {
        //     throw new IllegalArgumentException(
        //         "Scroll delay cannot be negative."
        //     );
        // }

        this.screen = Objects.requireNonNull(screen);
        this.renderer = Objects.requireNonNull(renderer);
        this.lines = List.copyOf(lines);
        // this.delay = delay;
    }

    public void play() throws InterruptedException {

        long frameDuration = 1_000_000_000L / FPS;
        long startTime = System.nanoTime();
        long nextFrame = startTime;

        int height = screen.height();
        int totalRows = height + lines.size();

        int previousOffset = -1;

        while (true) {

            if (Thread.interrupted()) {
                throw new InterruptedException();
            }

            long now = System.nanoTime();
            double elapsedSeconds =
                    (now - startTime) / 1_000_000_000.0;

            double scrollPosition =
                    elapsedSeconds * RPS;

            int offset = (int) scrollPosition;

            if (offset >= totalRows) {
                break;
            }

            if (offset != previousOffset) {

                screen.clear();

                for (int i = 0; i < lines.size(); i++) {
                    int y = height - offset + i;

                    if (y >= 0 && y < height) {
                        screen.center(y, lines.get(i));
                    }
                }

                renderer.render(screen);
                previousOffset = offset;
            }

            nextFrame += frameDuration;

            long remaining = nextFrame - System.nanoTime();

            if (remaining > 0) {
                LockSupport.parkNanos(remaining);
            } else {
                nextFrame = System.nanoTime();
            }
        }

        screen.clear();
        renderer.render(screen);
    }
}
