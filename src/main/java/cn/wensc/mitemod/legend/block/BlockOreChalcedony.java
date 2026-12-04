package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.item.ItemChalcedony;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockOre;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.EntityItem;
import net.minecraft.ItemStack;
import net.minecraft.Material;

public class BlockOreChalcedony extends BlockOre {
    public BlockOreChalcedony(int id, Material material, int minHarvestLevel) {
        super(id, material, minHarvestLevel);
        this.setUnlocalizedName("oreChalcedony");
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "block_chalcedony");
        this.setHardness(3.0F);
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        if (info.world.isRemote) return 0;
        ItemStack drop = new ItemStack(ItemChalcedony.INSTANCE, 1 + info.world.rand.nextInt(2));
        EntityItem entity = new EntityItem(info.world, info.drop_x + 0.5D, info.drop_y + 0.5D, info.drop_z + 0.5D, drop);
        info.world.spawnEntityInWorld(entity);
        return 1;
    }
}
