package cn.wensc.mitemod.legend.mixin.world;

import cn.wensc.mitemod.legend.api.ILegendLiving;
import cn.wensc.mitemod.legend.soul.LegendMobRings;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 照搬 OLD World.getClosestVulnerablePlayer L6681-6701：
 * 1. 隐身玩家完全不进入候选列表；
 * 2. 原版按护甲可见度缩短侦测距离的分支不再生效。
 */
@Mixin(World.class)
public abstract class WorldMixin {
    // 召唤、末地生成和史莱姆分裂不一定走 onSpawnWithEgg；在首个追踪包之前初始化。
    @Inject(method = "onEntityAdded", at = @At("HEAD"))
    private void legend$initializeSpecialMobs(Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityLivingBase living && LegendMobRings.needsWorldInitialization(living)
                && living.onServer() && living.getHealth() > 0) {
            ((ILegendLiving) living).initializeLegendSpawnAttributes();
        }
    }

    @Redirect(method = "getClosestVulnerablePlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityPlayer;isEntityAlive()Z"))
    private boolean legend$excludeInvisiblePlayers(EntityPlayer player) {
        return player.isEntityAlive() && !player.isInvisible();
    }

    @Redirect(method = "getClosestVulnerablePlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityPlayer;isInvisible()Z"))
    private boolean legend$disableInvisibleDistancePenalty(EntityPlayer player) {
        return false;
    }
}
