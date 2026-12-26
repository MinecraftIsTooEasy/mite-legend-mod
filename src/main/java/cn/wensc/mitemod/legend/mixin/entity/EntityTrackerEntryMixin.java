package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.soul.LegendMobRings;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.S2CAttributes;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityTrackerEntry;
import net.minecraft.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTrackerEntry.class)
public abstract class EntityTrackerEntryMixin {

    @Shadow
    public Entity myEntity;

    // 距离超限时原版在追踪方法内直接移除玩家，不经过其他移除方法。
    // 跟随原版生成包发送，每次重新进入追踪范围都会同步，也不需要额外的玩家缓存。
    @Inject(method = "tryStartWachingThis(Lnet/minecraft/ServerPlayer;)V",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/EntityTrackerEntry;getPacketForThisEntity()Lnet/minecraft/Packet;")),
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/NetServerHandler;sendPacketToPlayer(Lnet/minecraft/Packet;)V",
                    ordinal = 0, shift = At.Shift.AFTER))
    private void legend$syncAttributesWhenTracked(ServerPlayer player, CallbackInfo ci) {
        if (myEntity instanceof EntityLivingBase living
                && (living instanceof ServerPlayer || LegendMobRings.hasSpawnAttributes(living))) {
            LegendNetwork.sendToPlayer(player, new S2CAttributes(living));
        }
    }
}
