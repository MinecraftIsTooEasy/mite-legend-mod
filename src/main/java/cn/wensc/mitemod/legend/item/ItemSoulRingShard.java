package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import cn.wensc.mitemod.legend.soul.EnumSoulRing;
import net.minecraft.CreativeTabs;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.Material;
import net.minecraft.Slot;
import net.minecraft.Translator;

import java.util.List;

public class ItemSoulRingShard extends Item{
    public static Icon slot_icon [] = new Icon[EnumSoulRing.values().length];

    public ItemSoulRingShard(int par1) {
        super(par1, LegendInit.RESOURCE_PREFIX + "soulRing/soul_ring_shard_", EnumSoulRing.values().length);
        this.setMaterial(LegendMaterials.SOUL);
        this.setUnlocalizedName("soul_ring_shard");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setCraftingDifficultyAsComponent(25.0F);
    }

    public Icon getIconFromSubtype(int par1)
    {
        int var2 = MathHelper.clamp_int(par1, 0, EnumSoulRing.values().length);
        return slot_icon[var2];
    }

    @Override
    public void registerIcons(IconRegister par1IconRegister) {
        super.registerIcons(par1IconRegister);
        for (int i = 0; i < EnumSoulRing.values().length; i++) {
            slot_icon[i] = par1IconRegister.registerIcon(LegendInit.RESOURCE_PREFIX + "soulRing/soul_ring_shard_" + i);
        }
    }

    /**
     * returns a list of items with the same ID, but different meta (eg: dye returns 16 items)
     */
    public void getSubItems(int par1, CreativeTabs par2CreativeTabs, List par3List)
    {
        for (int var4 = 0; var4 < this.getNumSubtypes() ; ++var4)
        {
            par3List.add(new ItemStack(par1, 1, var4));
        }
    }

    public String getUnlocalizedName(ItemStack par1ItemStack)
    {
        if (par1ItemStack == null)
        {
            return super.getUnlocalizedName();
        }
        else
        {
            int var2 = MathHelper.clamp_int(par1ItemStack.getItemSubtype(), 0, this.getNumSubtypes());
            return super.getUnlocalizedName() + "." + var2;
        }
    }

    public void addInformation(ItemStack item_stack, EntityPlayer player, List info, boolean extended_info, Slot slot)
    {
        info.add(EnumChatFormatting.LIGHT_GRAY + Translator.getFormatted("item.tooltip.soul_ring_shard"));
    }
}
