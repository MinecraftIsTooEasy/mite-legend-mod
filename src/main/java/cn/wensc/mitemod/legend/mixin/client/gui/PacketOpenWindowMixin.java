package cn.wensc.mitemod.legend.mixin.client.gui;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.gui.GuiPersonProperties;
import cn.wensc.mitemod.legend.inventory.container.ContainerPersonProperties;
import net.minecraft.EntityClientPlayerMP;
import net.minecraft.Minecraft;
import net.minecraft.Packet100OpenWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Packet100OpenWindow.class)
public class PacketOpenWindowMixin {
    @Shadow
    public int inventoryType;
    @Shadow
    public int windowId;

    @Inject(method = "handleOpenWindow", at = @At("HEAD"), cancellable = true)
    private void legend$openProperties(EntityClientPlayerMP player, CallbackInfo ci) {
        if (inventoryType != LegendInit.PROPERTIES_WINDOW_TYPE) return;
        ContainerPersonProperties container = new ContainerPersonProperties(player);
        player.openContainer = container;
        container.windowId = windowId;
        Minecraft.getMinecraft().displayGuiScreen(new GuiPersonProperties(player, container));
        ci.cancel();
    }
}
