package cn.wensc.mitemod.legend.network;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class S2CAttributes implements Packet {
    private static final Map<Integer, S2CAttributes> PENDING = new LinkedHashMap<>();
    private static final int MAX_PENDING = 512;
    private static final long PENDING_TIMEOUT_MS = 10000L;

    private int entityId;
    private int[] attributes;
    private List<Integer> tiers;
    private byte stage;
    private byte soulGrade;

    // 照搬 OLD PacketEntityLivingBaseAttribute 的 8 个战斗属性字段
    private float gemDamage;
    private int damagePower, crit, critDamage, parry, puncture, dodge, accuracy;

    private transient long queuedAt;
    private transient World queuedWorld;

    public S2CAttributes(EntityLivingBase entity) {
        this.entityId = entity.entityId;
        this.tiers = List.copyOf(LegendLivingData.tiers(entity));
        if (entity instanceof ILegendPlayer player) {
            this.attributes = player.getLegendAttributes().clone();
            this.stage = player.getLegendStage();
            this.soulGrade = player.getLegendSoulGrade();
        } else if (entity instanceof ILegendMob mob) {
            this.stage = mob.getLegendStage();
            this.soulGrade = mob.getLegendSoulGrade();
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

    /** 只比较公开数据。未换装时不扫描八卦 NBT，也不构造新包。 */
    public boolean matches(EntityPlayer player, boolean equipmentChanged) {
        ILegendPlayer p = (ILegendPlayer) player;
        ILegendAttributes a = (ILegendAttributes) player;
        return entityId == player.entityId && stage == p.getLegendStage() && soulGrade == p.getLegendSoulGrade()
                && gemDamage == a.getRawGemDamage() && damagePower == a.getRawDamagePower()
                && crit == a.getRawCrit() && critDamage == a.getRawCritDamage()
                && parry == a.getRawParry() && puncture == a.getRawPuncture()
                && dodge == a.getRawDodge() && accuracy == a.getRawAccuracy()
                && (!equipmentChanged || (tiers.equals(p.getLegendSoulRingTiers())
                && Arrays.equals(attributes, p.getLegendAttributes())));
    }

    public S2CAttributes(PacketByteBuf buf) {
        this.entityId = buf.readInt();
        if (buf.readBoolean()) {
            attributes = new int[8];
            for (int i = 0; i < attributes.length; i++) attributes[i] = buf.readInt();
        }
        int size = buf.readByte() & 255;
        tiers = new ArrayList<>(size);
        for (int i = 0; i < size; i++) tiers.add(buf.readByte() & 255);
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
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeInt(entityId);
        // 怪物的派生属性可由魂环总年限恢复，无需重复传输八个整数。
        buf.writeBoolean(attributes != null);
        if (attributes != null) for (int value : attributes) buf.writeInt(value);
        buf.writeByte(tiers.size());
        for (int tier : tiers) buf.writeByte(tier);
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
    }

    @Override
    public void apply(EntityPlayer player) {
        Entity entity = player != null && player.entityId == entityId ? player
                : player == null || player.worldObj == null ? null : player.worldObj.getEntityByID(entityId);
        if (entity instanceof EntityLivingBase) {
            PENDING.remove(entityId);
            applyTo(player, (EntityLivingBase) entity);
            return;
        }

        // 仅处理偶发的到包顺序差异，限制等待队列的大小和重试频率。
        PENDING.remove(entityId);
        if (PENDING.size() >= MAX_PENDING) PENDING.remove(PENDING.keySet().iterator().next());
        this.queuedAt = System.currentTimeMillis();
        this.queuedWorld = player == null ? null : player.worldObj;
        PENDING.put(entityId, this);
    }

    public static void flushPending(EntityPlayer player) {
        if (PENDING.isEmpty() || player == null || player.worldObj == null || !player.worldObj.isRemote
                || player.ticksExisted % 5 != 0) return;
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
        // 实体销毁后 ID 可能被复用，不能把怪物快照套到玩家身上。
        if ((entity instanceof ILegendPlayer) != (attributes != null)) return;
        LegendLivingData.applySync(entity, attributes, tiers, null, stage, soulGrade, entity != player);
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
    }

    @Override
    public ResourceLocation getChannel() {
        return LegendNetwork.ATTRIBUTES;
    }
}
