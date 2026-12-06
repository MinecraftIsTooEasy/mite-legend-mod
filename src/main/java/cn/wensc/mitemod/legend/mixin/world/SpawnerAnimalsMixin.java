package cn.wensc.mitemod.legend.mixin.world;

import cn.wensc.mitemod.legend.config.LegendConfig;
import net.minecraft.EnumCreatureType;
import net.minecraft.SpawnerAnimals;
import net.minecraft.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 照搬 OLD SpawnerAnimals：难度影响怪物数量上限与刷怪频率。 */
@Mixin(SpawnerAnimals.class)
public abstract class SpawnerAnimalsMixin {

    @Redirect(method = "trySpawningHostileMobs", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/EnumCreatureType;getMaxNumberOfCreature()I"))
    private int legend$modifyMobLimit(EnumCreatureType instance) {
        int base = instance.getMaxNumberOfCreature();
        switch (LegendConfig.difficulty()) {
            case 3:
                return base * 256;
            case 2:
                return base * 2;
            default:
                return base;
        }
    }

    @Redirect(method = "performRandomLivingEntitySpawning", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/SpawnerAnimals;calcEffectiveHostileMobSpawningRateModifier(Lnet/minecraft/WorldServer;)F"))
    private float legend$modifySpawnRate(SpawnerAnimals instance, WorldServer world) {
        float base = instance.calcEffectiveHostileMobSpawningRateModifier(world);
        switch (LegendConfig.difficulty()) {
            case 3:
                return base * 5.0F;
            case 2:
                return base * 2.0F;
            default:
                return base;
        }
    }
}
