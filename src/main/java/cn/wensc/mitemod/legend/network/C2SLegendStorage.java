package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.inventory.LegendStorage;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;

public class C2SLegendStorage implements Packet {
    private int slot;
    private ItemStack stack;

    public C2SLegendStorage() {}

    public C2SLegendStorage(int slot, ItemStack stack) {
        this.slot = slot;
        this.stack = stack == null ? null : stack.copy();
    }

    public C2SLegendStorage(PacketByteBuf buf) {
        this.slot = buf.readByte() & 255;
        this.stack = buf.readBoolean() ? buf.readItemStack() : null;
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeByte(slot);
        buf.writeBoolean(stack != null);
        if (stack != null) buf.writeItemStack(stack);
    }

    @Override
    public void apply(EntityPlayer player) {
        if (slot < 0 || slot >= LegendStorage.SIZE) return;
        if (!(player instanceof ILegendPlayer)) return;
        LegendStorage storage = ((ILegendPlayer) player).getLegendStorage();
        storage.setInventorySlotContents(slot, stack);
        storage.markDirty();
        LegendNetwork.sendToAllPlayers(new S2CLegendStorage(player));
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.STORAGE_CHANGE;
    }
}
