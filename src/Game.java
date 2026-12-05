import engine.dialogue.DialogueBox;
import engine.terminal.Renderer;
import engine.dialogue.Portrait;
import engine.terminal.Screen;
import engine.terminal.Crawl;
import java.util.List;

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

        List<String> prologue = List.of(
            "THE AGE OF KNOWLEDGE",
            "",
            "There was an age when mankind",
            "built wonders beyond the reach",
            "of kings.",
            "",
            "Cities rose above the clouds.",
            "",
            "Yet something was lost."
        );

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

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            renderer.end();
        }

        Portrait ipce = new Portrait(
            "      ______",
            "     /      \\",
            "    |  o     |",
            "    |     __/",
            "     \\______/"
        );

        try {
            renderer.begin();
            renderer.color(234, 203, 134);

            ipce.draw(screen, 8, 5);

            screen.write(30, 7, "IPCE");
            screen.write(30, 9, "Where is everyone?");

            renderer.render(screen);

            Thread.sleep(3000);

            screen.clear();

            DialogueBox dialogue = new DialogueBox(
                4, 15, 72, 8
            );

            ipce.draw(screen, 8, 5);

            dialogue.draw(
                screen,
                "IPCE",
                "Where is everyone? I am still functional."
            );

            renderer.render(screen);
            Thread.sleep(3000);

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

