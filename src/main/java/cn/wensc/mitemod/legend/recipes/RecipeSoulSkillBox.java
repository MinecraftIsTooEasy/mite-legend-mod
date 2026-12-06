package cn.wensc.mitemod.legend.recipes;

import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.register.LegendItems;
import net.minecraft.CraftingResult;
import net.minecraft.InventoryCrafting;
import net.minecraft.ItemStack;
import net.minecraft.ShapelessRecipes;
import net.minecraft.World;

import java.util.ArrayList;

/**
 * 魂环 + 魂核合成同年限档的技能书宝箱。
 */
public class RecipeSoulSkillBox extends ShapelessRecipes {
    public RecipeSoulSkillBox() {
        super(new ItemStack(LegendItems.soulSkillBox, 1, 0), new ArrayList<ItemStack>(), false);
        this.setDifficulty(25.0F);
    }

    /**
     * RecipeHelper 在构造时会读取 components 计算合成难度；这里给出参与合成的魂环与魂核作为占位。
     */
    @Override
    public ItemStack[] getComponents() {
        return new ItemStack[]{new ItemStack(LegendItems.soulRing, 1, 0), new ItemStack(LegendItems.soulCore)};
    }

    private Integer collectTier(InventoryCrafting inv) {
        ItemStack ring = null;
        ItemStack core = null;
        int nonNull = 0;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null) continue;
            nonNull++;
            if (stack.getItem() instanceof ItemSoulRing) {
                if (ring != null) return null;
                ring = stack;
            } else if (stack.getItem() == LegendItems.soulCore) {
                if (core != null) return null;
                core = stack;
            } else {
                return null;
            }
        }
        if (nonNull != 2 || ring == null || core == null) return null;
        return ring.getItemSubtype();
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return collectTier(inv) != null;
    }

    @Override
    public CraftingResult getCraftingResult(InventoryCrafting inv) {
        Integer tier = collectTier(inv);
        if (tier == null) return null;
        return new CraftingResult(new ItemStack(LegendItems.soulSkillBox, 1, tier),
                getUnmodifiedDifficulty(), getSkillsets(), this);
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }
}
