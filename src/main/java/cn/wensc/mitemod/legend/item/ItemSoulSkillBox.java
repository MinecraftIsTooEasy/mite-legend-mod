package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.soul.EnumSoulRing;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;

import java.util.List;

public class ItemSoulSkillBox extends Item {
    private Icon[] icons = new Icon[8];

    public ItemSoulSkillBox(int id) {
        super(id, LegendInit.RESOURCE_PREFIX + "soul_skill_box", EnumSoulRing.values().length);
        this.setMaterial(Material.iron);
        this.setLowestCraftingDifficultyToProduce(25.0F);
        this.setMaxStackSize(8);
        this.setUnlocalizedName("soul_skill_box");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
    }

    @Override
    public void registerIcons(IconRegister register) {
        icons = new Icon[8];
        for (int i = 0; i < 8; i++) {
            icons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "soul_skill_box_" + i);
        }
    }

    @Override
    public Icon getIconFromSubtype(int meta) {
        return icons[Math.max(0, Math.min(7, meta))];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        if (stack == null) return super.getUnlocalizedName();
        int meta = Math.max(0, Math.min(EnumSoulRing.values().length - 1, stack.getItemSubtype()));
        return super.getUnlocalizedName() + "." + meta;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, net.minecraft.Slot slot) {
        if (extended) {
            info.add(net.minecraft.EnumChatFormatting.LIGHT_PURPLE + net.minecraft.I18n.getString("soul_skill_box.explain"));
        }
        super.addInformation(stack, player, info, extended, slot);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTicks, boolean isRightClick) {
        if (!player.onServer()) return true;
        ItemStack stack = player.getHeldItemStack();
        if (stack == null) return true;
        int tier = stack.getItemSubtype();
        ItemStack ring = new ItemStack(LegendItems.soulRing, 1, Math.max(0, Math.min(7, tier)));
        ItemSoulRing.rollRandomRingSkill(ring);
        stack.stackSize--;
        player.inventory.addItemStackToInventoryOrDropIt(ring);
        return true;
    }

    @Override
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int tier = 0; tier < EnumSoulRing.values().length; tier++) {
            list.add(new ItemStack(this, 1, tier));
        }
    }
}
