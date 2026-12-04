package cn.wensc.mitemod.legend.events;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import moddedmite.rustedironcore.api.event.listener.IPlayerAttributeListener;
import net.minecraft.EntityPlayer;

public class LegendPlayerAttribute implements IPlayerAttributeListener {
    @Override
    public float onHealthLimitModify(EntityPlayer player, float original) {
        int[] attributes = ((ILegendPlayer) player).getLegendAttributes();
        return original + attributes[0] / 20.0F + attributes[1] / 50.0F;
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
