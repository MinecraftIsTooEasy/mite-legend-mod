package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendGM;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** OLD EntityPlayer: private boolean isGm; isGm()/setGm(); inCreativeMode() 把 GM 视为创造。 */
@Mixin(EntityPlayer.class)
public abstract class EntityPlayerGmMixin implements ILegendGM {
    @Unique
    private boolean legend$isGm;

    @Override
    public boolean isGm() {
        return this.legend$isGm;
    }

    @Override
    public void setGm(boolean flag) {
        this.legend$isGm = flag;
    }

    @Inject(method = "inCreativeMode", at = @At("HEAD"), cancellable = true)
    private void legend$inCreativeMode(CallbackInfoReturnable<Boolean> cir) {
        if (this.legend$isGm) {
            cir.setReturnValue(true);
        }
    }
}
