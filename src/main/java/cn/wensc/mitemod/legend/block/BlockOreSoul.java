package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.BlockOre;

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
    public int getItemSubtype(int metadata) {
        // 与旧存档中的已挖掘魂矿保持一致；时运由 BlockOre 按方块原始 metadata 判断。
        return 1;
    }
}
