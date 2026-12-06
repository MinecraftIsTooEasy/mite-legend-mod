package cn.wensc.mitemod.legend.mixin.client;

import cn.wensc.mitemod.legend.block.BlockSoulWorkbench;
import net.minecraft.Block;
import net.minecraft.ClientPlayer;
import net.minecraft.Container;
import net.minecraft.ContainerWorkbench;
import net.minecraft.Entity;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayer.class)
public abstract class ClientPlayerSoulWorkbenchMixin {
    @Inject(method = "getBenchAndToolsModifier(Lnet/minecraft/Container;)F", at = @At("HEAD"), cancellable = true)
    private void legend$forceSoulWorkbenchSpeed(Container container, CallbackInfoReturnable<Float> cir) {
        if (!(container instanceof ContainerWorkbench)) return;
        World world = ((Entity) (Object) this).getWorld();
        if (world == null) return;
        ContainerWorkbench workbench = (ContainerWorkbench) container;
        Block block = world.getBlock(workbench.x, workbench.y, workbench.z);
        if (block instanceof BlockSoulWorkbench) {
            cir.setReturnValue(Float.MAX_VALUE);
        }
    }
}
