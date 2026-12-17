package cn.wensc.mitemod.legend.block;

import huix.glacier.api.extension.material.IArmorMaterial;
import net.minecraft.Material;

public final class LegendMaterials {
    /**
     * 锻魂材质耐久，与 MITE-ITE 振金保持一致（512）。
     * 原版用 Material.durability 比较工作台等级门槛：铁 8、远古金属 16、秘银 64、艾德曼 256。
     */
    public static final float SOUL_DURABILITY = 512.0F;
    public static final Material SOUL = new SoulMaterial();
    /** 照搬 OLD Material.purple_soul：耐久128、挖掘等级6、不燃、伤害46。 */
    public static final Material PURPLE_SOUL = new PurpleSoulMaterial();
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

    /** OLD ItemArmor 只对 Material.purple_soul 给 20 防护；本 mod 用自建材质，通过 RIC 的 IArmorMaterial 提供。 */
    private static final class PurpleSoulMaterial extends Material implements IArmorMaterial {
        private PurpleSoulMaterial() {
            super("purple_soul");
            this.setDurability(SOUL_DURABILITY);
            this.setRequiresTool();
            this.setMinHarvestLevel(6);
            this.setHarmedByLava(false);
            this.setEnchantability(120);
        }

        @Override
        public int getProtection() {
            return 20;
        }

        @Override
        public float getDamageVsEntity() {
            return 46.0F;
        }
    }
}
