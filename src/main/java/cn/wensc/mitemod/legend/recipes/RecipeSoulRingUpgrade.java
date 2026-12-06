package cn.wensc.mitemod.legend.recipes;

import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.register.LegendItems;
import net.minecraft.CraftingResult;
import net.minecraft.InventoryCrafting;
import net.minecraft.ItemStack;
import net.minecraft.ShapelessRecipes;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 两枚同年限、同技能的魂环合成，产出技能等级 +1 的魂环。
 */
public class RecipeSoulRingUpgrade extends ShapelessRecipes {
    public RecipeSoulRingUpgrade() {
        super(new ItemStack(LegendItems.soulRing, 1, 0), new ArrayList<ItemStack>(), false);
        this.setDifficulty(25.0F);
    }

    /**
     * RecipeHelper 在构造时会读取 components 计算合成难度；这里给出参与合成的魂环作为占位。
     */
    @Override
    public ItemStack[] getComponents() {
        return new ItemStack[]{
                new ItemStack(LegendItems.soulRing, 1, 0),
                new ItemStack(LegendItems.soulRing, 1, 0)
        };
    }

    private ItemStack[] collectRings(InventoryCrafting inv) {
        List<ItemStack> rings = new ArrayList<ItemStack>();
        int nonNull = 0;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null) continue;
            nonNull++;
            if (!(stack.getItem() instanceof ItemSoulRing)) return null;
            rings.add(stack);
        }
        if (nonNull != 2 || rings.size() != 2) return null;

        ItemStack a = rings.get(0);
        ItemStack b = rings.get(1);
        if (a.getItemSubtype() != b.getItemSubtype()) return null;
        int skillA = ItemSoulRing.peekRingSkillId(a);
        int skillB = ItemSoulRing.peekRingSkillId(b);
        if (skillA < 0 || skillB < 0 || skillA != skillB) return null;

        int tier = a.getItemSubtype();
        int maxLevel = ItemSoulRing.maxSkillLevel(tier);
        if (ItemSoulRing.getRingSkillLevel(a) >= maxLevel || ItemSoulRing.getRingSkillLevel(b) >= maxLevel) {
            return null;
        }
        return new ItemStack[]{a, b};
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return collectRings(inv) != null;
    }

    @Override
    public CraftingResult getCraftingResult(InventoryCrafting inv) {
        ItemStack[] rings = collectRings(inv);
        if (rings == null) return null;
        int tier = rings[0].getItemSubtype();
        int newLevel = Math.max(ItemSoulRing.getRingSkillLevel(rings[0]), ItemSoulRing.getRingSkillLevel(rings[1])) + 1;
        if (newLevel > ItemSoulRing.maxSkillLevel(tier)) return null;

        ItemStack result = new ItemStack(LegendItems.soulRing, 1, tier);
        ItemSoulRing.setRingSkillId(result, ItemSoulRing.peekRingSkillId(rings[0]));
        ItemSoulRing.setRingSkillLevel(result, newLevel);
        return new CraftingResult(result, getUnmodifiedDifficulty(), getSkillsets(), this);
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }
}
