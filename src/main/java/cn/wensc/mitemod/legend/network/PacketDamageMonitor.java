package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.utils.DamageMonitorAtom;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;

public class PacketDamageMonitor implements Packet {
    public int entityID;
    public byte type; // -1 闪避 0普通 1暴击 2格挡 3暴击格挡
    public float amount;

    public PacketDamageMonitor() {}

    public PacketDamageMonitor(int entityID, byte type, float amount) {
        this.entityID = entityID;
        this.type = type;
        this.amount = amount;
    }

    public PacketDamageMonitor(PacketByteBuf buf) {
        this.entityID = buf.readInt();
        this.type = buf.readByte();
        this.amount = buf.readFloat();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeInt(entityID);
        buf.writeByte(type);
        buf.writeFloat(amount);
    }

    @Override
    public void apply(EntityPlayer player) {
        Entity entity = player.worldObj.getEntityByID(entityID);
        if (entity instanceof EntityLivingBase) {
            ((cn.wensc.mitemod.legend.api.ILegendLiving) entity).addDamageMonitor(
                    new DamageMonitorAtom(type, amount, 300, 0));
        }
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.DAMAGE_MONITOR;
    }
}
