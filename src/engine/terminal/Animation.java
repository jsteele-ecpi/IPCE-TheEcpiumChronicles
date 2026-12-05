package engine.terminal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Animation class; displays a sequence of ASCII art frames in the terminal
public final class Animation {

    // List of frames to be iterated through and displayed in the animation
    private final List<Art> frames = new ArrayList<>();
    private final long frameDur;

    public Animation(long frameDur) {
        if (frameDur <= 0) {
            throw new IllegalArgumentException("[ERR] NegativeFrame Duration.");
        }
        this.frameDur = frameDur;
    }

    public Animation add(String filename) throws IOException {
        frames.add(Art.load(filename)); return this;
    }

    public void play(Screen screen, Renderer renderer)
            throws InterruptedException {

        for (Art frame : frames) {
            screen.clear();
            frame.center(screen);
            renderer.render(screen);

            Thread.sleep(frameDur);
        }
    }

    public Animation addRange(
            String directory, String prefix, int from, int to
        ) throws IOException {

        int step = from <= to ? 1 : -1;

        for (int i = from; ; i += step) {
            String filename = String.format(
                "%s/%s%02d.txt", directory, prefix, i
            );

            add(filename);
            if (i == to) { break;}
        }

        return this;
    }
    
    // overloaded addRange method to support reverse playback of the animation
    public Animation addRange(
            String directory,
            String prefix,
            int from,
            int to,
            boolean reverse) throws IOException {

        addRange(directory, prefix, from, to);

        if (reverse && from != to) {
            int step = from < to ? 1 : -1;
            addRange(directory, prefix, to - step, from);
        }

        return this;
    }
}

