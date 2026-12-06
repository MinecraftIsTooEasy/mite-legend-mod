package cn.wensc.mitemod.legend.mixin.item;

import net.minecraft.Potion;
import net.minecraft.PotionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

/** 参考 MITE 源码：potionRequirements 不注册 id 14，隐身药水无法酿造获得。 */
@Mixin(PotionHelper.class)
public abstract class PotionHelperMixin {
    @Shadow private static HashMap potionRequirements;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void legend$removeInvisibilityBrewing(CallbackInfo ci) {
        if (potionRequirements != null) {
            potionRequirements.remove(Potion.invisibility.getId());
        }
    }
}
