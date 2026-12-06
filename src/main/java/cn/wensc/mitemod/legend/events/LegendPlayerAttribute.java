package cn.wensc.mitemod.legend.events;

import cn.wensc.mitemod.legend.soul.LegendLivingData;
import moddedmite.rustedironcore.api.event.listener.IPlayerAttributeListener;
import net.minecraft.EntityPlayer;

public class LegendPlayerAttribute implements IPlayerAttributeListener {
    @Override
    public float onHealthLimitModify(EntityPlayer player, float original) {
        // 照搬 OLD EntityPlayer.getHealthLimit L1572-1575：血量上限只加魂环血量加成，不掺杂八卦/宝石数值
        return original + LegendLivingData.getSoulRingHealthRateSum(player);
    }

    @Override
    public int onLevelLimitModify(int original) {
        return original;
    }

    @Override
    public int onLevelMinLimitModify(int original) {
        return original;
    }

    @Override
    public int onHungerLimitModify(EntityPlayer player, int original) {
        return original;
    }

    @Override
    public int onSaturationLimitModify(EntityPlayer player, int original) {
        return original;
    }

    @Override
    public int onNutritionLimitModify(EntityPlayer player, int original) {
        return original;
    }

    @Override
    public int onInsulinResistanceLimitModify(EntityPlayer player, int original) {
        return original;
    }

    @Override
    public int onNutritionInitModify(EntityPlayer player, int original) {
        return original;
    }
}
