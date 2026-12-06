package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.entity.EntityRingBlade;
import cn.wensc.mitemod.legend.inventory.container.ContainerPersonProperties;
import cn.wensc.mitemod.legend.item.ItemRingBlade;
import moddedmite.rustedironcore.network.Network;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.DamageSource;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.ItemTool;
import net.minecraft.Packet100OpenWindow;
import net.minecraft.ResourceLocation;
import net.minecraft.ServerPlayer;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public class C2SLegendSignal implements Packet {
    public static final int OPEN_PROPERTIES = 0;
    public static final int CAST_SKILL = 1;
    public static final int CYCLE_SKILL = 2;
    public static final int RING_BLADE_THROW = 3;

    private static final Map<EntityPlayer, Long> LAST_RING_BLADE_THROW =
            Collections.synchronizedMap(new WeakHashMap<>());

    private int action;
    private byte dir;

    public C2SLegendSignal(int action) {
        this.action = action;
    }

    public C2SLegendSignal(int action, byte dir) {
        this.action = action;
        this.dir = dir;
    }

    public C2SLegendSignal(PacketByteBuf buf) {
        this.action = buf.readByte() & 255;
        this.dir = buf.readByte();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeByte(action);
        buf.writeByte(dir);
    }

    @Override
    public void apply(EntityPlayer player) {
        if (action == CAST_SKILL) {
            ((ILegendPlayer) player).castLegendSoulSkill();
            return;
        }
        if (action == CYCLE_SKILL) {
            ((ILegendPlayer) player).getSoulRingSkillManager().stepActiveSlot(dir);
            return;
        }
        if (action == RING_BLADE_THROW) {
            if (!(player instanceof ServerPlayer) || player.worldObj == null || player.worldObj.isRemote) return;
            long now = System.currentTimeMillis();
            Long last = LAST_RING_BLADE_THROW.get(player);
            ItemStack held = player.getHeldItemStack();
            if (held != null && held.getItem() instanceof ItemRingBlade && !player.isDead
                    && (last == null || now - last.longValue() >= 2000L)) {
                LAST_RING_BLADE_THROW.put(player, Long.valueOf(now));
                player.worldObj.spawnEntityInWorld(new EntityRingBlade(player.worldObj, player));
                player.worldObj.playSoundAtEntity(player, "random.bow", 0.6F, 1.2F);
                int baseDecay = held.getItem() instanceof ItemTool
                        ? ((ItemTool) held.getItem()).getToolDecayFromAttackingEntity(held, null)
                        : 1;
                held.tryDamageItem(DamageSource.generic, baseDecay * 3, player);
            }
            return;
        }
        if (action != OPEN_PROPERTIES || !(player instanceof ServerPlayer)) return;

        ServerPlayer serverPlayer = (ServerPlayer) player;
        ContainerPersonProperties container = new ContainerPersonProperties(player);
        int windowId = Network.nextWindowId(serverPlayer);
        serverPlayer.openContainer = container;
        container.windowId = windowId;
        serverPlayer.playerNetServerHandler.sendPacketToPlayer(new Packet100OpenWindow(
                windowId, LegendInit.PROPERTIES_WINDOW_TYPE, "魂环属性", container.inventorySlots.size(), true));
        serverPlayer.sendContainerAndContentsToPlayer(container, container.getInventory());
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.CLIENT_SIGNAL;
    }
}
