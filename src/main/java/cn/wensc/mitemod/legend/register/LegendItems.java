package cn.wensc.mitemod.legend.register;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.compat.LegendITEIntegration;
import cn.wensc.mitemod.legend.item.ItemAlchemyPill;
import cn.wensc.mitemod.legend.item.ItemBagua;
import cn.wensc.mitemod.legend.item.ItemBaguaBox;
import cn.wensc.mitemod.legend.item.ItemBootsLuminite;
import cn.wensc.mitemod.legend.item.ItemBurnSoulCore;
import cn.wensc.mitemod.legend.item.ItemChalcedony;
import cn.wensc.mitemod.legend.item.ItemCommonSoulIngot;
import cn.wensc.mitemod.legend.item.ItemCuirassLuminite;
import cn.wensc.mitemod.legend.item.ItemForgedSoulIngot;
import cn.wensc.mitemod.legend.item.ItemGem;
import cn.wensc.mitemod.legend.item.ItemHelmetLuminite;
import cn.wensc.mitemod.legend.item.ItemLeggingsLuminite;
import cn.wensc.mitemod.legend.item.ItemPickaxePurpleSoul;
import cn.wensc.mitemod.legend.item.ItemPurpleSoulIngot;
import cn.wensc.mitemod.legend.item.ItemPurpleSoulNugget;
import cn.wensc.mitemod.legend.item.ItemSevenStarDragonSword;
import cn.wensc.mitemod.legend.item.ItemRing;
import cn.wensc.mitemod.legend.item.ItemRingBlade;
import cn.wensc.mitemod.legend.item.ItemGemBox;
import cn.wensc.mitemod.legend.item.ItemSoulCore;
import cn.wensc.mitemod.legend.item.ItemSoulNugget;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.item.ItemSoulRingShard;
import cn.wensc.mitemod.legend.item.ItemSoulSkillIcon;
import cn.wensc.mitemod.legend.item.ItemSoulSkillBox;
import cn.wensc.mitemod.legend.recipes.RecipeSoulRingUpgrade;
import cn.wensc.mitemod.legend.recipes.RecipeSoulSkillBox;
import moddedmite.rustedironcore.api.event.events.CraftingRecipeRegisterEvent;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Skill;
import net.xiaoyu233.fml.FishModLoader;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class LegendItems {
    private static final int BLACKSMITHING_SKILLSET = skillBit(Skill.BLACKSMITHING);
    private static final int FIGHTING_SKILLSET = skillBit(Skill.FIGHTING);

    public static final String[] BAGUA_TEXTURE_SUFFIX = {"copper", "gold", "iron", "ancient", "mithril", "adamantium", "soul"};


    public static final ItemSoulRingShard soulRingShard = new ItemSoulRingShard(IdUtil.getNextItemID());
    public static final ItemSoulRing soulRing = new ItemSoulRing(IdUtil.getNextItemID());
    public static final ItemSoulSkillBox soulSkillBox = new ItemSoulSkillBox(IdUtil.getNextItemID());

    public static final ItemBaguaBox baguaBox = new ItemBaguaBox(IdUtil.getNextItemID());
    public static final Material[] BAGUA_MATERIALS = {
            Material.copper, Material.gold, Material.iron, Material.ancient_metal,
            Material.mithril, Material.adamantium, LegendMaterials.SOUL
    };
    public static final ItemBagua[] BAGUA = new ItemBagua[7];
    static {
        for (int i = 0; i < BAGUA.length; i++) {
            BAGUA[i] = new ItemBagua(IdUtil.getNextItemID(), BAGUA_MATERIALS[i], i, "bagua_" + BAGUA_TEXTURE_SUFFIX[i]);
        }
    }

    public static final ItemGemBox gemBox = new ItemGemBox(IdUtil.getNextItemID());
    public static final ItemGem gem = new ItemGem(IdUtil.getNextItemID());
    public static final ItemAlchemyPill alchemyPill = new ItemAlchemyPill(IdUtil.getNextItemID());
    public static final ItemChalcedony chalcedony = new ItemChalcedony(IdUtil.getNextItemID());
    public static final ItemSoulCore soulCore = new ItemSoulCore(IdUtil.getNextItemID());
    public static final ItemBurnSoulCore burnSoulCore = new ItemBurnSoulCore(IdUtil.getNextItemID());
    public static final ItemCommonSoulIngot commonSoulIngot = new ItemCommonSoulIngot(IdUtil.getNextItemID());
    public static final ItemForgedSoulIngot soulIngot = new ItemForgedSoulIngot(IdUtil.getNextItemID());
    public static final ItemSoulNugget soulNugget = new ItemSoulNugget(IdUtil.getNextItemID());

    public static final ItemRing ring = new ItemRing(IdUtil.getNextItemID());
    public static final ItemSoulSkillIcon soulSkillIcon = new ItemSoulSkillIcon(IdUtil.getNextItemID());
    public static final Material[] RING_BLADE_MATERIALS = {
            Material.iron, Material.copper, Material.silver, Material.gold,
            Material.mithril, Material.adamantium, Material.ancient_metal, LegendMaterials.SOUL
    };
    public static final ItemRingBlade[] RING_BLADES = new ItemRingBlade[RING_BLADE_MATERIALS.length];
    static {
        for (int i = 0; i < BAGUA.length; i++) {
            BAGUA[i] = new ItemBagua(IdUtil.getNextItemID(), BAGUA_MATERIALS[i], i, "bagua_" + BAGUA_TEXTURE_SUFFIX[i]);
        }
        for (int i = 0; i < RING_BLADES.length; i++) {
            RING_BLADES[i] = new ItemRingBlade(IdUtil.getNextItemID(), RING_BLADE_MATERIALS[i], i);
        }
    }

    public static final ItemPurpleSoulIngot ingotPurpleSoul = new ItemPurpleSoulIngot(IdUtil.getNextItemID());
    public static final ItemPurpleSoulNugget purpleSoulNugget = new ItemPurpleSoulNugget(IdUtil.getNextItemID());
    public static final ItemSevenStarDragonSword swordSevenStarDragon = new ItemSevenStarDragonSword(IdUtil.getNextItemID());
    public static final ItemPickaxePurpleSoul pickaxePurpleSoul = new ItemPickaxePurpleSoul(IdUtil.getNextItemID(), LegendMaterials.PURPLE_SOUL);
    public static final ItemHelmetLuminite helmetPurpleSoul = new ItemHelmetLuminite(IdUtil.getNextItemID(), LegendMaterials.PURPLE_SOUL, false);
    public static final ItemCuirassLuminite platePurpleSoul = new ItemCuirassLuminite(IdUtil.getNextItemID(), LegendMaterials.PURPLE_SOUL, false);
    public static final ItemLeggingsLuminite legsPurpleSoul = new ItemLeggingsLuminite(IdUtil.getNextItemID(), LegendMaterials.PURPLE_SOUL, false);
    public static final ItemBootsLuminite bootsPurpleSoul = new ItemBootsLuminite(IdUtil.getNextItemID(), LegendMaterials.PURPLE_SOUL, false);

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
        register(event, "alchemy_pill", "alchemy_pill", alchemyPill);
        register(event, "item_chalcedony", "item_chalcedony", chalcedony);
        register(event, "soul_core", "soul_core", soulCore);
        register(event, "burn_soul_core", "burn_soul_core", burnSoulCore);
        register(event, "ingots/common_soul", "ingotCommonSoul", commonSoulIngot);
        register(event, "ingots/soul", "ingotSoul", soulIngot);
        register(event, "nuggets/soul", "soulNugget", soulNugget);
        register(event, "ingots/purple_soul", "ingot_purple_soul", ingotPurpleSoul);
        register(event, "nuggets/purple_soul", "purple_soul_nugget", purpleSoulNugget);
        register(event, "seven_star_dragon_sword", "seven_star_dragon_sword", swordSevenStarDragon);
        register(event, "purple_soul_helmet", "helmet_purple_soul", helmetPurpleSoul);
        register(event, "purple_soul_chestplate", "plate_purple_soul", platePurpleSoul);
        register(event, "purple_soul_leggings", "legs_purple_soul", legsPurpleSoul);
        register(event, "purple_soul_boots", "boots_purple_soul", bootsPurpleSoul);
        register(event, "purple_soul_pickaxe", "pickaxe_purple_soul", pickaxePurpleSoul);
        register(event, "ring", "ring", ring);
        register(event, "soulRing/soul_ring_0", "soul_skill_icon", soulSkillIcon);
        for (int i = 0; i < RING_BLADES.length; i++) {
            String metal = ItemRingBlade.METAL_NAMES[i];
            register(event, "ring_blade_" + metal, "ring_blade_" + metal, RING_BLADES[i]);
        }
    }

    private static void register(ItemRegistryEvent event, String texture, String name, Item item) {
        event.register(LegendInit.MOD_ID, LegendInit.RESOURCE_PREFIX + texture, name, item);
        item.setUnlocalizedName(name);
    }

    private static int skillBit(Skill skill) {
        for (int i = 0; i < Skill.list.length; i++) {
            if (Skill.list[i] == skill) {
                return 1 << i;
            }
        }
        throw new IllegalStateException("Unknown skill: " + skill);
    }

    private static void registerAltarSet(CraftingRecipeRegisterEvent event, int meta, Block metalBlock, Item ingot) {
        event.registerShapedRecipe(new ItemStack(LegendBlocks.soulRingFrame, 1, meta), true,
                new Object[]{"***", "*#*", "***", '#', recipeStack(metalBlock, "altar.metalBlock"), '*', recipeStack(Block.obsidian, "obsidian")});
        event.registerShapedRecipe(new ItemStack(LegendBlocks.soulRingBase, 1, meta), true,
                new Object[]{" # ", "***", '#', recipeStack(metalBlock, "altar.metalBlock"), '*', recipeStack(Block.obsidian, "obsidian")});
        event.registerShapelessRecipe(new ItemStack(LegendBlocks.levelSoulRingCore, 1, meta), true,
                new Object[]{recipeStack(soulCore, "soulCore"), recipeStack(ingot, "altar.ingot"), recipeStack(Block.obsidian, "obsidian")});
        event.registerShapelessRecipe(new ItemStack(LegendBlocks.levelSoulRingGradeCore, 1, meta), true,
                new Object[]{recipeStack(soulCore, "soulCore"), recipeStack(ingot, "altar.ingot"), recipeStack(Block.obsidianSingleSlab, "obsidianSingleSlab")});
    }

    private static ItemStack recipeStack(Object ingredient, String name) {
        if (ingredient instanceof ItemStack) return ((ItemStack) ingredient).copy();
        if (ingredient instanceof Item) return new ItemStack((Item) ingredient);
        if (ingredient instanceof Block) return new ItemStack((Block) ingredient);
        throw new IllegalStateException("Invalid recipe ingredient: " + name
                + " (" + (ingredient == null ? "null" : ingredient.getClass().getName()) + ")");
    }

    public static void registerRecipes(CraftingRecipeRegisterEvent event) {
        // 照搬 OLD RecipesWeapons L39-40 / RecipesArmor / RecipesIngots：紫晶系列
        event.registerShapedRecipe(new ItemStack(swordSevenStarDragon), true,
                new Object[]{"*", "*", "#", '*', recipeStack(ingotPurpleSoul, "ingot_purple_soul"),
                        '#', net.minecraft.Item.netherStar}).skillSet(FIGHTING_SKILLSET);
        event.registerShapedRecipe(new ItemStack(pickaxePurpleSoul), true,
                new Object[]{"***", " # ", " # ", '*', recipeStack(ingotPurpleSoul, "ingot_purple_soul"),
                        '#', net.minecraft.Item.netherStar}).skillSet(FIGHTING_SKILLSET);
        event.registerShapedRecipe(new ItemStack(helmetPurpleSoul), true,
                new Object[]{"XXX", "X X", 'X', recipeStack(ingotPurpleSoul, "ingot_purple_soul")});
        // 照搬 OLD RecipesArmor.addCuirassRecipe / addLeggingsRecipe / addBootsRecipe，无技能限制
        event.registerShapedRecipe(new ItemStack(platePurpleSoul), true,
                new Object[]{"X X", "XXX", "XXX", 'X', recipeStack(ingotPurpleSoul, "ingot_purple_soul")});
        event.registerShapedRecipe(new ItemStack(legsPurpleSoul), true,
                new Object[]{"XXX", "X X", "X X", 'X', recipeStack(ingotPurpleSoul, "ingot_purple_soul")});
        event.registerShapedRecipe(new ItemStack(bootsPurpleSoul), true,
                new Object[]{"X X", "X X", 'X', recipeStack(ingotPurpleSoul, "ingot_purple_soul")});
        event.registerShapelessRecipe(new ItemStack(purpleSoulNugget, 9), true,
                new Object[]{recipeStack(ingotPurpleSoul, "ingot_purple_soul")});
        event.registerShapelessRecipe(new ItemStack(ingotPurpleSoul), true,
                new Object[]{recipeStack(purpleSoulNugget, "purple_soul_nugget"),
                        recipeStack(purpleSoulNugget, "purple_soul_nugget"), recipeStack(purpleSoulNugget, "purple_soul_nugget"),
                        recipeStack(purpleSoulNugget, "purple_soul_nugget"), recipeStack(purpleSoulNugget, "purple_soul_nugget"),
                        recipeStack(purpleSoulNugget, "purple_soul_nugget"), recipeStack(purpleSoulNugget, "purple_soul_nugget"),
                        recipeStack(purpleSoulNugget, "purple_soul_nugget"), recipeStack(purpleSoulNugget, "purple_soul_nugget")});

        LegendITEIntegration.registerPurpleIngotRecipe(event);
        LegendITEIntegration.registerExtremeArmorUpgradeRecipes(event);

        // OLD RecipesMITE:71 铁符文石 = 中心黑曜石 + 上下左右 4 铁粒，技能 MASONRY + FINE_ARTS
        event.registerShapedRecipe(new ItemStack(LegendBlocks.runestoneIron, 1), true,
                new Object[]{" n ", "n#n", " n ", '#', Block.obsidian, 'n', Item.ironNugget})
                .skillSet(skillBit(Skill.MASONRY) + skillBit(Skill.FINE_ARTS));

        event.registerShapelessRecipe(new ItemStack(soulIngot), true,
                new Object[]{recipeStack(burnSoulCore, "burnSoulCore"), recipeStack(commonSoulIngot, "commonSoulIngot")});
        event.registerShapelessRecipe(new ItemStack(soulNugget, 9), true,
                new Object[]{recipeStack(soulIngot, "soulIngot")});
        event.registerShapelessRecipe(new ItemStack(soulIngot), true,
                new Object[]{recipeStack(soulNugget, "soulNugget"), recipeStack(soulNugget, "soulNugget"),
                        recipeStack(soulNugget, "soulNugget"), recipeStack(soulNugget, "soulNugget"),
                        recipeStack(soulNugget, "soulNugget"), recipeStack(soulNugget, "soulNugget"),
                        recipeStack(soulNugget, "soulNugget"), recipeStack(soulNugget, "soulNugget"),
                        recipeStack(soulNugget, "soulNugget")});
        // 照搬 OLD RecipesIngots L28：锻魂块与 9 枚锻魂锭互转，均需铸造技能
        event.registerShapedRecipe(new ItemStack(LegendBlocks.blockSoul), true,
                new Object[]{"###", "###", "###", '#', recipeStack(soulIngot, "soulIngot")})
                .skillSet(BLACKSMITHING_SKILLSET);
        event.registerShapelessRecipe(new ItemStack(soulIngot, 9), true,
                new Object[]{recipeStack(LegendBlocks.blockSoul, "blockSoul")}).skillSet(BLACKSMITHING_SKILLSET);

        // 照搬 OLD RecipesMITE L64：锻魂砧
        event.registerShapedRecipe(new ItemStack(LegendBlocks.anvilSoul), true,
                new Object[]{"III", " i ", "iii", 'I', recipeStack(LegendBlocks.blockSoul, "blockSoul"),
                        'i', recipeStack(soulIngot, "soulIngot")})
                .skillSet(BLACKSMITHING_SKILLSET);

        // 参考 MITE-ITE 振金工作台：锻魂工作台使用独立 blockID，不占用原版 workbench metadata
        for (int meta = 0; meta < Block.planks.getNumSubBlocks(); meta++) {
            event.registerShapedRecipe(new ItemStack(LegendBlocks.soulWorkbench), true,
                    new Object[]{"IL", "s#", 'I', recipeStack(soulIngot, "soulIngot"),
                            'L', recipeStack(Item.leather, "leather"),
                            's', recipeStack(Item.stick, "stick"),
                            '#', recipeStack(new ItemStack(Block.planks, 1, meta), "planks")});
        }

        // 照搬 OLD RecipesWeapons L41-48：8 种环刃
        Item[] ringBladeIngots = {
                Item.ingotIron, Item.ingotCopper, Item.ingotSilver, Item.ingotGold,
                Item.ingotMithril, Item.ingotAdamantium, Item.ingotAncientMetal, soulIngot
        };
        Item[] ringBladeCenters = {
                Item.emerald, Item.stick, Item.stick, Item.stick,
                Item.diamond, Item.diamond, Item.diamond, burnSoulCore
        };
        for (int i = 0; i < RING_BLADES.length; i++) {
            event.registerShapedRecipe(new ItemStack(RING_BLADES[i]), true,
                    new Object[]{"###", "#X#", "###",
                            '#', recipeStack(ringBladeIngots[i], "ringBladeIngot." + i),
                            'X', recipeStack(ringBladeCenters[i], "ringBladeCenter." + i)})
                    .skillSet(FIGHTING_SKILLSET);
        }

        for (int tier = 0; tier < 8; tier++) {
            ItemStack shard = new ItemStack(soulRingShard, 1, tier);
            event.registerShapelessRecipe(new ItemStack(soulRing, 1, tier), true,
                    new Object[]{shard, shard.copy(), shard.copy(), shard.copy()}).difficulty(25);
        }
        // 照搬 OLD RecipesMITE L274-278：这两个配方需要读取魂环 NBT，不能用普通 shapeless 配方替代
        event.getVanilla().add(new RecipeSoulRingUpgrade());
        event.getVanilla().add(new RecipeSoulSkillBox());

        // 照搬 OLD RecipesMITE L133-135：两个同阶保命符合成高一阶
        for (int meta = 0; meta < alchemyPill.getNumSubtypes() - 1; meta++) {
            ItemStack pill = new ItemStack(alchemyPill, 1, meta);
            event.registerShapelessRecipe(new ItemStack(alchemyPill, 1, meta + 1), true,
                    new Object[]{pill.copy(), pill.copy()});
        }

        // 照搬 OLD RecipesMITE L109-119（Block.wood 全 meta，9 条配方）
        for (int meta = 0; meta < Block.wood.getNumSubBlocks(); meta++) {
            registerGemBoxRecipes(event, new ItemStack(Block.wood, 1, meta));
        }
        registerExtremeWoodGemBoxRecipes(event);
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
        for (Item ingot : baguaIngots[0]) {
            event.registerShapedRecipe(new ItemStack(baguaBox, 1, ItemBaguaBox.STARTER), true,
                    new Object[]{"###", "#J#", "###", '#', ingot, 'J', chalcedony}).difficulty(25);
        }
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

    private static void registerGemBoxRecipes(CraftingRecipeRegisterEvent event, ItemStack wood) {
        event.registerShapelessRecipe(new ItemStack(gemBox, 1), true, new Object[]{wood, Item.ingotCopper});
        event.registerShapelessRecipe(new ItemStack(gemBox, 1), true, new Object[]{wood, Item.ingotSilver});
        event.registerShapelessRecipe(new ItemStack(gemBox, 1), true, new Object[]{wood, Item.ingotGold});
        event.registerShapelessRecipe(new ItemStack(gemBox, 2), true, new Object[]{wood, Item.ingotIron});
        event.registerShapelessRecipe(new ItemStack(gemBox, 4), true, new Object[]{wood, Item.ingotAncientMetal});
        event.registerShapelessRecipe(new ItemStack(gemBox, 6), true, new Object[]{wood, Item.ingotMithril});
        event.registerShapelessRecipe(new ItemStack(gemBox, 8), true, new Object[]{wood, Item.ingotAdamantium});
        event.registerShapelessRecipe(new ItemStack(gemBox, 10), true, new Object[]{wood, commonSoulIngot});
        event.registerShapelessRecipe(new ItemStack(gemBox, 20), true, new Object[]{wood, soulIngot});
    }

    /** Extreme 新增的枫木/樱花木原木（woodEX）也能像原版木头一样制作宝石箱。 */
    private static void registerExtremeWoodGemBoxRecipes(CraftingRecipeRegisterEvent event) {
        if (!FishModLoader.hasMod("extreme")) return;
        try {
            Class<?> blocks = Class.forName("cn.wensc.mitemod.extreme.register.EXBlocksRegistryInit");
            Block extremeWood = (Block) blocks.getField("woodEX").get(null);
            for (int meta = 0; meta < extremeWood.getNumSubBlocks(); meta++) {
                registerGemBoxRecipes(event, new ItemStack(extremeWood, 1, meta));
            }
        } catch (ReflectiveOperationException e) {
            System.err.println("[MITE Legend] Failed to register Extreme wood gem box recipes: " + e);
        }
    }
}
