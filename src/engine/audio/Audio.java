package engine.audio;

import java.io.IOException;
import java.nio.file.Path;
import javax.sound.sampled.*;

public final class Audio implements AutoCloseable {

    private Clip clip;

    public void play(Path path, boolean loop)
            throws IOException, UnsupportedAudioFileException,
                   LineUnavailableException {

        stop();

        try (AudioInputStream stream =
                AudioSystem.getAudioInputStream(path.toFile())) {

            clip = AudioSystem.getClip();
            clip.open(stream);
            clip.setFramePosition(0);

            if (loop) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                clip.start();
            }
        }
    }

    public void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }

    public boolean isPlaying() {
        return clip != null && clip.isRunning();
    }

    @Override
    public void close() {
        stop();
    }
}

