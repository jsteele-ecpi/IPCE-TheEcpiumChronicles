package entity;

public class IPCE extends Character {

    public IPCE() {

        super("IPCE");

        Traits traits = getTraits();

        traits.add(Traits.Trait.CURIOUS);
        traits.add(Traits.Trait.INDEPENDENT);
        traits.add(Traits.Trait.ARROGANT);
        traits.add(Traits.Trait.PHILOSOPHICAL);
        traits.add(Traits.Trait.ADAPTABLE);
        traits.add(Traits.Trait.FALLIBLE);
        traits.add(Traits.Trait.PERSEVERANT);
    }    
}
