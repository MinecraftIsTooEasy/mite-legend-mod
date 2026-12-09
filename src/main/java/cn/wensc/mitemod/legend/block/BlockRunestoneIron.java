package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.LegendInit;
import net.minecraft.Block;
import net.minecraft.BlockRunestone;
import net.minecraft.IconRegister;
import net.minecraft.Material;

/** OLD Block.runestoneIron 的构造链；protected 方法需在子类内调用。 */
public class BlockRunestoneIron extends BlockRunestone {
    public BlockRunestoneIron(int id, Material runeMetal) {
        super(id, runeMetal);
        this.setHardness(2.4F);
        this.setResistance(20.0F);
        this.setStepSound(Block.soundStoneFootstep);
        this.setUnlocalizedName("runestone");
        this.setTextureName("obsidian");
    }

    @Override
    public void registerIcons(IconRegister register) {
        // 当前环境只加载 mod 资源域，按 OLD 的图标分工改到 mite_legend 域，避免顶部/侧面缺图。
        blockIcon = register.registerIcon(LegendInit.RESOURCE_PREFIX + "obsidian");
        for (int i = 0; i < iconArray.length; i++) {
            iconArray[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "runestones/iron/" + i);
        }
    }
}
