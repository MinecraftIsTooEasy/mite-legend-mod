package cn.wensc.mitemod.legend.register;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.item.ItemBagua;
import cn.wensc.mitemod.legend.item.ItemBaguaBox;
import cn.wensc.mitemod.legend.item.ItemBurnSoulCore;
import cn.wensc.mitemod.legend.item.ItemChalcedony;
import cn.wensc.mitemod.legend.item.ItemCommonSoulIngot;
import cn.wensc.mitemod.legend.item.ItemForgedSoulIngot;
import cn.wensc.mitemod.legend.item.ItemGem;
import cn.wensc.mitemod.legend.item.ItemRing;
import cn.wensc.mitemod.legend.item.ItemGemBox;
import cn.wensc.mitemod.legend.item.ItemSoulCore;
import cn.wensc.mitemod.legend.item.ItemSoulNugget;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.item.ItemSoulRingShard;
import cn.wensc.mitemod.legend.item.ItemSoulSkillIcon;
import cn.wensc.mitemod.legend.item.ItemSoulSkillBox;
import moddedmite.rustedironcore.api.event.events.CraftingRecipeRegisterEvent;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class LegendItems {
    public static final ItemSoulRingShard soulRingShard = new ItemSoulRingShard(IdUtil.getNextItemID());
    public static final ItemSoulRing soulRing = new ItemSoulRing(IdUtil.getNextItemID());
    public static final ItemSoulSkillBox soulSkillBox = new ItemSoulSkillBox(IdUtil.getNextItemID());
    public static final Material[] BAGUA_MATERIALS = {
            Material.copper, Material.gold, Material.iron, Material.ancient_metal,
            Material.mithril, Material.adamantium, LegendMaterials.SOUL
    };
    public static final String[] BAGUA_TEXTURE_SUFFIX = {"copper", "gold", "iron", "ancient", "mithril", "adamantium", "soul"};
    public static final ItemBagua[] BAGUA = new ItemBagua[7];
    public static final ItemBaguaBox baguaBox = new ItemBaguaBox(IdUtil.getNextItemID());
    public static final ItemGemBox gemBox = new ItemGemBox(IdUtil.getNextItemID());
    public static final ItemGem gem = new ItemGem(IdUtil.getNextItemID());
    public static final ItemChalcedony chalcedony = new ItemChalcedony(IdUtil.getNextItemID());
    public static final ItemSoulCore soulCore = new ItemSoulCore(IdUtil.getNextItemID());
    public static final ItemBurnSoulCore burnSoulCore = new ItemBurnSoulCore(IdUtil.getNextItemID());
    public static final ItemCommonSoulIngot commonSoulIngot = new ItemCommonSoulIngot(IdUtil.getNextItemID());
    public static final ItemForgedSoulIngot soulIngot = new ItemForgedSoulIngot(IdUtil.getNextItemID());
    public static final ItemSoulNugget soulNugget = new ItemSoulNugget(IdUtil.getNextItemID());
    public static final ItemRing ring = new ItemRing(IdUtil.getNextItemID());
    public static final ItemSoulSkillIcon soulSkillIcon = new ItemSoulSkillIcon(IdUtil.getNextItemID());

    static {
        for (int i = 0; i < BAGUA.length; i++) {
            BAGUA[i] = new ItemBagua(IdUtil.getNextItemID(), BAGUA_MATERIALS[i], i, "bagua_" + BAGUA_TEXTURE_SUFFIX[i]);
        }
    }

    public static void registerItems(ItemRegistryEvent event) {
        register(event, "soulRing/soul_ring_shard_0", "soul_ring_shard", soulRingShard);
        register(event, "soulRing/soul_ring_0", "soul_ring", soulRing);
        register(event, "soul_skill_box_0", "soul_skill_box", soulSkillBox);
        for (int i = 0; i < BAGUA.length; i++) {
            register(event, "bagua/bagua_" + BAGUA_TEXTURE_SUFFIX[i] + "_pos1", "itemBagua" + (i + 1), BAGUA[i]);
        }
        register(event, "bagua/bagua_box_level1", "bagua_box", baguaBox);
        register(event, "gem_box", "gem_box", gemBox);
        register(event, "gem/EquipGem_1Phase_White", "gem_1Phase", gem);
        register(event, "item_chalcedony", "item_chalcedony", chalcedony);
        register(event, "soul_core", "soul_core", soulCore);
        register(event, "burn_soul_core", "burn_soul_core", burnSoulCore);
        register(event, "ingots/common_soul", "ingotCommonSoul", commonSoulIngot);
        register(event, "ingots/soul", "ingotSoul", soulIngot);
        register(event, "nuggets/soul", "soulNugget", soulNugget);
        register(event, "ring", "ring", ring);
        register(event, "soulRing/soul_ring_0", "soul_skill_icon", soulSkillIcon);
    }

    private static void register(ItemRegistryEvent event, String texture, String name, Item item) {
        event.register(LegendInit.MOD_ID, LegendInit.RESOURCE_PREFIX + texture, name, item);
        item.setUnlocalizedName(name);
    }

    private static void registerAltarSet(CraftingRecipeRegisterEvent event, int meta, Block metalBlock, Item ingot) {
        event.registerShapedRecipe(new ItemStack(LegendBlocks.soulRingFrame, 1, meta), true,
                new Object[]{"***", "*#*", "***", '#', metalBlock, '*', Block.obsidian});
        event.registerShapedRecipe(new ItemStack(LegendBlocks.soulRingBase, 1, meta), true,
                new Object[]{" # ", "***", '#', metalBlock, '*', Block.obsidian});
        event.registerShapelessRecipe(new ItemStack(LegendBlocks.levelSoulRingCore, 1, meta), true,
                new Object[]{soulCore, ingot, Block.obsidian});
        event.registerShapelessRecipe(new ItemStack(LegendBlocks.levelSoulRingGradeCore, 1, meta), true,
                new Object[]{soulCore, ingot, Block.obsidianSingleSlab});
    }

    public static void registerRecipes(CraftingRecipeRegisterEvent event) {
        event.registerShapelessRecipe(new ItemStack(soulIngot), true,
                new Object[]{burnSoulCore, commonSoulIngot});
        event.registerShapelessRecipe(new ItemStack(soulNugget, 9), true, new Object[]{soulIngot});
        event.registerShapelessRecipe(new ItemStack(soulIngot), true,
                new Object[]{soulNugget, soulNugget, soulNugget, soulNugget, soulNugget, soulNugget, soulNugget, soulNugget, soulNugget});
        event.registerShapelessRecipe(new ItemStack(soulIngot, 9), true, new Object[]{LegendBlocks.blockSoul});

        for (int tier = 0; tier < 8; tier++) {
            ItemStack shard = new ItemStack(soulRingShard, 1, tier);
            event.registerShapelessRecipe(new ItemStack(soulRing, 1, tier), true,
                    new Object[]{shard, shard.copy(), shard.copy(), shard.copy()});
            event.registerShapelessRecipe(new ItemStack(soulSkillBox, 1, tier), true,
                    new Object[]{soulCore, new ItemStack(soulRing, 1, tier)}).difficulty(25);
        }

        // 照搬 OLD RecipesMITE L109-119（Block.wood 全 meta，9 条配方）
        for (int meta = 0; meta < Block.wood.getNumSubBlocks(); meta++) {
            ItemStack plank = new ItemStack(Block.wood, 1, meta);
            event.registerShapelessRecipe(new ItemStack(gemBox, 1), true, new Object[]{plank, Item.ingotCopper});
            event.registerShapelessRecipe(new ItemStack(gemBox, 1), true, new Object[]{plank, Item.ingotSilver});
            event.registerShapelessRecipe(new ItemStack(gemBox, 1), true, new Object[]{plank, Item.ingotGold});
            event.registerShapelessRecipe(new ItemStack(gemBox, 2), true, new Object[]{plank, Item.ingotIron});
            event.registerShapelessRecipe(new ItemStack(gemBox, 4), true, new Object[]{plank, Item.ingotAncientMetal});
            event.registerShapelessRecipe(new ItemStack(gemBox, 6), true, new Object[]{plank, Item.ingotMithril});
            event.registerShapelessRecipe(new ItemStack(gemBox, 8), true, new Object[]{plank, Item.ingotAdamantium});
            event.registerShapelessRecipe(new ItemStack(gemBox, 10), true, new Object[]{plank, commonSoulIngot});
            event.registerShapelessRecipe(new ItemStack(gemBox, 20), true, new Object[]{plank, soulIngot});
        }
        // OLD 还有 Block.wood1 的同样 9 条（L121-130），但 NEW 环境无 Block.wood1（MITE 魔改类），无法照搬

        Item[][] baguaIngots = {
                {Item.ingotCopper, Item.ingotSilver},
                {Item.ingotGold},
                {Item.ingotIron},
                {Item.ingotAncientMetal},
                {Item.ingotMithril},
                {Item.ingotAdamantium},
                {soulIngot}
        };
        for (int level = 0; level < baguaIngots.length; level++) {
            for (Item ingot : baguaIngots[level]) {
                event.registerShapelessRecipe(new ItemStack(baguaBox, 1, level), true,
                        new Object[]{new ItemStack(ingot), new ItemStack(chalcedony)}).difficulty(25);
            }
            for (int property = 0; property < 8; property++) {
                ItemStack bagua = new ItemStack(BAGUA[level], 1, property);
                event.registerShapelessRecipe(bagua, true, new Object[]{bagua.copy(), bagua.copy()});
                event.registerShapelessRecipe(new ItemStack(baguaBox, 1, level), true,
                        new Object[]{new ItemStack(baguaIngots[level][0]), bagua.copy()}).difficulty(25);
            }
        }

        // 照搬 OLD CraftingManager L170-204
        // meta0(1阶)=银/铜两种变体，meta1=金,2=铁,3=远古,4=秘银,5=艾德曼,6(7阶)=锻魂
        Block[] metalBlocks = {null, Block.blockGold, Block.blockIron, Block.blockAncientMetal,
                Block.blockMithril, Block.blockAdamantium, LegendBlocks.blockSoul};
        Item[] coreIngots = {null, Item.ingotGold, Item.ingotIron, Item.ingotAncientMetal,
                Item.ingotMithril, Item.ingotAdamantium, soulIngot};

        // meta0 银变体
        registerAltarSet(event, 0, Block.blockSilver, Item.ingotSilver);
        // meta0 铜变体
        registerAltarSet(event, 0, Block.blockCopper, Item.ingotCopper);
        for (int meta = 1; meta < 7; meta++) {
            registerAltarSet(event, meta, metalBlocks[meta], coreIngots[meta]);
        }
    }
}
