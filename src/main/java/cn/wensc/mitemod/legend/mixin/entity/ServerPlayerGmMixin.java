package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendGM;
import net.minecraft.Minecraft;
import net.minecraft.NBTTagCompound;
import net.minecraft.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** OLD EntityPlayerMP.canCommandSenderUseCommand: (inDevMode() || isGm()) ? true : ... */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerGmMixin {
    @Redirect(
            method = "canCommandSenderUseCommand",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Minecraft;inDevMode()Z")
    )
    private boolean legend$isGmOrDev() {
        return Minecraft.inDevMode() || ((ILegendGM) (Object) this).isGm();
    }

    // 按要求不让游戏模式被存档持久化：旧档读入前也丢掉该键，重进时由世界默认模式重新初始化。
    @Inject(method = "readEntityFromNBT", at = @At("HEAD"))
    private void legend$ignoreStoredPlayerGameType(NBTTagCompound compound, CallbackInfo ci) {
        compound.removeTag("playerGameType");
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void legend$dropPlayerGameType(NBTTagCompound compound, CallbackInfo ci) {
        compound.removeTag("playerGameType");
    }
}
