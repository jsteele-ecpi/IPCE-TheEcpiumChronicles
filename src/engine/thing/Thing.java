package engine.thing;

// import engine.world.Weather;

public abstract class Thing {

    private long id;
    private String name;
    private String desc;

    private float mass;
    private float density;

    public record Dimensions(
        float length, float width, float height
    ) {
        public double volume() {
            return length * width * height;
        }
    }
    private Dimensions dimensions;

    public record Condition(
        float quality, float wear, float temp, float corrosion, float edge,
        float sheen, float resistance, float erosion
    ) {

        public double corrosiveness() {
            return corrosion + erosion;// Weather.getMoisture();
        }

        public double effectiveWear() {
            return wear * (1 - (resistance/100f));
        }

        public double effectiveQuality() {
            return Math.max(0, quality - effectiveWear());
        }

        public double deterioration() {
            return quality - (wear / resistance) + (1 - erosion) % sheen * corrosiveness();
        }

    }
    private Condition condition;
    
    public static enum MaterialType {
        CONDUCTORS, IRON, STEEL, BRONZE, SILVER, GOLD, MITHRIL, ADAMANTIUM,
        INSULATORS,
        OBSIDIAN, WOOD, BONE,LEATHER,CLOTH, GLASS, CRYSTAL,
        STONE, PLASTIC, RUBBER, PAPER, FABRIC, ORGANIC;

        public boolean isConductive(){
            return ordinal() > CONDUCTORS.ordinal()
                && ordinal() < INSULATORS.ordinal();
        }
    };
    private final MaterialType material;


    protected Thing(long id, String name, String desc, float mass,
        Dimensions dimensions, MaterialType material, Condition condition) {

        this.id = id;
        this.name = name;
        this.desc = desc;
        this.dimensions = dimensions;
        this.material = material;
        this.condition = condition;
        this.mass = mass;
    }

    public double volume() {
        return dimensions.volume();
    }

    public double density() {
        return mass / volume();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Dimensions getDimensions() {
        return dimensions;
    }

    public MaterialType getMaterial() {
        return material;
    }

    public Condition getCondition() {
        return condition;
    }

    public float getmass() {
        return mass;
    }

    public float getDensity() {
        return density;
    }

    public boolean isConductive() {
        return material.isConductive();
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    
}
