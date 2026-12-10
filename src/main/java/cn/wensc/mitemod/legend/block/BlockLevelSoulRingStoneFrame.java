package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.IBlockWithSubtypes;
import net.minecraft.Material;

public class BlockLevelSoulRingStoneFrame extends BlockSoulRingStone implements IBlockWithSubtypes {

    public static final String[] SUBNAMES = new String[] {"0", "1", "2", "3", "4", "5", "6"};

    public BlockLevelSoulRingStoneFrame(int id, Material material) {
        super(id, material, SoulRingStoneModel.FRAME);
        this.setHardness(3.0F);
        this.setMaxStackSize(8);
        this.setStepSound(soundStoneFootstep);
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }

    public String getMetadataNotes() { return "Bits 0 - 7是分别对应1-8阶灵魂框架"; }

    @Override
    public boolean isValidMetadata(int metadata) { return metadata >= 0 && metadata < 7; }

    @Override
    public int getBlockSubtypeUnchecked(int metadata) { return metadata; }

    @Override
    public String[] getTextures() { return SUBNAMES; }

    @Override
    public String[] getNames() { return SUBNAMES; }

}
