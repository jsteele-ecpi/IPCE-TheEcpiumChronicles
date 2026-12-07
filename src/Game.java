import engine.terminal.Renderer;
import engine.terminal.Screen;
import entity.IPCE;
import entity.Player;
// import engine.terminal.Crawl;
import engine.terminal.Pixel;
import java.util.List;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import engine.markup.Parser;
import java.nio.file.Path;
import java.io.IOException;
import engine.audio.Audio;
import engine.terminal.Animation;
import engine.audio.Music;
import engine.input.Input;
import engine.input.KeyEvent;
import engine.Coordinate.Coord;

public class Game {

    private final Player player;
    private final Screen screen;
    private final Renderer renderer;
    private final Input input;

    private Coord dbgPos = new Coord(40, 12);

    private boolean running;
    private GameMode gameMode;

    public Game() {
        this.player = new Player(new IPCE());
        this.screen = new Screen(80, 25);
        this.renderer = new Renderer();
        this.input = new Input();
        this.gameMode = GameMode.DEBUG;
        // this.gameMode = GameMode.INITIALIZATION;
    }

    public void start() throws IOException, InterruptedException{
        running = true;
        List<String> prologue;
        renderer.begin();
        renderer.color(234, 203, 134);

        //opening boot scene with sfx and animation of the signal logo
        // try (Audio audio = new Audio()) {

        //     Animation boot = new Animation(120)
        //         .addRange(
        //             "assets/img/boot/boot_anim4",
        //             "frame", 1, 24, true, ".txt"
        //         );

        //     Thread.sleep(100); // Simulate a frame delay

        //     //testing if audio will play better after boot sequence
        //     audio.play(
        //         Path.of("assets/audio/sfx/ipce-awaken.wav"),
        //         false
        //     );
            
        //     Thread.sleep(500);
        //     boot.play(screen, renderer);

        // } catch (Exception e) {
        //     e.printStackTrace();
        //     Thread.sleep(10000);
        // }

        // try {
        //     prologue = Parser.read(
        //         Path.of("assets/story/prologue/opening.eml")
        //     );
        // } catch (IOException e) {
        //     throw new IllegalStateException(
        //         "Unable to load opening cinematic.", e
        //     );
        // }

        

        try {
            
        //     screen.clear();
        //     renderer.render(screen);

            
        //     Music music = null;

        //     try {
        //         music = new Music(
        //             Path.of("assets/audio/music/prologue2.wav")
        //         );

        //         music.crossfade(2000);
        //         music.volume(0.25);
        //         // music.play();

        //     } catch (IOException |
        //             UnsupportedAudioFileException |
        //             LineUnavailableException |
        //             UnsupportedOperationException e) {

        //         System.err.println(
        //             "[IPCE] Music unavailable: " + e.getMessage()
        //         );
        //     }

        //     // Crawl crawl = new Crawl(
        //     //     screen,
        //     //     renderer,
        //     //     prologue
        //     //     //180
        //     // );

        //     try {
        //         // crawl.play();
        //         Thread.sleep(100); // Simulate a frame delay
        //     } finally {
        //         if (music != null) {
        //             music.close();
        //         }
        //     }            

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

            try (input) {
                while (running) {
                    update();
                    Thread.sleep(33);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            renderer.end();
        }

        
    } // end start()

    private void update() {

        // Placeholder for game update logic
        // For example, you could check for user input, update game state, etc.
        
        renderer.color(234, 203, 134);
        screen.clear();

        try {
            
            
            // Animation opening = new Animation(140).addRange(
            //     "assets/anims/test/opening80x25/plain",
            //     "frame_", 1, 24, true, ".txt"
            // );
            // opening.play(screen, renderer);

            // screen.clear();
            // screen.write(10, 5, "IPCE: THE ECPIUM CHRONICLES");
            // screen.write( 10, 8, "SYSTEM ONLINE", 0x8BC7D9 );
            // screen.write( 10, 10, "PROJECT TERMINATED", 0xCF7777);
            // // screen.write(10, 12, "THE AGE OF KNOWLEDGE", 0xEACB86);
            
            // renderer.render(screen);
            // Thread.sleep(3000);

            switch (gameMode) {
                case DEBUG -> debug();
                default -> {}
            }

            Thread.sleep(100); // Simulate a frame delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            
            // try {
            //     screen.clear();
            //     screen.write(10, 5, "Thank you for playing IPCE: The Ecpium Chronicles!");
            //     screen.write( 10, 8, "SYSTEM OFFLINE", 0x8BC7D9 );
            //     renderer.render(screen);
            //     Thread.sleep(5000); // Simulate a frame delay

            // }  catch (InterruptedException e) {
            //     Thread.currentThread().interrupt();
            // }
        } 
    } // end update()

    public Player getPlayer() {
        return player;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    private void debug() {

        KeyEvent event = input.poll();

        if (event != null && event.pressed()) {
            
            switch (event.key()) {
                case W, UP -> dbgPos = new Coord(
                    dbgPos.x(), Math.max(0, dbgPos.y() - 1)
                );

                case S, DOWN -> dbgPos = new Coord(
                    dbgPos.x(), Math.min(screen.height() - 1, dbgPos.y() + 1)
                );

                case A, LEFT -> dbgPos = new Coord(
                    Math.max(0, dbgPos.x() - 1), dbgPos.y()
                );

                case D, RIGHT -> dbgPos = new Coord(
                    Math.min(screen.width() - 1, dbgPos.x() + 1), dbgPos.y()
                );

                case ESCAPE -> running = false;
                default -> {}
            }
        }

        screen.clear();
        
        screen.put((int) dbgPos.x(), (int) dbgPos.y(), 
            new Pixel('@', 0xEACB86));

        screen.write(2, 1, "IPCE // MOVEMENT TEST");
        screen.write(2, 23, "WASD / ARROWS: MOVE   ESC: EXIT");

        renderer.render(screen);
    }
}

