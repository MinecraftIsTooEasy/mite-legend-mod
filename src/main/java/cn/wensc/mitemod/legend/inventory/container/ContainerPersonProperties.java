package cn.wensc.mitemod.legend.inventory.container;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.inventory.LegendStorage;
import cn.wensc.mitemod.legend.soul.SoulRingSkillManager;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public class ContainerPersonProperties extends Container {
    public static final int CUSTOM_SLOT_END = LegendStorage.SIZE - 1;

    private static final int[] BAGUA_X = {26, 44, 44, 44, 26, 8, 8, 8, 26};
    private static final int[] BAGUA_Y = {17, 17, 35, 53, 53, 53, 35, 17, 35};

    public ContainerPersonProperties(EntityPlayer player) {
        super(player);
        LegendStorage properties = ((ILegendPlayer) player).getLegendProperties();

        for (int i = 0; i < 9; i++) {
            addSlotToContainer(new SlotLegend(properties, i, BAGUA_X[i], BAGUA_Y[i],
                    i == 8 ? SlotLegend.TYPE_DISABLED : SlotLegend.TYPE_BAGUA, i));
        }
        addSlotToContainer(new SlotAlchemyPill(properties, player, LegendStorage.PILL_SLOT, 63, 17));
        addSlotToContainer(new SlotPropertiesRing(properties, player, 10, 63, 35));
        for (int i = 0; i < SoulRingSkillManager.SOUL_RING_SLOT_COUNT; i++) {
            addSlotToContainer(new SlotSoulRing(properties, player, SoulRingSkillManager.SOUL_RING_SLOT_START + i,
                    8 + i * 18, 87));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, 8 + col * 18, 121 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 179));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack original = slot.getStack();
        ItemStack result = original.copy();

        if (index <= CUSTOM_SLOT_END) {
            if (!mergeItemStack(original, CUSTOM_SLOT_END + 1, CUSTOM_SLOT_END + 37, true)) return null;
        } else if (!mergeItemStack(original, 0, CUSTOM_SLOT_END + 1, false)) {
            return null;
        }

        if (original.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }

        if (original.stackSize != result.stackSize) {
            slot.onPickupFromSlot(player, original);
        }
        return result.stackSize == original.stackSize ? null : result;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        ((ILegendPlayer) player).rebuildLegendSoulRings();
    }
}
