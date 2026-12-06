package cn.wensc.mitemod.legend.sound;

import cn.wensc.mitemod.legend.LegendInit;
import moddedmite.rustedironcore.api.sound.SoundEvent;
import moddedmite.rustedironcore.api.sound.SoundEvents;
import net.minecraft.ResourceLocation;

/**
 * 使用 RIC 的 SoundEvents/SoundEvent 注册与播放声音。
 */
public final class LegendSounds {
    public static final SoundEvent USE_PILL = SoundEvents.register(
            new ResourceLocation(LegendInit.MOD_ID, "use_pill"));
    public static final SoundEvent GEMBOX_OPEN = SoundEvents.register(
            new ResourceLocation(LegendInit.MOD_ID, "gembox_open"));
    public static final SoundEvent PARRY = SoundEvents.register(
            new ResourceLocation(LegendInit.MOD_ID, "damage.parry"));
    public static final SoundEvent DODGE = SoundEvents.register(
            new ResourceLocation(LegendInit.MOD_ID, "damage.dodge"));

    private LegendSounds() {
    }

    public static void register() {
        // 触发静态注册；SoundEvents.register 本身保证重复注册会报错。
    }
}
