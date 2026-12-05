public class Player extends Character {

    private GameMode gameMode;

    public Player(String name) {
        super(name);
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }
}

