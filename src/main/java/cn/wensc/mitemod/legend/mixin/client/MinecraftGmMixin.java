package cn.wensc.mitemod.legend.mixin.client;

import cn.wensc.mitemod.legend.api.ILegendGM;
import net.minecraft.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** OLD Minecraft.inDevMode(): in_dev_mode || (getClientPlayer() != null && getClientPlayer().isGm()) */
@Mixin(Minecraft.class)
public abstract class MinecraftGmMixin {
    @Inject(method = "inDevMode", at = @At("HEAD"), cancellable = true)
    private static void legend$inDevMode(CallbackInfoReturnable<Boolean> cir) {
        if (Minecraft.getClientPlayer() != null
                && ((ILegendGM) (Object) Minecraft.getClientPlayer()).isGm()) {
            cir.setReturnValue(true);
        }
    }
}
