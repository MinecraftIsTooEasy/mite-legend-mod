package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.LegendInit;
import moddedmite.rustedironcore.network.Network;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketReader;
import net.minecraft.ResourceLocation;

public class LegendNetwork {
    public static final ResourceLocation CLIENT_SIGNAL = new ResourceLocation(LegendInit.MOD_ID, "client_signal");
    public static final ResourceLocation ATTRIBUTES = new ResourceLocation(LegendInit.MOD_ID, "attributes");
    public static final ResourceLocation STORAGE_SYNC = new ResourceLocation(LegendInit.MOD_ID, "storage_sync");
    public static final ResourceLocation STORAGE_CHANGE = new ResourceLocation(LegendInit.MOD_ID, "storage_change");
    public static final ResourceLocation DAMAGE_MONITOR = new ResourceLocation(LegendInit.MOD_ID, "damage_monitor");

    public static void init() {
        PacketReader.registerClientPacketReader(ATTRIBUTES, S2CAttributes::new);
        PacketReader.registerServerPacketReader(CLIENT_SIGNAL, C2SLegendSignal::new);
        PacketReader.registerClientPacketReader(STORAGE_SYNC, S2CLegendStorage::new);
        PacketReader.registerServerPacketReader(STORAGE_CHANGE, C2SLegendStorage::new);
        PacketReader.registerClientPacketReader(DAMAGE_MONITOR, PacketDamageMonitor::new);
    }

    public static void sendToServer(Packet packet) {
        Network.sendToServer(packet);
    }

    public static void sendToAllPlayers(Packet packet) {
        Network.sendToAllPlayers(packet);
    }
}
