package cn.wensc.mitemod.legend.mixin.client;

import cn.wensc.mitemod.legend.item.ItemRingBlade;
import cn.wensc.mitemod.legend.network.C2SLegendSignal;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import net.minecraft.EntityClientPlayerMP;
import net.minecraft.GuiScreen;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftRingBladeClickMixin {
    @Shadow
    public EntityClientPlayerMP thePlayer;

    @Shadow
    private int leftClickCounter;

    @Inject(method = "clickMouse", at = @At("HEAD"), cancellable = true)
    private void legend$throwRingBlade(int button, CallbackInfo ci) {
        if (button != 0 || !GuiScreen.isCtrlKeyDown()) return;
        if (this.thePlayer == null) return;
        ItemStack held = this.thePlayer.getHeldItemStack();
        if (held == null || !(held.getItem() instanceof ItemRingBlade)) return;

        if (this.leftClickCounter <= 0) {
            this.leftClickCounter = 10;
            this.thePlayer.swingArm();
            LegendNetwork.sendToServer(new C2SLegendSignal(C2SLegendSignal.RING_BLADE_THROW));
        }
        ci.cancel();
    }
}
