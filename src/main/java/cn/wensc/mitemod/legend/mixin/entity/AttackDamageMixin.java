package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.inventory.LegendStorage;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.PacketDamageMonitor;
import cn.wensc.mitemod.legend.network.S2CAttributes;
import cn.wensc.mitemod.legend.potion.LegendPotions;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.sound.LegendSounds;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import net.minecraft.Damage;
import net.minecraft.Entity;
import net.minecraft.EntityDragon;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityWither;
import net.minecraft.ItemStack;
import net.minecraft.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(EntityLivingBase.class)
public abstract class AttackDamageMixin {
    private static final Random legend$RAND = new Random();

    @Unique private byte legend$damageMonitorType = 0;

    @Inject(method = "attackEntityFrom", at = @At("HEAD"))
    private void legend$modifyDamage(Damage damage, CallbackInfoReturnable cir) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        legend$damageMonitorType = 0;
        if (damage == null || damage.isNil()) return;
        // 无敌不再用计时器拦截 damage：照搬 OLD，由 InvinciblePotionMixin 在 setHealth 锁血为 1
        Entity source = damage.getSource().getResponsibleEntity();
        if (!(source instanceof EntityLivingBase)) return;
        EntityLivingBase target = (EntityLivingBase) source;
        ILegendAttributes selfAttr = (ILegendAttributes) self;
        ILegendAttributes foeAttr = (ILegendAttributes) target;
        Random rand = legend$RAND;

        // 被闪避
        if (selfAttr.getDodge() > 0 && rand.nextFloat() > (float) (foeAttr.getAccuracy() - selfAttr.getDodge()) / (float) selfAttr.getDodge()) {
            if (!LegendLivingData.tiers(self).isEmpty()) {
                LegendSounds.DODGE.play(self.worldObj, self.posX, self.posY, self.posZ, 1.0F, 1.0F);
                legend$sendMonitor(self, (byte) -1, 0f);
                damage.setNil();
                return;
            } else if (rand.nextFloat() > 0.5F) {
                LegendSounds.DODGE.play(self.worldObj, self.posX, self.posY, self.posZ, 1.0F, 1.0F);
                legend$sendMonitor(self, (byte) -1, 0f);
                damage.setNil();
                return;
            }
        }

        // 功力
        damage.setAmount(foeAttr.getCurrentRawDamage() / 20 * foeAttr.getDamagePower() * 0.025F + damage.getAmount());

        // 暴击
        if (rand.nextFloat() < foeAttr.getCrit() / (foeAttr.getCurrentRawDamage() * 200)) {
            legend$damageMonitorType = 1;
            damage.setAmount(damage.getAmount() * (1F + foeAttr.getCurrentRawDamage() * foeAttr.getCritDamage() / 10000F * 0.25F));
        }

        // 被格挡，减少50%伤害
        if (selfAttr.getParry() > 0 && rand.nextFloat() > (float) (foeAttr.getPuncture() - selfAttr.getParry()) / (float) selfAttr.getParry()) {
            legend$damageMonitorType = legend$damageMonitorType == 1 ? (byte) 3 : (byte) 2;
            LegendSounds.PARRY.play(self.worldObj, self.posX, self.posY, self.posZ, 1.0F, 1.0F);
            damage.setAmount(damage.getAmount() * 0.5F < 1F ? 1F : damage.getAmount() * 0.5F);
        }

        // 怪物基于魂环防御
        if (self instanceof EntityMob) {
            damage.setAmount(Math.max(0, damage.getAmount() - damage.getAmount() * (float) LegendLivingData.getSoulRingRateSum(self) / 49f));
        }

        if (target instanceof EntityPlayer && self instanceof EntityDragon) {
            damage.setAmount(100f / self.getMaxHealth() * damage.getAmount());
        }
        if (target instanceof EntityPlayer && self instanceof EntityWither) {
            damage.setAmount(160f / self.getMaxHealth() * damage.getAmount());
        }

        // 玩家互殴伤害减半
        if (target instanceof EntityPlayer && self instanceof EntityPlayer) {
            damage.setAmount(damage.getAmount() / 2f);
        }
    }

    /**
     * 照搬 OLD EntityLivingBase.attackEntityFrom L1693-1709：致死伤害已判定但尚未 onDeath 时，
     * 消耗槽 9 的保命符，回满血、短暂无敌，并撤销本次伤害结果。
     */
    @Inject(method = "attackEntityFrom",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityLivingBase;onDeath(Lnet/minecraft/DamageSource;)V", shift = At.Shift.BEFORE),
            cancellable = true)
    private void legend$saveByAlchemyPill(Damage damage, CallbackInfoReturnable cir) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (!(self instanceof EntityPlayer)) return;
        if (self.worldObj == null || self.worldObj.isRemote) return;
        ILegendPlayer player = (ILegendPlayer) self;
        ItemStack pill = player.getLegendProperties().getStackInSlot(LegendStorage.PILL_SLOT);
        if (pill == null || pill.getItem() != LegendItems.alchemyPill) return;

        player.setPillCooldownTime(LegendItems.alchemyPill.calcCooldownTime(pill));
        // 照搬 OLD L1731：保命符给真正的无敌药水效果（200 tick），不再用计时器
        self.addPotionEffect(new PotionEffect(LegendPotions.invincible.getId(), 200, 0));
        self.setHealth(self.getMaxHealth());
        player.getLegendProperties().setInventorySlotContents(LegendStorage.PILL_SLOT, null);
        LegendSounds.USE_PILL.play(self.worldObj, self.posX, self.posY, self.posZ, 0.8F, 1.0F);
        LegendNetwork.sendToAllPlayers(new S2CAttributes((EntityPlayer) self));
        cir.setReturnValue(null);
    }

    @Inject(method = "attackEntityFrom", at = @At("RETURN"))
    private void legend$sendDamageMonitor(Damage damage, CallbackInfoReturnable cir) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self.worldObj == null || self.worldObj.isRemote) return;
        net.minecraft.EntityDamageResult result = (net.minecraft.EntityDamageResult) cir.getReturnValue();
        if (result == null) return;
        float lost = result.getAmountOfHealthLost();
        if (lost > 0f) {
            legend$sendMonitor(self, legend$damageMonitorType, lost);
        }
    }

    private void legend$sendMonitor(EntityLivingBase entity, byte type, float amount) {
        if (entity.worldObj == null || entity.worldObj.isRemote) return;
        net.minecraft.WorldServer ws = entity.worldObj.getAsWorldServer();
        if (ws != null) {
            ws.sendPacketToAllAssociatedPlayers(entity, new PacketDamageMonitor(entity.entityId, type, amount).toVanilla());
        }
    }
}
