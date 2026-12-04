package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.IBlockWithSubtypes;
import net.minecraft.Material;

public class BlockLevelSoulRingStoneFrame extends Block implements IBlockWithSubtypes {
    public static final String[] SUBNAMES = new String[] {"0", "1", "2", "3", "4", "5", "6"};
    private Icon[] icons = new Icon[7];

    public BlockLevelSoulRingStoneFrame(int id, Material material) {
        super(id, material, new BlockConstants().setNeverHidesAdjacentFaces());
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

    @Override
    public void registerIcons(IconRegister register) {
        icons = new Icon[7];
        for (int i = 0; i < 7; i++) {
            icons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "level_soulring/frame_" + i);
        }
    }

    @Override
    public Icon getIcon(int side, int meta) {
        return icons[Math.max(0, Math.min(6, meta))];
    }
}
