package cn.wensc.mitemod.legend.block;

import net.minecraft.Material;

public final class LegendMaterials {
    public static final float SOUL_DURABILITY = 128.0F;
    public static final Material SOUL = new SoulMaterial();
    public static final Material CHALCEDONY = new Material("chalcedony");
    public static final Material ALCHEMY = new Material("alchemy");

    private LegendMaterials() {
    }

    private static final class SoulMaterial extends Material {
        private SoulMaterial() {
            super("soul");
            this.setDurability(SOUL_DURABILITY);
            this.setRequiresTool();
            this.setMinHarvestLevel(6);
            this.setHarmedByLava(false);
        }
    }
}
