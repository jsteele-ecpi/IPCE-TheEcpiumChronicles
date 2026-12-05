import engine.terminal.Screen;
import engine.terminal.Renderer;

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

        try {
            renderer.begin();
            renderer.color(234, 203, 134);

            screen.center(8, "IPCE: THE ECPIUM CHRONICLES");
            screen.center(12, "THE AGE OF KNOWLEDGE");
            screen.write(2, 23, "PROLOGUE / 01");

            renderer.render(screen);

        } finally {
            renderer.end();
        }

        // System.out.println("The Ecpium Chronicles");
        // System.out.println("--------------------");

        // Character character = player.getCharacter();
        // System.out.println("Initializing " + character.getName() + "...");
        // System.out.println("Level: " + character.getLevel());
        // System.out.println("HP: " + character.getStats().getHp());
        // System.out.println("MP: " + character.getStats().getMp());
        // System.out.println("EP: " + character.getStats().getEp());
        // System.out.println("TEMP: " + character.getStats().getTemp());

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

