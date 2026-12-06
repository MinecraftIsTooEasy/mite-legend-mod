package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.sound.LegendSounds;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;

public class ItemGemBox extends Item {
    public static ItemGemBox INSTANCE;

    public ItemGemBox(int id) {
        super(id, Material.iron, LegendInit.RESOURCE_PREFIX + "gem_box");
        INSTANCE = this;
        this.setMaxStackSize(64);
        this.setUnlocalizedName("gem_box");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
    }

    // 照搬 OLD ItemGemBox L23-43
    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTicks, boolean ctrl) {
        if (player.onServer()) {
            player.causeBreakingItemEffect(this, player.inventory.currentItem);
            LegendSounds.GEMBOX_OPEN.play(player.worldObj, player.posX, player.posY, player.posZ,
                    0.8F, 0.8F + player.worldObj.rand.nextFloat() * 0.4F);
            ItemStack current = player.getHeldItemStack();
            if (current == null) return true;
            if (ctrl) {
                player.setHeldItemStack(null);
                for (int i = 0; i < current.stackSize; i++) {
                    player.inventory.addItemStackToInventoryOrDropIt(
                            new ItemStack(LegendItems.gem, 1, player.worldObj.rand.nextInt(ItemGem.gemTypes.length)));
                }
            } else {
                player.convertOneOfHeldItem(null);
                player.inventory.addItemStackToInventoryOrDropIt(
                        new ItemStack(LegendItems.gem, 1, player.worldObj.rand.nextInt(ItemGem.gemTypes.length)));
            }
        } else {
            player.bobItem();
        }
        return true;
    }
}
