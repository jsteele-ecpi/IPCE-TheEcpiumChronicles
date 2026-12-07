package entity;

public abstract class Character extends Entity {

    private int level;
    private final Stats stats;

    protected Character(String name) {
        super(name);
        this.level = 1;
        this.stats = new Stats();
    }

    public int getLevel() {
        return level;
    }

    public void levelUp() {
        level++;
    }
    
    public Stats getStats() {
        return stats;
    }
}
