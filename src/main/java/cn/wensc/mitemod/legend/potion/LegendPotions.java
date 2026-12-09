package cn.wensc.mitemod.legend.potion;

import moddedmite.rustedironcore.api.RicRegistry;
import net.minecraft.Potion;
import net.minecraft.ResourceLocation;

/** 照搬 OLD Potion.invincible（id26, beneficial, 0xF82423），按 RIC API 注册。 */
public final class LegendPotions {
    public static final int INVINCIBLE_ID = 26;
    public static Potion invincible;

    private LegendPotions() {
    }

    public static void register() {
        if (Potion.potionTypes[INVINCIBLE_ID] == null) {
            invincible = new PotionInvincible(INVINCIBLE_ID, false, 16262179);
        } else {
            invincible = Potion.potionTypes[INVINCIBLE_ID];
        }
        RicRegistry.getInstance().registerPotion(invincible,
                new ResourceLocation("mite_legend", "invincible"));
    }
}
