package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.api.ILegendGM;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumGameType;
import net.minecraft.Minecraft;
import net.minecraft.ResourceLocation;

/** 对应 OLD PacketUserGm：通过 RIC 通道把 GM 状态同步到客户端。 */
public class S2CGmState implements Packet {
    private boolean isGm;

    public S2CGmState() {
    }

    public S2CGmState(boolean isGm) {
        this.isGm = isGm;
    }

    public S2CGmState(PacketByteBuf buf) {
        this.isGm = buf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeBoolean(this.isGm);
    }

    @Override
    public void apply(EntityPlayer player) {
        if (player != null) {
            ((ILegendGM) (Object) player).setGm(this.isGm);
        }
        // OLD 这里无论 true/false 都设 CREATIVE；改为跟随 GM 状态，撤销时客户端也能回生存。
        Minecraft.getClientPlayerController().setGameType(
                this.isGm ? EnumGameType.CREATIVE : EnumGameType.SURVIVAL);
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.GM_STATE;
    }
}
