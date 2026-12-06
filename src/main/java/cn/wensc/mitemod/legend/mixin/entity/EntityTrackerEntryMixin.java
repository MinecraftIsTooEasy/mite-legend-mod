package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.S2CAttributes;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityTrackerEntry;
import net.minecraft.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;

@Mixin(EntityTrackerEntry.class)
public abstract class EntityTrackerEntryMixin {

    @Shadow
    public Entity myEntity;

    @Shadow
    public Set trackingPlayers;

    @Unique
    private final Set<ServerPlayer> legendSyncedPlayers = new HashSet<>();

    @Inject(method = "tryStartWachingThis(Lnet/minecraft/ServerPlayer;)V", at = @At("RETURN"))
    private void legend$syncAttributesWhenTracked(ServerPlayer player, CallbackInfo ci) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        if (!trackingPlayers.contains(player)) return;
        if (!legendSyncedPlayers.add(player)) return;
        if (!(myEntity instanceof EntityMob)) return;
        if (!(myEntity instanceof ILegendMob)) return;
        LegendNetwork.sendToPlayer(player, new S2CAttributes((EntityLivingBase) myEntity));
    }

    @Inject(method = "removePlayerFromTracker(Lnet/minecraft/ServerPlayer;)V", at = @At("HEAD"))
    private void legend$forgetSyncedPlayerOnRemove(ServerPlayer player, CallbackInfo ci) {
        legendSyncedPlayers.remove(player);
    }

    @Inject(method = "removeFromWatchingList(Lnet/minecraft/ServerPlayer;)V", at = @At("HEAD"))
    private void legend$forgetSyncedPlayerOnWatchListRemove(ServerPlayer player, CallbackInfo ci) {
        legendSyncedPlayers.remove(player);
    }
}
