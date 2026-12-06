package cn.wensc.mitemod.legend.inventory;

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;

public class LegendStorage implements IInventory {
    public static final int SIZE = 18;
    public static final int PILL_SLOT = 9;
    /** 玩家 NBT 里的独立键，不使用任何物品栏/护甲槽容器 */
    public static final String NBT_KEY = "MiteLegendStorage";

    private final ItemStack[] stacks = new ItemStack[SIZE];
    private boolean dirty = true;

    public void readFromNBT(NBTTagCompound compound) {
        for (int i = 0; i < SIZE; i++) stacks[i] = null;
        if (compound == null || !compound.hasKey(NBT_KEY)) return;
        NBTTagList list = compound.getTagList(NBT_KEY);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot >= 0 && slot < SIZE) {
                stacks[slot] = ItemStack.loadItemStackFromNBT(entry);
            }
        }
        // 兼容旧存档：源码中 P 界面没有宝石槽，旧存档槽 9 的宝石直接清除，避免占住保命符槽。
        if (stacks[PILL_SLOT] != null
                && "gem_1Phase".equals(stacks[PILL_SLOT].getItem().getUnlocalizedName())) {
            stacks[PILL_SLOT] = null;
        }
        // 读到数据后必须保持 dirty，让服务端在 tick 里把存档状态下发客户端；
        // 否则客户端 storage 永远为空，slotClick 会把属性槽物品判定回背包。
        dirty = true;
    }

    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagCompound target = compound == null ? new NBTTagCompound() : compound;
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = stacks[i];
            if (stack != null) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setByte("Slot", (byte) i);
                stack.writeToNBT(entry);
                list.appendTag(entry);
            }
        }
        target.setTag(NBT_KEY, list);
        dirty = false;
        return target;
    }

    public boolean isDirty() { return dirty; }
    public void markDirty() { dirty = true; }
    public void clearDirty() { dirty = false; }

    public ItemStack[] getStacks() { return stacks; }

    public void setStacks(ItemStack[] incoming) {
        for (int i = 0; i < SIZE; i++) {
            stacks[i] = incoming != null && i < incoming.length ? incoming[i] : null;
        }
        dirty = false;
    }

    @Override public int getSizeInventory() { return SIZE; }
    @Override public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < SIZE ? stacks[slot] : null; }
    @Override public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = getStackInSlot(slot);
        if (stack == null) return null;
        if (stack.stackSize <= amount) {
            stacks[slot] = null;
            dirty = true;
            return stack;
        }
        ItemStack split = stack.splitStack(amount);
        dirty = true;
        return split;
    }
    @Override public ItemStack getStackInSlotOnClosing(int slot) {
        // 不能在容器关闭时取走属性栏物品：这会让物品随游标退回主背包。
        // 属性栏是永久存储，关闭 GUI/退出游戏都不取出。
        return null;
    }
    @Override public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SIZE) return;
        stacks[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
        dirty = true;
    }
    @Override public String getCustomNameOrUnlocalized() { return "mite.legend.storage"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public int getInventoryStackLimit() { return 1; }
    @Override public void onInventoryChanged() { dirty = true; }
    @Override public boolean isUseableByPlayer(EntityPlayer player) { return true; }
    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return true; }
    @Override public void destroyInventory() {
        for (int i = 0; i < SIZE; i++) stacks[i] = null;
        dirty = true;
    }
}
