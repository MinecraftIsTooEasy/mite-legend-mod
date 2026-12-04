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

public class BlockLevelSoulRingStoneCore extends Block implements IBlockWithSubtypes {
    public static final String[] SUBNAMES = new String[] {"0", "1", "2", "3", "4", "5", "6"};
    private Icon[] icons = new Icon[7];

    public BlockLevelSoulRingStoneCore(int id, Material material) {
        super(id, material, new BlockConstants().setNeverHidesAdjacentFaces());
        this.setHardness(3.0F);
        this.setMaxStackSize(1);
        this.setStepSound(soundStoneFootstep);
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }

    public String getMetadataNotes() { return "Bits 0 - 7是分别对应1-8阶升灵核心"; }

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
            icons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "level_soulring/core_" + i);
        }
    }

    @Override
    public Icon getIcon(int side, int meta) {
        return icons[Math.max(0, Math.min(6, meta))];
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int meta, Entity placer, boolean testOnly) {
        super.onBlockPlacedMITE(world, x, y, z, meta, placer, testOnly);
        if (!world.isRemote && !testOnly && placer instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) placer;
            int needExp = 1000 + 2000 * meta;
            if (player.experience < needExp) {
                player.addChatMessage((meta + 1) + "阶升灵经验不足，需要经验：" + needExp);
            } else {
                ((ILegendPlayer) player).startLegendAscension(false, x, y, z, meta);
            }
        }
        return true;
    }
}
