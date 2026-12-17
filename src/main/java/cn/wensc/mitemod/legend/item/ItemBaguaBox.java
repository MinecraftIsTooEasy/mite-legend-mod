package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.sound.LegendSounds;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;

import java.util.List;

public class ItemBaguaBox extends Item {
    public static final String[] subItems = new String[] {"level1", "level2", "level3", "level4", "level5", "level6", "level7", "starter"};
    public static final int STARTER = 7;
    private final Icon[] icons = new Icon[subItems.length];

    public ItemBaguaBox(int id) {
        super(id, LegendInit.RESOURCE_PREFIX + "bagua/bagua_box_level1", subItems.length);
        this.setMaterial(Material.iron);
        this.setMaxStackSize(64);
        this.setUnlocalizedName("bagua_box");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        if (stack == null) return super.getUnlocalizedName();
        int meta = Math.max(0, Math.min(subItems.length - 1, stack.getItemSubtype()));
        return super.getUnlocalizedName() + "." + subItems[meta];
    }

    @Override
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int i = 0; i < subItems.length; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    public void registerIcons(IconRegister register) {
        for (int i = 0; i < subItems.length; i++) {
            icons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "bagua/bagua_box_" + subItems[i]);
        }
    }

    @Override
    public Icon getIconFromSubtype(int meta) {
        return icons[Math.max(0, Math.min(icons.length - 1, meta))];
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, net.minecraft.Slot slot) {
        if (extended) {
            info.add("");
            String key = stack.getItemSubtype() == STARTER ? "bagua_box.starter.explain" : "bagua_box.explain";
            info.add(net.minecraft.EnumChatFormatting.LIGHT_PURPLE + net.minecraft.I18n.getString(key));
            info.add(net.minecraft.EnumChatFormatting.LIGHT_PURPLE + net.minecraft.I18n.getString("bagua_box.ctrl.explain"));
        }
        super.addInformation(stack, player, info, extended, slot);
    }

    private void giveBagua(EntityPlayer player, ItemBagua item, int position) {
        ItemStack bagua = new ItemStack(item, 1, position);
        item.initialProperties(bagua);
        player.inventory.addItemStackToInventoryOrDropIt(bagua);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTicks, boolean ctrl) {
        if (player.onServer()) {
            player.causeBreakingItemEffect(this, player.inventory.currentItem);
            LegendSounds.GEMBOX_OPEN.play(player.worldObj, player.posX, player.posY, player.posZ,
                    0.8F, 0.8F + player.worldObj.rand.nextFloat() * 0.4F);
            ItemStack current = player.getHeldItemStack();
            if (current == null) return true;
            int subtype = current.getItemSubtype();
            int count = ctrl ? current.stackSize : 1;
            if (ctrl) {
                player.setHeldItemStack(null);
            } else {
                player.convertOneOfHeldItem(null);
            }
            for (int i = 0; i < count; i++) {
                if (subtype == STARTER) {
                    for (int pos = 0; pos < ItemBagua.subItems.length; pos++) {
                        giveBagua(player, LegendItems.BAGUA[0], pos);
                    }
                } else {
                    int level = Math.max(0, Math.min(LegendItems.BAGUA.length - 1, subtype));
                    giveBagua(player, LegendItems.BAGUA[level], player.worldObj.rand.nextInt(ItemBagua.subItems.length));
                }
            }
        } else {
            player.bobItem();
        }
        return true;
    }
}
