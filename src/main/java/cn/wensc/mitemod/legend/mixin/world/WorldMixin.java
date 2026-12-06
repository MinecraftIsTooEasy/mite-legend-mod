package cn.wensc.mitemod.legend.mixin.world;

import net.minecraft.EntityPlayer;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 照搬 OLD World.getClosestVulnerablePlayer L6681-6701：
 * 1. 隐身玩家完全不进入候选列表；
 * 2. 原版按护甲可见度缩短侦测距离的分支不再生效。
 */
@Mixin(World.class)
public abstract class WorldMixin {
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
