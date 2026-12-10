package cn.wensc.mitemod.legend.potion;

import cn.wensc.mitemod.legend.LegendInit;
import moddedmite.rustedironcore.api.potion.Potions;
import net.minecraft.Potion;
import net.minecraft.ResourceLocation;

/** 在公共初始化中通过 RIC 自动分配 ID 并注册传说药水。 */
public final class LegendPotions {

    /** 注册后的无敌药水实例，注册前为 null。 */
    public static Potion invincible;

    /**
     * 由模组主初始化在两端各调用一次；RIC 完成原生初始化、分配空闲 ID 并注册名称。
     *
     * @throws IllegalArgumentException 如果注册名称已被占用
     * @throws IllegalStateException 如果没有可用的药水 ID
     */
    public static void register() {
        invincible = Potions.register(
                new ResourceLocation(LegendInit.MOD_ID, "invincible"),
                id -> new PotionInvincible(id, false, 0xF82423));
    }
}
