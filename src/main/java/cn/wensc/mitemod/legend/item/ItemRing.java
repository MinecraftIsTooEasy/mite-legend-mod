package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.CreativeTabs;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.MathHelper;
import net.minecraft.Slot;
import net.minecraft.Translator;

import java.util.List;

public class ItemRing extends Item{
    public static Icon slot_icon;

    public ItemRing(int par1) {
        super(par1, LegendInit.RESOURCE_PREFIX + "ring", 5);
        this.setMaterial(Material.diamond);
        this.setUnlocalizedName("ring");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setMaxStackSize(1);
    }

    @Override
    public void registerIcons(IconRegister par1IconRegister) {
        super.registerIcons(par1IconRegister);
        slot_icon = par1IconRegister.registerIcon(LegendInit.RESOURCE_PREFIX + "slot_ring");
    }

    public void getSubItems(int par1, CreativeTabs par2CreativeTabs, List par3List) {
        for (int var4 = 0; var4 < this.getNumSubtypes() ; ++var4) {
            par3List.add(new ItemStack(par1, 1, var4));
        }
    }

    public String getUnlocalizedName(ItemStack par1ItemStack) {
        if (par1ItemStack == null) {
            return super.getUnlocalizedName();
        } else {
            int var2 = MathHelper.clamp_int(par1ItemStack.getItemSubtype(), 0, this.getNumSubtypes());
            return super.getUnlocalizedName() + "." + var2;
        }
    }

    public void addInformation(ItemStack item_stack, EntityPlayer player, List info, boolean extended_info, Slot slot) {
        info.add(EnumChatFormatting.LIGHT_GRAY + Translator.getFormatted("item.tooltip.properties_ring", new Object[] {(item_stack.getItemSubtype() + 1) * 5}));
    }
}
