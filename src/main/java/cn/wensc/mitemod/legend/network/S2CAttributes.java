package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class S2CAttributes implements Packet {
    private static final Map<Integer, S2CAttributes> PENDING = new HashMap<>();
    private static final long PENDING_TIMEOUT_MS = 10000L;

    private int entityId;
    private int[] attributes = new int[8];
    private List<Integer> tiers = new ArrayList<>();
    private String skillState = "";
    private byte stage;
    private byte soulGrade;

    // 照搬 OLD PacketEntityLivingBaseAttribute 的 8 个战斗属性字段
    private float gemDamage;
    private int damagePower, crit, critDamage, parry, puncture, dodge, accuracy;
    private int pillCooldown;

    private transient long queuedAt;
    private transient World queuedWorld;

    public S2CAttributes(EntityLivingBase entity) {
        this.entityId = entity.entityId;
        this.attributes = LegendLivingData.attributes(entity).clone();
        this.tiers = new ArrayList<>(LegendLivingData.tiers(entity));
        String state = LegendLivingData.skillState(entity);
        this.skillState = state == null ? "" : state;
        if (entity instanceof cn.wensc.mitemod.legend.api.ILegendPlayer) {
            this.stage = ((cn.wensc.mitemod.legend.api.ILegendPlayer) entity).getLegendStage();
            this.soulGrade = ((cn.wensc.mitemod.legend.api.ILegendPlayer) entity).getLegendSoulGrade();
            this.pillCooldown = ((cn.wensc.mitemod.legend.api.ILegendPlayer) entity).getPillCooldownTime();
        } else if (entity instanceof cn.wensc.mitemod.legend.api.ILegendMob) {
            this.stage = ((cn.wensc.mitemod.legend.api.ILegendMob) entity).getLegendStage();
            this.soulGrade = ((cn.wensc.mitemod.legend.api.ILegendMob) entity).getLegendSoulGrade();
        }
        if (entity instanceof ILegendAttributes) {
            ILegendAttributes a = (ILegendAttributes) entity;
            this.gemDamage = a.getRawGemDamage();
            this.damagePower = a.getRawDamagePower();
            this.crit = a.getRawCrit();
            this.critDamage = a.getRawCritDamage();
            this.parry = a.getRawParry();
            this.puncture = a.getRawPuncture();
            this.dodge = a.getRawDodge();
            this.accuracy = a.getRawAccuracy();
        }
    }

    public S2CAttributes(PacketByteBuf buf) {
        this.entityId = buf.readInt();
        for (int i = 0; i < attributes.length; i++) attributes[i] = buf.readInt();
        int size = buf.readByte() & 255;
        for (int i = 0; i < size; i++) tiers.add(buf.readByte() & 255);
        this.skillState = buf.readString();
        this.stage = buf.readByte();
        this.soulGrade = buf.readByte();
        this.gemDamage = buf.readFloat();
        this.damagePower = buf.readInt();
        this.crit = buf.readInt();
        this.critDamage = buf.readInt();
        this.parry = buf.readInt();
        this.puncture = buf.readInt();
        this.dodge = buf.readInt();
        this.accuracy = buf.readInt();
        this.pillCooldown = buf.readInt();
        this.queuedAt = System.currentTimeMillis();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeInt(entityId);
        for (int value : attributes) buf.writeInt(value);
        buf.writeByte(Math.min(255, tiers.size()));
        for (int tier : tiers) buf.writeByte(tier);
        buf.writeString(skillState == null ? "" : skillState);
        buf.writeByte(stage);
        buf.writeByte(soulGrade);
        buf.writeFloat(gemDamage);
        buf.writeInt(damagePower);
        buf.writeInt(crit);
        buf.writeInt(critDamage);
        buf.writeInt(parry);
        buf.writeInt(puncture);
        buf.writeInt(dodge);
        buf.writeInt(accuracy);
        buf.writeInt(pillCooldown);
    }

    @Override
    public void apply(EntityPlayer player) {
        Entity entity = player == null || player.worldObj == null ? null : player.worldObj.getEntityByID(entityId);
        if (entity instanceof EntityLivingBase) {
            PENDING.remove(entityId);
            applyTo(player, (EntityLivingBase) entity);
            return;
        }

        // 包比实体生成包先到时先暂存，客户端下一 tick 再试。
        this.queuedAt = System.currentTimeMillis();
        this.queuedWorld = player == null ? null : player.worldObj;
        PENDING.put(entityId, this);
    }

    public static void flushPending(EntityPlayer player) {
        if (PENDING.isEmpty() || player == null || player.worldObj == null || !player.worldObj.isRemote) return;
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<Integer, S2CAttributes>> iterator = PENDING.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, S2CAttributes> entry = iterator.next();
            S2CAttributes packet = entry.getValue();
            if (packet.queuedWorld != null && packet.queuedWorld != player.worldObj) {
                iterator.remove();
                continue;
            }
            if (packet.queuedAt <= 0L || now - packet.queuedAt > PENDING_TIMEOUT_MS) {
                iterator.remove();
                continue;
            }
            Entity entity = player.worldObj.getEntityByID(packet.entityId);
            if (entity instanceof EntityLivingBase) {
                packet.applyTo(player, (EntityLivingBase) entity);
                iterator.remove();
            }
        }
    }

    private void applyTo(EntityPlayer player, EntityLivingBase entity) {
        LegendLivingData.applySync(entity, attributes, tiers, skillState, stage, soulGrade, entity != player);
        // 照搬 OLD：8 个战斗属性照常同步（包括本机玩家）
        if (entity instanceof ILegendAttributes) {
            ILegendAttributes a = (ILegendAttributes) entity;
            a.setGemDamage(gemDamage);
            a.setDamagePower(damagePower);
            a.setCrit(crit);
            a.setCritDamage(critDamage);
            a.setParry(parry);
            a.setPuncture(puncture);
            a.setDodge(dodge);
            a.setAccuracy(accuracy);
        }
        if (entity instanceof cn.wensc.mitemod.legend.api.ILegendPlayer) {
            ((cn.wensc.mitemod.legend.api.ILegendPlayer) entity).setPillCooldownTime(pillCooldown);
        }
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.ATTRIBUTES;
    }
}
