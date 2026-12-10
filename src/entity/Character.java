package entity;

// import entity.Attributes;
// import entity.Stats;
// import entity.Traits;
// import entity.Traits;

public abstract class Character extends Entity {

    private int level;
    private final Stats stats;
    private final Attributes attrs;
    private final Traits traits;

    protected Character(String name) {
        super(name);
        this.level = 1;
        this.stats = new Stats();
        this.attrs = new Attributes();
        this.traits = new Traits();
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

    public Attributes getAttrs() {
        return attrs;
    }

    public Traits getTraits() {
        return traits;
    }
}
