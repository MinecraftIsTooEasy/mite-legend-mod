package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import net.minecraft.EntityLiving;
import net.minecraft.EntityLivingBase;

import java.util.ArrayList;
import java.util.List;

public final class LegendLivingData {
    private LegendLivingData() {
    }

    public static List<Integer> tiers(EntityLivingBase entity) {
        if (entity instanceof ILegendPlayer) return ((ILegendPlayer) entity).getLegendSoulRingTiers();
        if (entity instanceof ILegendMob) return ((ILegendMob) entity).getLegendSoulRingTiers();
        return new ArrayList<>();
    }

    public static int[] attributes(EntityLivingBase entity) {
        if (entity instanceof ILegendPlayer) return ((ILegendPlayer) entity).getLegendAttributes();
        if (entity instanceof ILegendMob) return ((ILegendMob) entity).getLegendAttributes();
        return new int[8];
    }

    public static int soulRingYearSum(EntityLivingBase entity) {
        return LegendMobRings.sumYears(tiers(entity));
    }

    public static int getSoulRingRateSum(EntityLivingBase entity) {
        byte grade = 0;
        if (entity instanceof ILegendPlayer) {
            grade = ((ILegendPlayer) entity).getLegendSoulGrade();
        } else if (entity instanceof ILegendMob) {
            grade = ((ILegendMob) entity).getLegendSoulGrade();
        }
        final int g = grade;
        return tiers(entity).stream().filter(r -> r <= g).mapToInt(r -> r + 1).reduce(0, Integer::sum);
    }

    public static void clearTargetOf(EntityLivingBase entity, EntityLivingBase victim) {
        if (victim == null || victim == entity) {
            return;
        }
        if (entity instanceof EntityLiving) {
            EntityLiving living = (EntityLiving) entity;
            if (living.getTarget() == victim) {
                living.setTarget((EntityLivingBase) null);
            }
        }
        if (entity.getLastAttackTarget() == victim) {
            entity.setRevengeTarget((EntityLivingBase) null);
        }
    }

    public static String skillState(EntityLivingBase entity) {
        if (entity instanceof ILegendPlayer) return ((ILegendPlayer) entity).getLegendSkillState();
        if (entity instanceof ILegendMob) return ((ILegendMob) entity).getLegendSkillState();
        return "";
    }

    public static void applySync(EntityLivingBase entity, int[] attributes, List<Integer> tiers, String state, byte stage, byte soulGrade, boolean syncTiers) {
        if (entity instanceof ILegendPlayer) {
            ((ILegendPlayer) entity).applyLegendSync(attributes, syncTiers ? tiers : new ArrayList<>(), state, stage, soulGrade, syncTiers);
        } else if (entity instanceof ILegendMob) {
            ((ILegendMob) entity).applyLegendSync(attributes, tiers, state, stage, soulGrade);
        }
    }
}
