package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendGM;
import net.minecraft.ItemInWorldManager;
import net.minecraft.Minecraft;
import net.minecraft.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** OLD ItemInWorldManager 的 thisPlayerMP.isGm() || Minecraft.inDevMode()。 */
@Mixin(ItemInWorldManager.class)
public abstract class ItemInWorldManagerGmMixin {
    @Shadow
    private ServerPlayer thisPlayerMP;

    @Redirect(
            method = {"setGameType", "getGameType", "isCreative", "initializeGameType"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Minecraft;inDevMode()Z")
    )
    private boolean legend$isGmOrDev() {
        return ((ILegendGM) (Object) this.thisPlayerMP).isGm() || Minecraft.inDevMode();
    }
}
