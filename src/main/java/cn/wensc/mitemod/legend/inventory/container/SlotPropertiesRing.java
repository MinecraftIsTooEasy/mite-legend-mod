package cn.wensc.mitemod.legend.inventory.container;

import cn.wensc.mitemod.legend.item.ItemRing;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.Icon;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public class SlotPropertiesRing extends Slot {
    public SlotPropertiesRing(IInventory inventory, EntityPlayer entityPlayer, int slot_index, int display_x, int display_y) {
        super(inventory, slot_index, display_x, display_y);
    }

    public int getSlotStackLimit() { return 1; }

    @Override
    public boolean isItemValid(ItemStack par1ItemStack) {
        return par1ItemStack != null && par1ItemStack.getItem() instanceof ItemRing;
    }

    public Icon getBackgroundIconIndex() { return ItemRing.slot_icon; }
}
