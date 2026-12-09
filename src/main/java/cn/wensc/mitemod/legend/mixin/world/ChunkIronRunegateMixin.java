package cn.wensc.mitemod.legend.mixin.world;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.Chunk;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** OLD Chunk:1352 客户端也要为铁符文石调用 onBlockAdded，以刷新相邻符文门。 */
@Mixin(Chunk.class)
public abstract class ChunkIronRunegateMixin {
    @Redirect(
            method = "setBlockIDWithMetadata",
            at = @At(value = "FIELD", target = "Lnet/minecraft/World;isRemote:Z", ordinal = 1)
    )
    private boolean legend$allowIronRunestoneClientAdd(World world,
                                                       @Local(index = 4) int blockID) {
        if (blockID == LegendBlocks.runestoneIron.blockID) {
            return false;
        }
        return world.isRemote;
    }
}
