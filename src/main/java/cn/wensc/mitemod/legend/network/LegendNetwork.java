package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.LegendInit;
import moddedmite.rustedironcore.api.gui.WindowType;
import moddedmite.rustedironcore.api.gui.WindowTypes;
import moddedmite.rustedironcore.network.Network;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketReader;
import net.minecraft.ResourceLocation;
import net.minecraft.ServerPlayer;

public class LegendNetwork {

    public static final WindowType PROPERTIES_WINDOW =
            WindowTypes.register(new ResourceLocation(LegendInit.MOD_ID, "properties"));

    public static final ResourceLocation CLIENT_SIGNAL = new ResourceLocation(LegendInit.MOD_ID, "client_signal");
    public static final ResourceLocation ATTRIBUTES = new ResourceLocation(LegendInit.MOD_ID, "attributes");
    public static final ResourceLocation COOLDOWNS = new ResourceLocation(LegendInit.MOD_ID, "cooldowns");
    public static final ResourceLocation STORAGE_SYNC = new ResourceLocation(LegendInit.MOD_ID, "storage_sync");
    public static final ResourceLocation STORAGE_CHANGE = new ResourceLocation(LegendInit.MOD_ID, "storage_change");
    public static final ResourceLocation DAMAGE_MONITOR = new ResourceLocation(LegendInit.MOD_ID, "damage_monitor");
    public static final ResourceLocation CONFIG_SYNC = new ResourceLocation(LegendInit.MOD_ID, "config_sync");
    public static final ResourceLocation GM_STATE = new ResourceLocation(LegendInit.MOD_ID, "gm_state");

    public static void init() {
        PacketReader.registerClientPacketReader(ATTRIBUTES, S2CAttributes::new);
        PacketReader.registerClientPacketReader(COOLDOWNS, S2CCooldowns::new);
        PacketReader.registerServerPacketReader(CLIENT_SIGNAL, C2SLegendSignal::new);
        PacketReader.registerClientPacketReader(STORAGE_SYNC, S2CLegendStorage::new);
        PacketReader.registerServerPacketReader(STORAGE_CHANGE, C2SLegendStorage::new);
        PacketReader.registerClientPacketReader(DAMAGE_MONITOR, PacketDamageMonitor::new);
        PacketReader.registerClientPacketReader(CONFIG_SYNC, S2CConfigSync::new);
        PacketReader.registerClientPacketReader(GM_STATE, S2CGmState::new);
    }

    public static void sendToServer(Packet packet) {
        Network.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, Packet packet) {
        Network.sendToClient(player, packet);
    }
}
