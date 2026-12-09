package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.block.BlockSoulRingStone;

import moddedmite.rustedironcore.api.model.blockbench.BatchedBlockEntityRenderer;

import net.minecraft.TileEntity;
import net.minecraft.TileEntitySpecialRenderer;
import net.minecraft.World;

public class SoulRingStoneRenderer extends TileEntitySpecialRenderer
        implements BatchedBlockEntityRenderer {

    @Override
    public void renderTileEntityAt(
            TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile.getBlockType() instanceof BlockSoulRingStone block)) return;
        World world = tile.getWorldObj();
        if (world == null) return;
        int light = block.getMixedBrightnessForBlock(world, tile.xCoord, tile.yCoord, tile.zCoord);
        // Source element coordinates already occupy [0,16] around this block's origin.
        LegendSoulRingModels.INSTANCE.renderBlock(
                block.model(),
                tile.getBlockMetadata(),
                LegendSoulRingModels.animationSeconds(world, partialTicks),
                light, x, y, z);
    }

    @Override
    public void onWorldChange(World world) {
        LegendSoulRingModels.INSTANCE.onWorldChange();
    }
}
