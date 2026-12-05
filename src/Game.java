import engine.terminal.Renderer;
import engine.terminal.Screen;
import engine.terminal.Crawl;
import java.util.List;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import engine.markup.Parser;
import java.nio.file.Path;
import java.io.IOException;
import engine.audio.Audio;
import engine.terminal.Art;
import engine.terminal.Animation;
import engine.audio.Music;
import java.nio.file.Path;

public class Game {

    private final Player player;
    private boolean running;
    private GameMode gameMode;
    private int tick;


    public Game() {
        this.player = new Player(new IPCE());
        this.gameMode = GameMode.MENU;
        this.tick = 0;
    }

    public void start() throws IOException, InterruptedException{
        running = true;

        Screen screen = new Screen(80, 25);
        Renderer renderer = new Renderer();
        renderer.begin();
        renderer.color(234, 203, 134);

        //opening boot scene with sfx and animation of the signal logo
        try (Audio audio = new Audio()) {

            // Animation bootfx = new Animation(300)
            //     .add("assets/img/boot/frame01.txt")
            //     .add("assets/img/boot/frame02.txt")
            //     .add("assets/img/boot/frame03.txt")
            //     .add("assets/img/boot/frame04.txt")
            //     .add("assets/img/boot/frame05.txt")
            //     .add("assets/img/boot/frame05.txt")
            //     .add("assets/img/boot/frame04.txt")
            //     .add("assets/img/boot/frame03.txt")
            //     .add("assets/img/boot/frame02.txt")
            //     .add("assets/img/boot/frame01.txt");

            Animation boot = new Animation(140)
                // .addRange("assets/img/boot/boot_anim3", "frame", 1, 12)
                // .addRange("assets/img/boot/boot_anim3", "frame", 12, 1);
                // .addRange("assets/img/boot/boot_anim2", "frame", 1, 24);
                .addRange(
                    "assets/img/boot/boot_anim4",
                     "frame", 1, 12, true
                );


            Thread.sleep(100); // Simulate a frame delay

            
            audio.play(
                Path.of("assets/audio/sfx/ipce-boot.wav"),
                false
            );
            
            // bootfx.play(screen, renderer);
            boot.play(screen, renderer);

            // renderer.render(screen);
            Thread.sleep(1000);

        } catch (Exception e) {
            e.printStackTrace();
            Thread.sleep(10000);
        }


        List<String> prologue;

        try {
            prologue = Parser.read(
                Path.of("assets/story/prologue/opening.eml")
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                "Unable to load opening cinematic.", e
            );
        }

        Crawl crawl = new Crawl(
            screen,
            renderer,
            prologue
            //180
        );

        try {
            
            screen.clear();
            renderer.render(screen);

            
            Music music = null;

            try {
                music = new Music(
                    Path.of("assets/audio/music/prologue2.wav")
                );

                music.crossfade(2000);
                music.volume(0.25);
                // music.play();

            } catch (IOException |
                    UnsupportedAudioFileException |
                    LineUnavailableException |
                    UnsupportedOperationException e) {

                System.err.println(
                    "[IPCE] Music unavailable: " + e.getMessage()
                );
            }

            try {
                // crawl.play();
                Thread.sleep(100); // Simulate a frame delay
            } finally {
                if (music != null) {
                    music.close();
                }
            }            

            // long start = System.nanoTime();
            // crawl.play();
            // long elapsed = System.nanoTime() - start;

            // System.err.printf(
            //     "[IPCE] Crawl duration: %.3f seconds%n",
            //     elapsed / 1_000_000_000.0
            // );

            // String report = String.format(
            //     "Crawl duration: %.3f seconds%n",
            //     elapsed / 1_000_000_000.0
            // );

            // java.nio.file.Files.writeString(
            //     java.nio.file.Path.of("debug/logs/crawl-timing.log"),
            //     report
            // );

            screen.clear();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            renderer.end();
        }

        while (running) {
            update();
        }
    }

    private void update() {
        // Game logic will go here.
        Screen screen = new Screen(80, 25);
        Renderer renderer = new Renderer();
        renderer.begin();
        renderer.color(234, 203, 134);

        try {
            screen.clear();
            renderer.render(screen);

            // Placeholder for game update logic
            // For example, you could check for user input, update game state, etc.
            screen.write(10, 5, "IPCE: THE ECPIUM CHRONICLES");

            screen.write( 10, 8, "SYSTEM ONLINE", 0x8BC7D9 );

            screen.write(
                10, 10,
                "PROJECT TERMINATED",
                0xCF7777
            );

            screen.write(
                10, 12,
                "THE AGE OF KNOWLEDGE",
                0xEACB86
            );

            renderer.render(screen);


            Thread.sleep(100); // Simulate a frame delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running = false;
        } finally {
            // renderer.end();
            tick++;
        }
        
        // Console console = new Console();
        // console.readInput();

        try {
            screen.write(10, 5, "Thank you for playing IPCE: The Ecpium Chronicles!");
            screen.write( 10, 8, "SYSTEM OFFLINE", 0x8BC7D9 );
            Thread.sleep(10000); // Simulate a frame delay
            renderer.end();

        }  catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        running = false;
    }

    public Player getPlayer() {
        return player;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }
}

