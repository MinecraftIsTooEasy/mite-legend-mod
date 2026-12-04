package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.IBlockWithSubtypes;
import net.minecraft.Material;
import net.minecraft.World;

public class BlockLevelSoulRingGradeStoneCore extends Block implements IBlockWithSubtypes {
    public static final String[] SUBNAMES = new String[] {"0", "1", "2", "3", "4", "5", "6"};
    private Icon[] icons = new Icon[7];
    public Icon side_icons;

    public BlockLevelSoulRingGradeStoneCore(int id, Material material) {
        super(id, material, new BlockConstants().setNeverHidesAdjacentFaces());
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
    public boolean isStandardFormCube(boolean[] a, int metadata) { return false; }

    @Override
    public void registerIcons(IconRegister register) {
        icons = new Icon[7];
        for (int i = 0; i < 7; i++) {
            icons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "level_soulring/grade_" + i);
        }
        side_icons = register.registerIcon(LegendInit.RESOURCE_PREFIX + "level_soulring/grade_side");
    }

    @Override
    public Icon getIcon(int side, int meta) {
        if (side == 1) {
            return icons[Math.max(0, Math.min(6, meta))];
        } else {
            return side_icons;
        }
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int meta, Entity placer, boolean testOnly) {
        super.onBlockPlacedMITE(world, x, y, z, meta, placer, testOnly);
        if (!world.isRemote && !testOnly && placer instanceof EntityPlayer) {
            ((ILegendPlayer) placer).startLegendAscension(true, x, y, z, meta);
        }
        return true;
    }
}
