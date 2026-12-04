package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;

public final class LegendAttributes {
    public static final String[] PROPERTY_NAMES = {
            "gemDamage", "damagePower", "crit", "critDamage", "parry", "puncher", "dodge", "accuracy"
    };

    private LegendAttributes() {
    }

    public static int[] compute(ILegendPlayer player) {
        int[] values = new int[PROPERTY_NAMES.length];
        for (int slot = 0; slot <= 8; slot++) {
            ItemStack bagua = player.getLegendProperties().getStackInSlot(slot);
            if (bagua == null) continue;
            for (EnumProperties prop : EnumProperties.values()) {
                values[prop.ordinal()] += getPropertyByBagua(bagua, prop);
            }
        }
        values[1] += player.getLegendSoulRingYearSum() / 10000;
        return values;
    }

    public static int getPropertyByBagua(ItemStack itemStack, EnumProperties enumProperties) {
        if(itemStack.stackTagCompound != null) {
            NBTTagCompound nbtTagCompound =itemStack.stackTagCompound.getCompoundTag("properties");
            if(nbtTagCompound != null){
                NBTTagList nbtTagList = nbtTagCompound.getTagList("properties");
                if(nbtTagList != null){
                    for (int i = 0; i < nbtTagList.tagCount(); i++) {
                        NBTTagCompound var4 = (NBTTagCompound)nbtTagList.tagAt(i);
                        if(var4.getString("prop").equals(enumProperties.name())){
                            return var4.getInteger("value");
                        }
                    }
                }
            }
        }
        return 0;
    }

    public static int indexOf(String name) {
        for (int i = 0; i < PROPERTY_NAMES.length; i++) {
            if (PROPERTY_NAMES[i].equals(name)) return i;
        }
        return -1;
    }
}
