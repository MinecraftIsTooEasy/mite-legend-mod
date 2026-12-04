package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import moddedmite.rustedironcore.api.world.Dimension;
import net.minecraft.EntityDragon;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityWither;
import net.minecraft.ItemStack;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class LegendMobRings {
    public static final int MAX_RINGS = 7;

    private LegendMobRings() {
    }

    public static void generate(EntityLivingBase entity) {
        if (!(entity instanceof EntityMob) || !entity.onServer()) return;
        ILegendMob mob = (ILegendMob) entity;
        List<Integer> tiers = new ArrayList<>(mob.getLegendSoulRingTiers());
        Random random = entity.getRNG();

        if (entity instanceof EntityDragon) {
            for (int j = 0; j < MAX_RINGS; j++) addRing(tiers, EnumSoulRing.TenmillionsRing.ordinal(), random);
        } else if (entity instanceof EntityWither) {
            for (int j = 0; j < MAX_RINGS; j++) addRing(tiers, EnumSoulRing.TenMillionRing.ordinal(), random);
        } else {
            Dimension dimension = Dimension.fromWorld(entity.worldObj);
            long coord = coordinateFactor(entity, dimension);
            int difficulty = LegendConfig.difficulty();
            for (int tier = EnumSoulRing.values().length - 1; tier >= 0; tier--) {
                if (coord < EnumSoulRing.get(tier).year) continue;
                int maxAdd;
                if (dimension == Dimension.END) {
                    maxAdd = MAX_RINGS;
                } else if (difficulty == 3) {
                    maxAdd = MAX_RINGS;
                } else if (dimension == Dimension.NETHER) {
                    maxAdd = difficulty == 1 ? tier + 1 : tier + 4;
                } else if (dimension == Dimension.UNDERWORLD) {
                    maxAdd = difficulty == 1 ? tier : tier + 3;
                } else {
                    maxAdd = difficulty == 1 ? Math.min(3, tier) : tier + 3;
                }
                if (random.nextInt(20 - tier) == 0) {
                    int count = Math.min(Math.max(random.nextInt(Math.max(maxAdd, 1)), 1), EnumSoulRing.values().length);
                    for (int j = 0; j < count; j++) {
                        if (random.nextFloat() <= 0.8F) {
                            int maxSoulRing = dimension == Dimension.OVERWORLD ? Math.min(3, tier) : tier;
                            addRing(tiers, maxSoulRing, random);
                        }
                    }
                }
            }
        }

        mob.setLegendMobRings(toStacks(tiers));
        int maxTier = 0;
        for (int tier : tiers) maxTier = Math.max(maxTier, tier);
        mob.setLegendStage((byte) Math.min(7, tiers.size()));
        mob.setLegendSoulGrade((byte) maxTier);
        int soulRingSum = LegendLivingData.getSoulRingRateSum(entity);
        if(soulRingSum != 0) {
            entity.setHealth(entity.getMaxHealth());
            ((cn.wensc.mitemod.legend.api.ILegendAttributes) entity).addAllAttributeDependsOnRate(10 * soulRingSum);
            if(entity.getEntityAttributeValue(net.minecraft.SharedMonsterAttributes.movementSpeed) > 0d) {
                entity.setEntityAttribute(net.minecraft.SharedMonsterAttributes.movementSpeed,
                        entity.getEntityAttributeValue(net.minecraft.SharedMonsterAttributes.movementSpeed) + (double) soulRingSum * 0.0025d);
            }
        }
    }

    public static void addRing(List<Integer> tiers, int tier, Random random) {
        int safe = Math.max(0, Math.min(7, tier));
        if (tiers.size() < MAX_RINGS) {
            tiers.add(safe);
            return;
        }
        int minIndex = 0;
        for (int i = 1; i < tiers.size(); i++) {
            if (EnumSoulRing.get(tiers.get(i)).year < EnumSoulRing.get(tiers.get(minIndex)).year) minIndex = i;
        }
        if (EnumSoulRing.get(safe).year > EnumSoulRing.get(tiers.get(minIndex)).year) {
            tiers.set(minIndex, safe);
        }
    }

    public static List<ItemStack> toStacks(List<Integer> tiers) {
        List<ItemStack> rings = new ArrayList<>();
        for (int tier : tiers) {
            ItemStack stack = new ItemStack(LegendItems.soulRing, 1, Math.max(0, Math.min(7, tier)));
            ItemSoulRing.rollRandomRingSkill(stack);
            rings.add(stack);
        }
        return rings;
    }

    public static List<Integer> fromStacks(List<ItemStack> rings) {
        List<Integer> tiers = new ArrayList<>();
        for (ItemStack stack : rings) {
            if (stack != null && stack.getItem() == LegendItems.soulRing) tiers.add(Math.max(0, Math.min(7, stack.getItemSubtype())));
        }
        return tiers;
    }

    public static int sumYears(List<Integer> tiers) {
        int sum = 0;
        for (int tier : tiers) sum += EnumSoulRing.get(tier).year;
        return sum;
    }

    private static long coordinateFactor(EntityLivingBase entity, Dimension dimension) {
        long x = Math.abs((long) entity.posX);
        long z = Math.abs((long) entity.posZ);
        long max = Math.max(x, z);
        if (dimension == Dimension.UNDERWORLD) return max * 10;
        if (dimension == Dimension.NETHER) return max * 20;
        if (dimension == Dimension.END) return max * 1000000;
        if (dimension != Dimension.OVERWORLD && dimension != null) return max * 100;
        return max;
    }

    public static boolean castFirstReady(EntityMob caster, EntityLivingBase target) {
        ILegendMob mob = (ILegendMob) caster;
        return SoulRingSkillType.castFirstReadyRing(mob.getLegendMobRings(), caster, target) >= 0;
    }

    public static World worldOf(EntityLivingBase entity) {
        return entity.worldObj;
    }
}
