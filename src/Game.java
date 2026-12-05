import engine.dialogue.DialogueBox;
import engine.terminal.Renderer;
import engine.dialogue.Portrait;
import engine.terminal.Screen;
import engine.terminal.Crawl;
import java.util.List;
import engine.markup.Parser;
import java.nio.file.Path;
import java.io.IOException;

public class Game {

    private final Player player;
    private boolean running;
    private GameMode gameMode;


    public Game() {
        this.player = new Player(new IPCE());
        this.gameMode = GameMode.MENU;
    }

    public void start() {
        running = true;

        Screen screen = new Screen(80, 25);
        Renderer renderer = new Renderer();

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
            renderer.begin();
            renderer.color(234, 203, 134);

            crawl.play();

            screen.clear();

            screen.write(10, 5, "IPCE: THE ECPIUM CHRONICLES");

            screen.write(
                10, 8,
                "SYSTEM ONLINE",
                0x8BC7D9
            );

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

            Thread.sleep(10000);

            screen.clear();

            // Portrait ipce = new Portrait(
            //     "      ______",
            //     "     /      \\",
            //     "    |  o     |",
            //     "    |     __/",
            //     "     \\______/"
            // );

            // DialogueBox dialogue = new DialogueBox(
            //     4, 15, 72, 8
            // );

            // ipce.draw(screen, 8, 5);

            // dialogue.draw(
            //     screen,
            //     "IPCE",
            //     "Where is everyone? I am still functional."
            // );

            // renderer.render(screen);

            // Thread.sleep(3000);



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

