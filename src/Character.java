public abstract class Character extends Entity {

    private int level;

    protected Character(String name) {
        super(name);
        this.level = 1;
    }

    public int getLevel() {
        return level;
    }

    public void levelUp() {
        level++;
    }
}
