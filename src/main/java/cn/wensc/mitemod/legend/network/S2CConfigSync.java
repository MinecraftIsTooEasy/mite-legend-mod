package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.config.LegendConfig;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;

/** 照搬 OLD PacketConfigSync：服务端配置单向同步到客户端。 */
public class S2CConfigSync implements Packet {
    private int difficulty;
    private boolean showMobSoulRings;

    public S2CConfigSync() {
        this.difficulty = LegendConfig.difficulty();
        this.showMobSoulRings = LegendConfig.showMobSoulRings();
    }

    public S2CConfigSync(PacketByteBuf buf) {
        this.difficulty = buf.readInt();
        this.showMobSoulRings = buf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeInt(difficulty);
        buf.writeBoolean(showMobSoulRings);
    }

    @Override
    public void apply(EntityPlayer player) {
        LegendConfig.setDifficulty(difficulty);
        LegendConfig.setShowMobSoulRings(showMobSoulRings);
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.CONFIG_SYNC;
    }
}
