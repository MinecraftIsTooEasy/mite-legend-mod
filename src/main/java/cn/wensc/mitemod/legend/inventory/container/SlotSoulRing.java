package cn.wensc.mitemod.legend.inventory.container;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.soul.EnumSoulRing;
import cn.wensc.mitemod.legend.soul.SoulRingSkillManager;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;

public class SlotSoulRing extends Slot {
    private final EntityPlayer player;
    private final int inventorySlot;

    public SlotSoulRing(IInventory inventory, EntityPlayer entityPlayer, int slot_index, int display_x, int display_y) {
        super(inventory, slot_index, display_x, display_y);
        this.player = entityPlayer;
        this.inventorySlot = slot_index;
    }

    public int getSlotStackLimit() { return 1; }

    @Override
    public boolean isItemValid(ItemStack par1ItemStack) {
        if (par1ItemStack == null || !(par1ItemStack.getItem() instanceof ItemSoulRing)) return false;
        int subtype = par1ItemStack.getItemSubtype();
        if (subtype < 0 || subtype >= EnumSoulRing.values().length) return false;
        EnumSoulRing ring = EnumSoulRing.values()[subtype];
        ILegendPlayer legend = (ILegendPlayer) this.player;
        if (ring.ordinal() > legend.getLegendSoulGrade()) return false;
        int order = this.inventorySlot - SoulRingSkillManager.SOUL_RING_SLOT_START;
        if (order < 0 || order >= legend.getLegendStage()) return false;
        int skillId = readRingSkillId(par1ItemStack);
        if (skillId >= 0) {
            for (int i = 0; i < SoulRingSkillManager.SOUL_RING_SLOT_COUNT; i++) {
                int invSlot = SoulRingSkillManager.SOUL_RING_SLOT_START + i;
                if (invSlot == this.inventorySlot) continue;
                ItemStack s = this.inventory.getStackInSlot(invSlot);
                if (s != null && s.getItem() instanceof ItemSoulRing) {
                    if (readRingSkillId(s) == skillId) return false;
                }
            }
        }
        return true;
    }

    public boolean isUnlocked() {
        int order = this.inventorySlot - SoulRingSkillManager.SOUL_RING_SLOT_START;
        return order >= 0 && order < ((ILegendPlayer) this.player).getLegendStage();
    }

    private static int readRingSkillId(ItemStack stack) {
        if (stack == null) return -1;
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey("RingSkillId") ? tag.getInteger("RingSkillId") : -1;
    }

    @Override
    public void onSlotChanged() {
        super.onSlotChanged();
        if (this.player != null) ((ILegendPlayer) this.player).rebuildLegendSoulRings();
    }
}
