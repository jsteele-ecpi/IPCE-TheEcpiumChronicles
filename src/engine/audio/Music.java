package engine.audio;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.sound.sampled.*;

public final class Music implements AutoCloseable {

    private static final int UPDATE_MS = 20;
    private static final int DEFAULT_CROSSFADE_MS = 2000;

    private final Clip[] clips = new Clip[2];

    private ScheduledExecutorService scheduler;

    private int active = 0;
    private int crossfadeMs = DEFAULT_CROSSFADE_MS;

    private long trackLengthMs;
    private long trackStartNs;
    private long fadeStartNs;

    private boolean playing;
    private boolean fading;
    private double masterVolume = 1.0;

    
    public Music(Path path)
            throws IOException,
                UnsupportedAudioFileException,
                LineUnavailableException {

        Objects.requireNonNull(path, "Music path cannot be null.");

        try {
            for (int i = 0; i < clips.length; i++) {
                try (AudioInputStream stream =
                        AudioSystem.getAudioInputStream(path.toFile())) {

                    clips[i] = AudioSystem.getClip();
                    clips[i].open(stream);
                }
            }

            trackLengthMs = clips[0].getMicrosecondLength() / 1000;

            if (trackLengthMs <= 0) {
                throw new IllegalArgumentException(
                    "Audio track must have a positive duration."
                );
            }

        } catch (IOException |
                UnsupportedAudioFileException |
                LineUnavailableException |
                RuntimeException e) {

            close();
            throw e;
        }
    }


    public Music crossfade(int milliseconds) {
        if (playing) {
            throw new IllegalStateException(
                "Cannot change crossfade during playback."
            );
        }

        if (milliseconds <= 0 || milliseconds >= trackLengthMs) {
            throw new IllegalArgumentException(
                "Invalid crossfade duration."
            );
        }

        crossfadeMs = milliseconds;
        return this;
    }

    public synchronized Music volume(double level) {
        if (!Double.isFinite(level) || level < 0.0 || level > 1.0) {
            throw new IllegalArgumentException(
                "Volume must be between 0.0 and 1.0."
            );
        }

        masterVolume = level;

        if (playing && !fading) {
            volume(clips[active], masterVolume);
        }

        return this;
    }

    public synchronized void play() {
        if (playing) {
            return;
        }

        for (Clip clip : clips) {
            if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                throw new UnsupportedOperationException(
                    "Audio mixer does not support volume control."
                );
            }
        }

        active = 0;
        fading = false;
        playing = true;

        clips[0].setMicrosecondPosition(0);
        clips[1].setMicrosecondPosition(0);

        volume(clips[0], masterVolume);
        volume(clips[1], 0.0);

        clips[0].start();

        trackStartNs = System.nanoTime();

        scheduler = Executors.newSingleThreadScheduledExecutor(
            task -> {
                Thread thread = new Thread(task, "IPCE-Music");
                thread.setDaemon(true);
                return thread;
            }
        );

        scheduler.scheduleAtFixedRate(
            this::update,
            0,
            UPDATE_MS,
            TimeUnit.MILLISECONDS
        );
    }

    private synchronized void update() {
        if (!playing) {
            return;
        }

        long now = System.nanoTime();

        if (!fading) {
            long elapsedMs =
                (now - trackStartNs) / 1_000_000;

            if (elapsedMs >= trackLengthMs - crossfadeMs) {
                int next = 1 - active;

                clips[next].stop();
                clips[next].setMicrosecondPosition(0);

                volume(clips[next], 0.0);
                clips[next].start();

                fadeStartNs = now;
                fading = true;
            }

            return;
        }

        double progress = Math.min(
            1.0,
            (now - fadeStartNs) /
                (crossfadeMs * 1_000_000.0)
        );

        int next = 1 - active;

        // Equal-power crossfade
        double outgoing =
            Math.cos(progress * Math.PI / 2);

        double incoming =
            Math.sin(progress * Math.PI / 2);

        volume(clips[active], masterVolume * outgoing);
        volume(clips[next], masterVolume * incoming);

        if (progress >= 1.0) {
            clips[active].stop();
            clips[active].setMicrosecondPosition(0);

            active = next;
            trackStartNs = fadeStartNs;
            fading = false;
        }
    }

    private void volume(Clip clip, double level) {
        FloatControl gain = (FloatControl)
            clip.getControl(FloatControl.Type.MASTER_GAIN);

        float decibels = level <= 0.0001
            ? gain.getMinimum()
            : (float) (20.0 * Math.log10(level));

        gain.setValue(Math.max(
            gain.getMinimum(),
            Math.min(gain.getMaximum(), decibels)
        ));
    }

    public synchronized void stop() {
        playing = false;
        fading = false;

        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }

        for (Clip clip : clips) {
            if (clip != null) {
                clip.stop();
                clip.setMicrosecondPosition(0);
            }
        }
    }

    public synchronized boolean isPlaying() {
        return playing;
    }

    @Override
    public synchronized void close() {
        stop();

        for (Clip clip : clips) {
            if (clip != null) {
                clip.close();
            }
        }
    }
}

