package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.S2CAttributes;
import cn.wensc.mitemod.legend.network.S2CLegendStorage;
import net.minecraft.EntityPlayer;
import net.minecraft.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 跨世界/重生后强制重发魂环数据，照搬 OLD 重置缓存触发同步的效果。 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDimensionSyncMixin {
    @Inject(method = "travelToDimension", at = @At("RETURN"))
    private void legend$syncOnTravel(int dimension, CallbackInfo ci) {
        legend$resync((ServerPlayer) (Object) this);
    }

    @Inject(method = "clonePlayer", at = @At("RETURN"))
    private void legend$syncOnClone(EntityPlayer original, boolean respawn, CallbackInfo ci) {
        legend$resync((ServerPlayer) (Object) this);
    }

    private static void legend$resync(ServerPlayer player) {
        if (!(player instanceof ILegendPlayer)) return;
        LegendNetwork.sendToPlayer(player, new S2CLegendStorage(player));
        LegendNetwork.sendToPlayer(player, new S2CAttributes(player));
    }
}
