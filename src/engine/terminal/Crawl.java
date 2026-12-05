package engine.terminal;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;

public final class Crawl {

    private static final int FPS = 60;     // Frames per second
    private static final int RPS = 1; // Rows per second

    private final Screen screen;
    private final Renderer renderer;
    private final List<String> lines;
    //private final long delay;
    private static final int GOLD = 0xEACB86;
    private static final double MIN_BRIGHTNESS = 0.15;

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

    private int fade(int color, double brightness) {
        brightness = Math.max(0.0, Math.min(1.0, brightness));

        int r = (int) (((color >> 16) & 0xFF) * brightness);
        int g = (int) (((color >> 8) & 0xFF) * brightness);
        int b = (int) ((color & 0xFF) * brightness);

        return (r << 16) | (g << 8) | b;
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
                        // screen.center(y, lines.get(i));
                        double depth = (double) y / (height - 1);

                        double brightness = MIN_BRIGHTNESS
                                + depth * (1.0 - MIN_BRIGHTNESS);

                        int color = fade(GOLD, brightness);

                        String text = lines.get(i);
                        int x = (screen.width() - text.length()) / 2;

                        screen.write(x, y, text, color);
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
