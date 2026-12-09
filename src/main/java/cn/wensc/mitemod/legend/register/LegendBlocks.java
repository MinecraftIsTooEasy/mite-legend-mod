package cn.wensc.mitemod.legend.register;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.BlockLevelSoulRingGradeStoneCore;
import cn.wensc.mitemod.legend.block.BlockLevelSoulRingStoneBase;
import cn.wensc.mitemod.legend.block.BlockLevelSoulRingStoneCore;
import cn.wensc.mitemod.legend.block.BlockLevelSoulRingStoneFrame;
import cn.wensc.mitemod.legend.block.BlockOreChalcedony;
import cn.wensc.mitemod.legend.block.BlockOreSoul;
import cn.wensc.mitemod.legend.block.BlockRunestoneIron;
import cn.wensc.mitemod.legend.block.BlockSoulAnvil;
import cn.wensc.mitemod.legend.block.BlockSoulWorkbench;
import cn.wensc.mitemod.legend.block.BlockSoulStorage;
import net.minecraft.Block;
import net.minecraft.BlockAnvil;
import net.minecraft.BlockRunestone;
import net.minecraft.Item;
import net.minecraft.ItemAnvilBlock;
import net.minecraft.ItemRunestone;
import net.minecraft.Material;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class LegendBlocks {
    public static final Block oreChalcedony = new BlockOreChalcedony(getNextBlockID(), Material.stone, 2);
    public static final Block oreSoul = new BlockOreSoul(getNextBlockID());
    public static final Block blockSoul = new BlockSoulStorage(getNextBlockID());
    public static final BlockSoulAnvil anvilSoul = new BlockSoulAnvil(getNextBlockID());
    public static final Block soulRingFrame = new BlockLevelSoulRingStoneFrame(getNextBlockID(), Material.stone)
            .setUnlocalizedName("levelSoulRingStoneFrame");
    public static final Block soulRingBase = new BlockLevelSoulRingStoneBase(getNextBlockID(), Material.stone)
            .setUnlocalizedName("levelSoulRingStoneBase");
    public static final Block levelSoulRingCore = new BlockLevelSoulRingStoneCore(getNextBlockID(), Material.stone)
            .setUnlocalizedName("levelSoulRingStoneCore");
    public static final Block levelSoulRingGradeCore = new BlockLevelSoulRingGradeStoneCore(getNextBlockID(), Material.stone)
            .setUnlocalizedName("levelSoulRingGradeStoneCore");
    public static final BlockSoulWorkbench soulWorkbench = (BlockSoulWorkbench)
            new BlockSoulWorkbench(getNextBlockID()).setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    // OLD Block.runestoneIron: new BlockRunestone(303, Material.iron) + 相同属性链
    public static final BlockRunestone runestoneIron = (BlockRunestone) new BlockRunestoneIron(getNextBlockID(), Material.iron)
            .setCreativeTab(LegendCreativeTabs.tabLegendBlock);

    private static int getNextBlockID() {
        return IdUtil.getNextBlockID();
    }

    public static void registerBlocks(ItemRegistryEvent event) {
        registerBlock(event, "block_chalcedony", "oreChalcedony", oreChalcedony);
        registerBlock(event, "soul_ore", "oreSoul", oreSoul);
        registerBlock(event, "soul_block", "blockSoul", blockSoul);
        registerBlock(event, "anvil/soul/base", "anvilSoul", anvilSoul);
        net.minecraft.Item.itemsList[anvilSoul.blockID] = new ItemAnvilBlock(anvilSoul).setUnlocalizedName("anvilSoul");
        registerMultiTextureBlock(event, "level_soulring/frame_0", "levelSoulRingStoneFrame", soulRingFrame, BlockLevelSoulRingStoneFrame.SUBNAMES);
        registerMultiTextureBlock(event, "level_soulring/base_0", "levelSoulRingStoneBase", soulRingBase, BlockLevelSoulRingStoneBase.SUBNAMES);
        registerMultiTextureBlock(event, "level_soulring/core_0", "levelSoulRingStoneCore", levelSoulRingCore, BlockLevelSoulRingStoneCore.SUBNAMES);
        registerMultiTextureBlock(event, "level_soulring/grade_0", "levelSoulRingGradeStoneCore", levelSoulRingGradeCore, BlockLevelSoulRingGradeStoneCore.SUBNAMES);
        event.registerItemBlock(LegendInit.MOD_ID, "toolbench.soul", soulWorkbench);
        // OLD: Item.itemsList[runestoneIron.blockID] = new ItemRunestone(runestoneIron).setUnlocalizedName("runestone");
        event.registerItemBlock(LegendInit.MOD_ID, LegendInit.RESOURCE_PREFIX + "runestones/iron/0", "runestone", runestoneIron);
        Item.itemsList[runestoneIron.blockID] = new ItemRunestone(runestoneIron).setUnlocalizedName("runestone");
    }

    private static void registerBlock(ItemRegistryEvent event, String texture, String name, Block block) {
        event.registerItemBlock(LegendInit.MOD_ID, LegendInit.RESOURCE_PREFIX + texture, name, block);
        block.setUnlocalizedName(name);
    }

    private static void registerMultiTextureBlock(ItemRegistryEvent event, String texture, String name, Block block, String[] subnames) {
        registerBlock(event, texture, name, block);
        net.minecraft.Item.itemsList[block.blockID] = new net.minecraft.ItemMultiTextureTile(block, subnames)
                .setUnlocalizedName(name);
    }
}
