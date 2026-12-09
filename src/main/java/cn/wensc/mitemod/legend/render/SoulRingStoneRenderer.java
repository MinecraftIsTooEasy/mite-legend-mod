package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.block.BlockSoulRingStone;

import net.minecraft.TileEntity;
import net.minecraft.TileEntitySpecialRenderer;
import net.minecraft.World;

import org.lwjgl.opengl.GL11;

public class SoulRingStoneRenderer extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(
            TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile.getBlockType() instanceof BlockSoulRingStone block)) return;
        World world = tile.getWorldObj();
        if (world == null) return;
        int light = block.getMixedBrightnessForBlock(world, tile.xCoord, tile.yCoord, tile.zCoord);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            // Source element coordinates already occupy [0,16] around this block's origin.
            GL11.glTranslated(x, y, z);
            GL11.glColor4f(1, 1, 1, 1);
            LegendSoulRingModels.INSTANCE.render(
                    block.model(),
                    tile.getBlockMetadata(),
                    LegendSoulRingModels.animationSeconds(world, partialTicks),
                    light);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    @Override
    public void onWorldChange(World world) {
        LegendSoulRingModels.INSTANCE.onWorldChange();
    }
}
