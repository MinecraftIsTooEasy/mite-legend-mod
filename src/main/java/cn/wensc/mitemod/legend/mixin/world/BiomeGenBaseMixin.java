package cn.wensc.mitemod.legend.mixin.world;

import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonArcher;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonWarrior;
import net.minecraft.BiomeGenBase;
import net.minecraft.SpawnListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** OLD BiomeGenBase 自然生成表：弓箭手权重 20/1-4；战士为新增怪，默认 10/1-1。 */
@Mixin(BiomeGenBase.class)
public abstract class BiomeGenBaseMixin {

    @Shadow
    protected List spawnableMonsterList;

    @Inject(method = "<init>(I)V", at = @At("RETURN"))
    private void legend$addLegendSkeletons(int biomeID, CallbackInfo ci) {
        spawnableMonsterList.add(new SpawnListEntry(EntityLegendSkeletonArcher.class, 20, 1, 4));
        spawnableMonsterList.add(new SpawnListEntry(EntityLegendSkeletonWarrior.class, 10, 1, 1));
    }
}
