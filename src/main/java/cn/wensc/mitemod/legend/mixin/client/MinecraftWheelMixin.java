package cn.wensc.mitemod.legend.mixin.client;

import cn.wensc.mitemod.legend.keybinding.LegendKeybindings;
import cn.wensc.mitemod.legend.network.C2SLegendSignal;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import net.minecraft.InventoryPlayer;
import net.minecraft.Minecraft;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 照搬 OLD Minecraft.runTick 的 Alt+滚轮切换魂环技能 */
@Mixin(Minecraft.class)
public abstract class MinecraftWheelMixin {
    @Redirect(
            method = "runTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/InventoryPlayer;changeCurrentItem(I)V")
    )
    private void legend$wheelCycleSkill(InventoryPlayer inventory, int wheel) {
        Minecraft mc = (Minecraft) (Object) this;
        boolean altDown = Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
        if (mc.thePlayer != null && altDown) {
            // 照搬 OLD：上滚 dir=-1，下滚 dir=+1，发包给服务端权威切换
            byte dir = (byte) (wheel > 0 ? -1 : 1);
            LegendNetwork.sendToServer(new C2SLegendSignal(C2SLegendSignal.CYCLE_SKILL, dir));
            return;
        }
        inventory.changeCurrentItem(wheel);
    }
}
