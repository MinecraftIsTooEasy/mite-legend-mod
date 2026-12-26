package cn.wensc.mitemod.legend.api;

import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;

import java.util.List;

public interface ILegendMob {
    List<ItemStack> getLegendMobRings();

    void setLegendMobRings(List<ItemStack> rings);

    List<Integer> getLegendSoulRingTiers();

    int getLegendSoulRingYearSum();

    int getLegendSoulRingRateSum();

    int getLegendMaxSoulRing();

    int[] getLegendAttributes();

    void applyLegendSync(int[] attributes, List<Integer> tiers, String skillState, byte stage, byte soulGrade);

    byte getLegendStage();

    void setLegendStage(byte stage);

    byte getLegendSoulGrade();

    void setLegendSoulGrade(byte soulGrade);

    String getLegendSkillState();

    void setLegendSkillState(String state);

    void writeLegendMobRings(NBTTagCompound compound);

    void readLegendMobRings(NBTTagCompound compound);
}
