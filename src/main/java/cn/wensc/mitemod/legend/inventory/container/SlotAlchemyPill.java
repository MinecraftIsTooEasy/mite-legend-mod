package cn.wensc.mitemod.legend.inventory.container;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.item.ItemAlchemyPill;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

/**
 * 照搬 OLD SlotAlchemyPill：仅接受保命符，且冷却未结束时不能放入。
 */
public class SlotAlchemyPill extends Slot {
    private final EntityPlayer player;

    public SlotAlchemyPill(IInventory inventory, EntityPlayer player, int index, int x, int y) {
        super(inventory, index, x, y);
        this.player = player;
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemAlchemyPill
                && ((ILegendPlayer) player).getPillCooldownTime() <= 0;
    }

    @Override
    public net.minecraft.Icon getBackgroundIconIndex() {
        return ItemAlchemyPill.slotIcon;
    }
}
