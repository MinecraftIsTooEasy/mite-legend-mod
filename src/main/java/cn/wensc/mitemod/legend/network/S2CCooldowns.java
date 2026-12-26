package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;

/** 仅发给本人。保命符单独倒计时时不重复发送整段魂技状态。 */
public record S2CCooldowns(int pillSeconds, String skills) implements Packet {
    public S2CCooldowns(PacketByteBuf buf) {
        this(buf.readInt(), buf.readBoolean() ? buf.readString() : null);
    }

    @Override public void write(PacketByteBuf buf) {
        buf.writeInt(pillSeconds);
        buf.writeBoolean(skills != null);
        if (skills != null) buf.writeString(skills);
    }

    @Override public void apply(EntityPlayer player) {
        ILegendPlayer legend = (ILegendPlayer) player;
        legend.setPillCooldownTime(pillSeconds);
        if (skills != null) legend.setLegendSkillState(skills);
    }

    @Override public ResourceLocation getChannel() { return LegendNetwork.COOLDOWNS; }
}
