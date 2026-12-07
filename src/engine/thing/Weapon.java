package engine.thing;
// import entity.Character;
// import java.util.ArrayList;

public class Weapon extends Thing {

    public record Combat(
        double damage, double range, double accuracy, double speed,
        double critChance, double critDamage
    ){
        public double attack() {
            return (critChance * accuracy) / (damage / range + (speed*speed) * critDamage);
        }
    }

    public enum WeaponType {
        SWORD, AXE, SPEAR, BOW, CROSSBOW, DAGGER, MACE,
        STAFF, WAND, HAMMER, FLAIL, PISTOL, RIFLE
    };

    // private final WeaponType type;
    // private Dimensions dimensions;

    // private float weight;

    // private float kerf;
    // private float knockback;
    // private float recoil;

    // private boolean isTwoHanded;
    // private boolean isRanged;
    // private boolean isMagic;
    // private boolean isBroken;


    // private static final ArrayList<Weapon> weapons = new ArrayList<>();

    

    public Weapon(long id, String name, String desc, float mass,
        Dimensions dimensions, MaterialType material, Condition condition) {
        super(id, name, desc, mass, dimensions, material, condition);



    }

    // public double getDamage() {
    //     return damage;
    // }

    // public double getRange() {
    //     // capture dimensions of weapon and other factors to calculate range
    //     range = (this.length * this.width * this.weight) - 
    //     return range;
    // }

    
}
