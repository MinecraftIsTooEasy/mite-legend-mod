package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.keybinding.LegendKeybindings;
import cn.wensc.mitemod.legend.network.C2SLegendSignal;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import net.minecraft.EntityClientPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityClientPlayerMP.class)
public class ClientPlayerMixin {
    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void legend$keys(CallbackInfo ci) {
        if (LegendKeybindings.openProperties != null && LegendKeybindings.openProperties.isPressed()) {
            LegendNetwork.sendToServer(new C2SLegendSignal(C2SLegendSignal.OPEN_PROPERTIES));
        }
        if (LegendKeybindings.useSkill != null && LegendKeybindings.useSkill.isPressed()) {
            LegendNetwork.sendToServer(new C2SLegendSignal(C2SLegendSignal.CAST_SKILL));
        }
    }
}
