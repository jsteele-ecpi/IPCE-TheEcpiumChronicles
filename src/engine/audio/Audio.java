package engine.audio;

import java.io.IOException;
import java.nio.file.Path;
import javax.sound.sampled.*;

public final class Audio implements AutoCloseable {

    private Clip clip;

    @Override
    public void close() { stop(); }
    public boolean isPlaying() { return clip != null && clip.isRunning(); }
    public void stop() {if (clip != null) {clip.stop(); clip.close(); clip = null;}}


    public void play(Path path, boolean loop) throws IOException,
        UnsupportedAudioFileException, LineUnavailableException {

        stop();

        try (AudioInputStream stream =
            AudioSystem.getAudioInputStream(path.toFile())) {

            clip = AudioSystem.getClip();
            clip.open(stream);
            clip.setFramePosition(0);

            if (loop) { clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else { clip.start(); }
        }
    }

    public void volume(double level) {
        if (!Double.isFinite(level) || level < 0.0 || level > 1.0) {
            throw new IllegalArgumentException(
                "Volume must be between 0.0 and 1.0"
            );
        }

        if (clip == null) { throw new IllegalStateException("No audio loaded"); }

        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            throw new UnsupportedOperationException(
                "Audio mixer does not support volume control"
            );
        }

        FloatControl gain = (FloatControl)
            clip.getControl(FloatControl.Type.MASTER_GAIN);

        float decibels = level <= 0.0001
            ? gain.getMinimum() : (float) (20.0 * Math.log10(level));

        gain.setValue(Math.clamp(
            decibels, gain.getMinimum(), gain.getMaximum()
        ));
    }


}

