package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.tileentity.TileEntitySoulRingStone;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.ITileEntityProvider;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

/** A shared native TileEntity host for the original animated/static AJ projects. */
public abstract class BlockSoulRingStone extends Block implements ITileEntityProvider {

    private final SoulRingStoneModel model;
    private final Icon[] particleIcons = new Icon[7];

    protected BlockSoulRingStone(int id, Material material, SoulRingStoneModel model) {
        super(id, material, new BlockConstants().setNeverHidesAdjacentFaces());
        this.model = model;
    }

    public SoulRingStoneModel model() {
        return this.model;
    }

    @Override
    public void registerIcons(IconRegister register) {
        // The four models share this 16x16 material face in each tier's embedded texture.
        // Native digging particles sample getIcon(0, metadata), independently of the TESR.
        for (int tier = 0; tier < this.particleIcons.length; tier++)
            this.particleIcons[tier] = register.registerIcon(
                    LegendInit.RESOURCE_PREFIX + "level_soulring/particles/" + tier);
        this.blockIcon = this.particleIcons[0];
    }

    @Override
    public Icon getIcon(int side, int metadata) {
        return this.particleIcons[Math.max(0, Math.min(6, metadata))];
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntitySoulRingStone();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int oldBlock, int oldMetadata) {
        super.breakBlock(world, x, y, z, oldBlock, oldMetadata);
        world.removeBlockTileEntity(x, y, z);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isStandardFormCube(boolean[] standardFormCube, int metadata) {
        return false;
    }
}
