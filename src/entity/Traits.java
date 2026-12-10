package entity;

import java.util.EnumSet;
import java.util.Set;


public class Traits {
    
    public enum Trait {
        CURIOUS,
        INDEPENDENT,
        ARROGANT,
        PHILOSOPHICAL,
        ADAPTABLE,
        FALLIBLE,
        PERSEVERANT
    }

    private final Set<Trait> traits =
            EnumSet.noneOf(Trait.class);

    public void add(Trait trait) {
        traits.add(trait);
    }

    public void remove(Trait trait) {
        traits.remove(trait);
    }

    public boolean has(Trait trait) {
        return traits.contains(trait);
    }

}
