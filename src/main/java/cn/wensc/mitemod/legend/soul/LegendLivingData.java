package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import net.minecraft.EntityLiving;
import net.minecraft.EntityLivingBase;

import java.util.List;

public final class LegendLivingData {
    private LegendLivingData() {
    }

    public static List<Integer> tiers(EntityLivingBase entity) {
        if (entity instanceof ILegendPlayer) return ((ILegendPlayer) entity).getLegendSoulRingTiers();
        if (entity instanceof ILegendMob) return ((ILegendMob) entity).getLegendSoulRingTiers();
        return List.of();
    }

    public static int[] attributes(EntityLivingBase entity) {
        if (entity instanceof ILegendPlayer) return ((ILegendPlayer) entity).getLegendAttributes();
        if (entity instanceof ILegendMob) return ((ILegendMob) entity).getLegendAttributes();
        return new int[8];
    }

    public static int soulRingYearSum(EntityLivingBase entity) {
        if (entity instanceof ILegendMob mob) return mob.getLegendSoulRingYearSum();
        return entity instanceof ILegendPlayer player ? player.getLegendSoulRingYearSum() : 0;
    }

    public static int getSoulRingRateSum(EntityLivingBase entity) {
        if (entity instanceof ILegendMob mob) return mob.getLegendSoulRingRateSum();
        if (!(entity instanceof ILegendPlayer player)) return 0;
        int sum = 0;
        for (int tier : player.getLegendSoulRingTiers()) if (tier <= player.getLegendSoulGrade()) sum += tier + 1;
        return sum;
    }

    /** 照搬 OLD EntityLivingBase.isShowExtraInfo L3910-3912：魂环/格挡/闪避/阶段/魂阶任一成立即显示。 */
    public static boolean isShowExtraInfo(EntityLivingBase entity) {
        ILegendAttributes attrs = (ILegendAttributes) entity;
        if (!tiers(entity).isEmpty() || attrs.getParry() > 0 || attrs.getDodge() > 0) return true;
        if (entity instanceof ILegendPlayer) {
            ILegendPlayer p = (ILegendPlayer) entity;
            return p.getLegendStage() > 0 || p.getLegendSoulGrade() > 0;
        }
        if (entity instanceof ILegendMob) {
            ILegendMob m = (ILegendMob) entity;
            return m.getLegendStage() > 0 || m.getLegendSoulGrade() > 0;
        }
        return false;
    }

    /** 照搬 OLD EntityLivingBase.getMaxSoulRing：取魂环列表中的最大阶。 */
    public static int getMaxSoulRing(EntityLivingBase entity) {
        if (entity instanceof ILegendMob mob) return mob.getLegendMaxSoulRing();
        int max = -1;
        for (int tier : tiers(entity)) {
            if (tier > max) max = tier;
        }
        return max;
    }

    /** 照搬 OLD EntityLivingBase.getSoulRingHealthRateSum L1409-1416。 */
    public static int getSoulRingHealthRateSum(EntityLivingBase entity) {
        byte grade = 0;
        if (entity instanceof ILegendPlayer) {
            grade = ((ILegendPlayer) entity).getLegendSoulGrade();
        } else if (entity instanceof ILegendMob) {
            grade = ((ILegendMob) entity).getLegendSoulGrade();
        }
        int sum = 0;
        for (int tier : tiers(entity)) if (tier <= grade) sum += 2 + tier * 4;
        return sum;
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
            ((ILegendPlayer) entity).applyLegendSync(attributes, tiers, state, stage, soulGrade, syncTiers);
        } else if (entity instanceof ILegendMob) {
            ((ILegendMob) entity).applyLegendSync(attributes, tiers, state, stage, soulGrade);
        }
    }
}
