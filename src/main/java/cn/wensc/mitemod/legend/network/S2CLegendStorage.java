package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.inventory.LegendStorage;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;

public class S2CLegendStorage implements Packet {
    private String playerName;
    private ItemStack[] stacks = new ItemStack[LegendStorage.SIZE];

    public S2CLegendStorage() {}

    public S2CLegendStorage(EntityPlayer player) {
        this.playerName = player.getCommandSenderName();
        LegendStorage storage = ((ILegendPlayer) player).getLegendStorage();
        for (int i = 0; i < LegendStorage.SIZE; i++) {
            ItemStack stack = storage.getStackInSlot(i);
            this.stacks[i] = stack == null ? null : stack.copy();
        }
    }

    public S2CLegendStorage(PacketByteBuf buf) {
        this.playerName = buf.readString();
        for (int i = 0; i < LegendStorage.SIZE; i++) {
            this.stacks[i] = buf.readBoolean() ? buf.readItemStack() : null;
        }
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeString(playerName);
        for (int i = 0; i < LegendStorage.SIZE; i++) {
            buf.writeBoolean(stacks[i] != null);
            if (stacks[i] != null) buf.writeItemStack(stacks[i]);
        }
    }

    @Override
    public void apply(EntityPlayer player) {
        // 只应用给包的目标玩家本人，不依赖 getEntityByID（登录瞬间客户端可能还没有该实体）
        if (playerName == null || !playerName.equals(player.getCommandSenderName())) return;
        if (!(player instanceof ILegendPlayer)) return;
        ((ILegendPlayer) player).getLegendStorage().setStacks(stacks);
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.STORAGE_SYNC;
    }
}
