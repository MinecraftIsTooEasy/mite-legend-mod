package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Block;
import net.minecraft.BlockOreStorage;

public class BlockSoulStorage extends BlockOreStorage {
    public BlockSoulStorage(int id) {
        super(id, LegendMaterials.SOUL);
        this.setStepSound(Block.soundMetalFootstep);
        this.setUnlocalizedName("blockSoul");
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "soul_block");
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }
}
