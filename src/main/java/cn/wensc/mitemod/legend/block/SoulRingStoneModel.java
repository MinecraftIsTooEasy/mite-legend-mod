package cn.wensc.mitemod.legend.block;

/** Original Blockbench resources shared by all seven metadata tiers. */
public enum SoulRingStoneModel {
    BASE("level_soulring_base", false),
    FRAME("level_soulring_frame", false),
    CORE("level_soulring_stone_core", true),
    GRADE_CORE("level_soulring_grade_core", true);

    private final String fileName;
    private final boolean animated;

    SoulRingStoneModel(String fileName, boolean animated) {
        this.fileName = fileName;
        this.animated = animated;
    }

    public String resourcePath() {
        return "models/animatemodel/" + this.fileName + ".bbmodel";
    }

    public boolean isAnimated() {
        return this.animated;
    }
}
