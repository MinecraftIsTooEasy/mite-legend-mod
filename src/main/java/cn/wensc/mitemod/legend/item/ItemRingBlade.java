package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemSword;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import net.minecraft.Translator;

import java.util.List;

public class ItemRingBlade extends ItemSword {
    public static final String[] METAL_NAMES = {
            "iron", "copper", "silver", "gold", "mithril", "adamantium", "ancient_metal", "soul"
    };

    private final int materialIndex;

    public ItemRingBlade(int id, Material material, int materialIndex) {
        super(id, material);
        this.materialIndex = materialIndex;
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
    }

    public static int getMetalCount() {
        return METAL_NAMES.length;
    }

    public static String getEntityTexturePath(int materialIndex) {
        int index = Math.max(0, Math.min(materialIndex, METAL_NAMES.length - 1));
        return "textures/entity/ring_blade_" + METAL_NAMES[index] + ".png";
    }

    public int getMaterialIndex() {
        return this.materialIndex;
    }

    @Override
    public String getToolType() {
        return "ring_blade";
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extendedInfo, Slot slot) {
        info.add("");
        info.add(EnumChatFormatting.LIGHT_PURPLE + Translator.get("item.tooltip.ring_blade1"));
        info.add(EnumChatFormatting.GRAY + Translator.get("item.tooltip.ring_blade2"));
        info.add(EnumChatFormatting.GRAY + Translator.get("item.tooltip.ring_blade3"));
        super.addInformation(stack, player, info, extendedInfo, slot);
    }
}
