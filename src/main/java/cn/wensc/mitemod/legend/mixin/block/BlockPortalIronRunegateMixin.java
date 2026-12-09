package cn.wensc.mitemod.legend.mixin.block;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.BlockPortal;
import net.minecraft.BlockRunestone;
import net.minecraft.Material;
import net.minecraft.World;
import net.minecraft.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 按 OLD BlockPortal 补齐当前映射环境缺失的铁符文石识别与半径材质分支。 */
@Mixin(BlockPortal.class)
public abstract class BlockPortalIronRunegateMixin {
    @Invoker("getFrameMinX")
    protected abstract int invokeGetFrameMinX(World world, int x, int y, int z);

    @Invoker("getFrameMaxX")
    protected abstract int invokeGetFrameMaxX(World world, int x, int y, int z);

    @Invoker("getFrameMinY")
    protected abstract int invokeGetFrameMinY(World world, int x, int y, int z);

    @Invoker("getFrameMaxY")
    protected abstract int invokeGetFrameMaxY(World world, int x, int y, int z);

    @Invoker("getFrameMinZ")
    protected abstract int invokeGetFrameMinZ(World world, int x, int y, int z);

    @Invoker("getFrameMaxZ")
    protected abstract int invokeGetFrameMaxZ(World world, int x, int y, int z);

    @Inject(method = "getRunegateType", at = @At("RETURN"), cancellable = true)
    private void legend$detectIronRunegate(World world, int x, int y, int z,
                                           CallbackInfoReturnable<BlockRunestone> cir) {
        if (cir.getReturnValue() != null) return;

        int minX = invokeGetFrameMinX(world, x, y, z);
        int maxX = invokeGetFrameMaxX(world, x, y, z);
        int minY = invokeGetFrameMinY(world, x, y, z);
        int maxY = invokeGetFrameMaxY(world, x, y, z);
        int minZ = invokeGetFrameMinZ(world, x, y, z);
        int maxZ = invokeGetFrameMaxZ(world, x, y, z);

        BlockRunestone iron = LegendBlocks.runestoneIron;
        if (maxX - minX > maxZ - minZ) {
            if (world.getBlock(minX, minY, z) == iron
                    && world.getBlock(maxX, minY, z) == iron
                    && world.getBlock(minX, maxY, z) == iron
                    && world.getBlock(maxX, maxY, z) == iron) {
                cir.setReturnValue(iron);
            }
        } else if (world.getBlock(x, minY, minZ) == iron
                && world.getBlock(x, minY, maxZ) == iron
                && world.getBlock(x, maxY, minZ) == iron
                && world.getBlock(x, maxY, maxZ) == iron) {
            cir.setReturnValue(iron);
        }
    }

    @Redirect(
            method = "getRunegateDestinationCoords",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/WorldServer;getRunegateDomainRadius(Lnet/minecraft/Material;)I")
    )
    private int legend$ironRadiusMaterial(WorldServer world, Material material,
                                          @Local(index = 6) BlockRunestone runestone) {
        if (runestone == LegendBlocks.runestoneIron) {
            material = Material.iron;
        }
        return world.getRunegateDomainRadius(material);
    }
}
