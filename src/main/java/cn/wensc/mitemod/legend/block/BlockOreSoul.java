package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockOre;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.EntityItem;
import net.minecraft.ItemStack;

public class BlockOreSoul extends BlockOre {
    public BlockOreSoul(int id) {
        super(id, LegendMaterials.SOUL, 5);
        this.setUnlocalizedName("oreSoul");
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "soul_ore");
        this.setHardness(4.5F);
        this.setStepSound(soundStoneFootstep);
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        if (info.world.isRemote) return 0;
        ItemStack drop = new ItemStack(this, 1, 1);
        EntityItem entity = new EntityItem(info.world, info.drop_x + 0.5D, info.drop_y + 0.5D, info.drop_z + 0.5D, drop);
        info.world.spawnEntityInWorld(entity);
        return 1;
    }
}
