package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import moddedmite.rustedironcore.api.world.Dimension;
import net.minecraft.EntityBat;
import net.minecraft.EntityCubic;
import net.minecraft.EntityDragon;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityPhaseSpider;
import net.minecraft.EntityWither;
import net.minecraft.EntityWolf;
import net.minecraft.ItemStack;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class LegendMobRings {
    public static final int MAX_RINGS = 7;

    private LegendMobRings() {
    }

    public static boolean isBoss(EntityLivingBase entity) {
        return entity instanceof EntityDragon || entity instanceof EntityWither;
    }

    public static boolean hasSpawnAttributes(EntityLivingBase entity) {
        return entity instanceof EntityMob || needsWorldInitialization(entity);
    }

    public static boolean needsWorldInitialization(EntityLivingBase entity) {
        return isBoss(entity) || entity instanceof EntityBat
                || entity instanceof EntityCubic || entity instanceof EntityWolf;
    }

    public static void generate(EntityLivingBase entity) {
        if (!entity.onServer()) return;
        applySpawnAttributes(entity);
        if (!(entity instanceof ILegendMob mob)) return;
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
            // 严格照搬 OLD EntityLivingBase.dependsOnDistanceGenerateSoulRing L2520-2568：
            // maxAddTimes 是跨档位递增的累计上限，不是每档重算；各难度/维度的阈值也一致。
            if (difficulty != 1 || dimension != Dimension.OVERWORLD || coord >= 1000) {
                int maxAddTimes = 1;
                for (int tier = EnumSoulRing.values().length - 1; tier >= 0; tier--) {
                    if (coord < EnumSoulRing.get(tier).year) continue;
                    if (dimension == Dimension.OVERWORLD) {
                        if (tier > maxAddTimes) {
                            if (difficulty == 1) {
                                maxAddTimes = tier;
                            } else if (difficulty == 2) {
                                maxAddTimes = tier + 3;
                            } else {
                                maxAddTimes = MAX_RINGS;
                            }
                        }
                    } else if (dimension == Dimension.UNDERWORLD) {
                        if ((tier + 3) > maxAddTimes) {
                            if (difficulty == 1) {
                                maxAddTimes = tier;
                            } else if (difficulty == 2) {
                                maxAddTimes = tier + 3;
                            } else {
                                maxAddTimes = MAX_RINGS;
                            }
                        }
                    } else if (dimension == Dimension.NETHER) {
                        if ((tier + 4) > maxAddTimes) {
                            if (difficulty == 1) {
                                maxAddTimes = tier + 1;
                            } else if (difficulty == 2) {
                                maxAddTimes = tier + 4;
                            } else {
                                maxAddTimes = MAX_RINGS;
                            }
                        }
                    } else {
                        maxAddTimes = EnumSoulRing.values().length;
                    }
                    if (random.nextInt(20 - tier) == 0) {
                        int count = Math.min(Math.max(random.nextInt(Math.max(maxAddTimes, 1)), 1), EnumSoulRing.values().length);
                        for (int j = 0; j < count; j++) {
                            if (random.nextFloat() <= 0.8F) {
                                int maxSoulRing = dimension == Dimension.OVERWORLD ? Math.min(3, tier) : tier;
                                addRing(tiers, maxSoulRing, random);
                            }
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
        applySoulRingAttributes(entity);
    }

    /**
     * 照搬 OLD EntityLivingBase.onSpawned L3579-3615：
     * 按坐标与维度附加基础属性，蝙蝠、方块生物和狼只获得基础属性。
     */
    private static void applySpawnAttributes(EntityLivingBase entity) {
        if (!hasSpawnAttributes(entity)) return;
        if (entity.posX == 0D && entity.posY == 0D && entity.posZ == 0D) {
            net.minecraft.Minecraft.setErrorMessage("call generate soulRing too early, cant find position");
            return;
        }

        int posX = Math.abs((int) entity.posX);
        int posZ = Math.abs((int) entity.posZ);
        int maxCoord;
        int baseRate;
        if (entity.worldObj.isOverworld()) {
            maxCoord = Math.max(posX * 2, posZ * 2);
            baseRate = 1;
        } else if (entity.worldObj.isUnderworld()) {
            maxCoord = Math.max(posX * 10, posZ * 10);
            baseRate = 2;
        } else if (entity.worldObj.isTheNether()) {
            maxCoord = Math.max(posX * 20, posZ * 20);
            baseRate = 3;
        } else if (entity.worldObj.isTheEnd()) {
            maxCoord = Math.max(posX * 5000, posZ * 5000);
            baseRate = 1;
        } else {
            maxCoord = 0;
            baseRate = 0;
        }

        double rate = (double) maxCoord / 1000000D;
        ILegendAttributes attributes = (ILegendAttributes) entity;
        attributes.setPuncture(attributes.getPuncture() + baseRate * 150);
        attributes.setAccuracy(attributes.getAccuracy() + baseRate * 250);

        if (entity instanceof EntityPhaseSpider) return;
        if (!entity.worldObj.isOverworld()) {
            attributes.addAllAttributeDependsOnRate(baseRate * 20);
        }
        if (entity.getRNG().nextDouble() < rate * 100D) {
            attributes.addAllAttributeDependsOnRate(10 + (int) (rate * 10D) * 5);
        }
    }

    public static void applyLoadedAttributes(EntityLivingBase entity) {
        applySpawnAttributes(entity);
        applySoulRingAttributes(entity);
    }

    private static void applySoulRingAttributes(EntityLivingBase entity) {
        if (!(entity instanceof ILegendMob)) return;
        int soulRingSum = LegendLivingData.getSoulRingRateSum(entity);
        if (soulRingSum == 0) return;
        entity.setHealth(entity.getMaxHealth());
        ((ILegendAttributes) entity).addAllAttributeDependsOnRate(10 * soulRingSum);
        if (entity.getEntityAttributeValue(net.minecraft.SharedMonsterAttributes.movementSpeed) > 0d) {
            entity.setEntityAttribute(net.minecraft.SharedMonsterAttributes.movementSpeed,
                    entity.getEntityAttributeValue(net.minecraft.SharedMonsterAttributes.movementSpeed)
                            + (double) soulRingSum * 0.0025d);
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
        if (dimension == Dimension.OVERWORLD) return max;
        // OLD 对未注册维度保持 maxCoord=0，等价于不生成魂环
        return 0;
    }

    public static boolean castFirstReady(EntityMob caster, EntityLivingBase target) {
        ILegendMob mob = (ILegendMob) caster;
        return SoulRingSkillType.castFirstReadyRing(mob.getLegendMobRings(), caster, target) >= 0;
    }

    public static World worldOf(EntityLivingBase entity) {
        return entity.worldObj;
    }
}
