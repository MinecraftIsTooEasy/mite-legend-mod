package cn.wensc.mitemod.legend.entity;

import java.util.Locale;

/** Model identities; combat is explicitly the native MITE skeleton test host. */
public enum LegendSkeletonType {
    ARCHER("Archer", true, "attack"),
    GIANT("Giant", false, "attack1", "attack2", "attack_spin"),
    LEADER("Leader", false, "attack1", "attack2", "raise"),
    MAGE("Mage", true, "attack"),
    WARRIOR("Warrior", false, "attack");

    private final String name;
    private final boolean ranged;
    private final String[] attacks;

    LegendSkeletonType(String name, boolean ranged, String... attacks) {
        this.name = name;
        this.ranged = ranged;
        this.attacks = attacks;
    }

    public String entityName() {
        return "LegendSkeleton" + this.name;
    }

    public String resourcePath() {
        return "models/entity/skeleton_" + this.name.toLowerCase(Locale.ROOT) + ".bbmodel";
    }

    public boolean isRanged() {
        return this.ranged;
    }

    public String attackAnimation(int sequence) {
        return this.attacks[Math.floorMod(sequence, this.attacks.length)];
    }

    public int attackAnimationCount() {
        return this.attacks.length;
    }

    public double attackAnimationLength(int sequence) {
        return switch (attackAnimation(sequence)) {
            case "attack_spin" -> 3;
            case "raise" -> 3.70833;
            case "attack1", "attack2" -> this == GIANT ? 1.75 : 1.3;
            default -> this == WARRIOR ? 1.25 : 2.5;
        };
    }
}
