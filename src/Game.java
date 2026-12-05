public class Game {

    private final Player player;
    private boolean running;

    public Game() {
        this.player = new Player("IPCE");
        this.player.setGameMode(GameMode.MENU);
    }

    public void start() {
        running = true;

        System.out.println("The Ecpium Chronicles");
        System.out.println("--------------------");
        System.out.println("Initializing " + player.getName() + "...");
        System.out.println("Level: " + player.getLevel());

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
}

