package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.IBlockWithSubtypes;
import net.minecraft.Material;
import net.minecraft.World;

public class BlockLevelSoulRingGradeStoneCore extends BlockSoulRingStone implements IBlockWithSubtypes {

    public static final String[] SUBNAMES = new String[] {"0", "1", "2", "3", "4", "5", "6"};

    public BlockLevelSoulRingGradeStoneCore(int id, Material material) {
        super(id, material, SoulRingStoneModel.GRADE_CORE);
        this.setHardness(3.0F);
        this.setMaxStackSize(1);
        this.setStepSound(soundStoneFootstep);
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }

    public String getMetadataNotes() { return "Bits 0 - 7是分别对应1-8阶升魂核心"; }

    @Override
    public boolean isValidMetadata(int metadata) { return metadata >= 0 && metadata < 7; }

    @Override
    public int getBlockSubtypeUnchecked(int metadata) { return metadata; }

    @Override
    public String[] getTextures() { return SUBNAMES; }

    @Override
    public String[] getNames() { return SUBNAMES; }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int meta, Entity placer, boolean testOnly) {
        super.onBlockPlacedMITE(world, x, y, z, meta, placer, testOnly);
        if (!world.isRemote && !testOnly && placer instanceof EntityPlayer) {
            ((ILegendPlayer) placer).startLegendAscension(true, x, y, z, meta);
        }
        return true;
    }
}
