package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendLiving;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.soul.EnumProperties;
import cn.wensc.mitemod.legend.soul.EnumSoulRing;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import cn.wensc.mitemod.legend.soul.LegendMobRings;
import cn.wensc.mitemod.legend.utils.DamageMonitorAtom;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin extends Entity implements ILegendAttributes, ILegendLiving {
    public EntityLivingBaseMixin(World world) {
        super(world);
    }

    @Unique private final List<DamageMonitorAtom> damageMonitor = new ArrayList<>();

    @Override public List<DamageMonitorAtom> getDamageMonitor() { return damageMonitor; }
    @Override public void addDamageMonitor(DamageMonitorAtom atom) { damageMonitor.add(atom); }

    @Unique public int parry;
    @Unique public int puncher;
    @Unique public int dodge;
    @Unique public int accuracy;
    @Unique public float gemDamage;
    @Unique public int critDamage;
    @Unique public int crit;
    @Unique public int damagePower;
    @Unique public boolean legend$forceSpawn;
    @Unique private boolean legend$spawnInitialized;

    @Override
    public void initializeLegendSpawnAttributes() {
        if (legend$spawnInitialized) return;
        EntityLivingBase entity = (EntityLivingBase) (Object) this;
        legend$spawnInitialized = true;
        LegendMobRings.generate(entity);
    }

    @Shadow protected int recentlyHit;

    @Override
    public int getPropertiesRingLevel() {
        Object self = this;
        if (self instanceof ILegendPlayer) {
            net.minecraft.IInventory inv = ((ILegendPlayer) self).getLegendProperties();
            ItemStack ring = inv.getStackInSlot(10);
            if (ring != null && ring.getItem() instanceof cn.wensc.mitemod.legend.item.ItemRing) {
                return ring.getItemSubtype() + 1;
            }
        }
        return 0;
    }

    @Override
    public int getPropertyByBagua(ItemStack itemStack, EnumProperties enumProperties) {
        if(itemStack.stackTagCompound != null) {
            NBTTagCompound nbtTagCompound = itemStack.stackTagCompound.getCompoundTag("properties");
            if(nbtTagCompound != null){
                NBTTagList nbtTagList = nbtTagCompound.getTagList("properties");
                if(nbtTagList != null){
                    for (int i = 0; i < nbtTagList.tagCount(); i++) {
                        NBTTagCompound var4 = (NBTTagCompound)nbtTagList.tagAt(i);
                        if(var4.getString("prop").equals(enumProperties.name())){
                            return var4.getInteger("value");
                        }
                    }
                }
            }
        }
        return 0;
    }

    private int legend$propTotal(EnumProperties prop) {
        int total = 0;
        Object self = this;
        if (self instanceof ILegendPlayer player) {
            return player.getLegendProperties().propertyTotal(prop);
        } else if (self instanceof ILegendMob) {
            for (ItemStack stack : ((ILegendMob) self).getLegendMobRings()) {
                if (stack != null) total += getPropertyByBagua(stack, prop);
            }
        }
        return total;
    }

    @Override
    public float getCurrentRawDamage() {
        net.minecraft.EntityLivingBase self = (net.minecraft.EntityLivingBase) (Object) this;
        net.minecraft.Attribute attr = net.minecraft.SharedMonsterAttributes.attackDamage;
        if (self instanceof net.minecraft.EntityMob || self instanceof net.minecraft.EntityPlayer) {
            return (float) self.getEntityAttribute(attr).getAttributeValue() + this.getGemDamage()
                    + (float) cn.wensc.mitemod.legend.soul.LegendLivingData.getSoulRingRateSum(self);
        } else {
            if (self.getEntityAttribute(attr) != null) {
                return (float) self.getEntityAttribute(attr).getAttributeValue();
            }
            return 0F;
        }
    }

    @Override public float getGemDamage() {
        float total = 0f;
        Object self = this;
        if (self instanceof ILegendPlayer player) {
            total = player.getLegendProperties().equipmentGemDamage();
        }
        return (total + this.gemDamage) * (1f + (float)this.getPropertiesRingLevel() * 0.05f);
    }
    @Override public int getDamagePower() { return (int)((legend$propTotal(EnumProperties.damagePower) + this.damagePower) * (1 + this.getPropertiesRingLevel() * 0.05)); }
    @Override public int getCrit() { return (int)((legend$propTotal(EnumProperties.crit) + this.crit) * (1 + this.getPropertiesRingLevel() * 0.05)); }
    @Override public int getCritDamage() { return (int)((legend$propTotal(EnumProperties.critDamage) + this.critDamage) * (1 + this.getPropertiesRingLevel() * 0.05)); }
    @Override public int getParry() { return (int)((legend$propTotal(EnumProperties.parry) + this.parry) * (1 + this.getPropertiesRingLevel() * 0.05)); }
    @Override public int getPuncture() { return (int)((legend$propTotal(EnumProperties.puncher) + this.puncher) * (1 + this.getPropertiesRingLevel() * 0.05)); }
    @Override public int getDodge() { return (int)((legend$propTotal(EnumProperties.dodge) + this.dodge) * (1 + this.getPropertiesRingLevel() * 0.05)); }
    @Override public int getAccuracy() { return (int)((legend$propTotal(EnumProperties.accuracy) + this.accuracy) * (1 + this.getPropertiesRingLevel() * 0.05)); }

    @Override public float getRawGemDamage() { return this.gemDamage; }
    @Override public int getRawDamagePower() { return this.damagePower; }
    @Override public int getRawCrit() { return this.crit; }
    @Override public int getRawCritDamage() { return this.critDamage; }
    @Override public int getRawParry() { return this.parry; }
    @Override public int getRawPuncture() { return this.puncher; }
    @Override public int getRawDodge() { return this.dodge; }
    @Override public int getRawAccuracy() { return this.accuracy; }

    @Override public void setGemDamage(float value) { this.gemDamage = value; }
    @Override public void setDamagePower(int value) { this.damagePower = value; }
    @Override public void setCrit(int value) { this.crit = value; }
    @Override public void setCritDamage(int value) { this.critDamage = value; }
    @Override public void setParry(int value) { this.parry = value; }
    @Override public void setPuncture(int value) { this.puncher = value; }
    @Override public void setDodge(int value) { this.dodge = value; }
    @Override public void setAccuracy(int value) { this.accuracy = value; }

    @Override
    public void addAllAttributeDependsOnRate(int rate) {
        this.setGemDamage(this.getGemDamage() + (float) rate * 0.05f);
        this.setDamagePower(this.getDamagePower() + rate);
        this.setCrit(this.getCrit() + rate);
        this.setCritDamage(this.getCritDamage() + rate);
        this.setParry(this.getParry() + rate);
        this.setPuncture(this.getPuncture() + rate);
        this.setDodge(this.getDodge() + rate);
        this.setAccuracy(this.getAccuracy() + rate);
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void legend$writeRings(NBTTagCompound compound, CallbackInfo ci) {
        Object self = this;
        if (self instanceof ILegendMob) {
            ILegendMob mob = (ILegendMob) self;
            mob.writeLegendMobRings(compound);
            compound.setByte("Stage", mob.getLegendStage());
            compound.setByte("SoulGrade", mob.getLegendSoulGrade());
        } else if (self instanceof ILegendPlayer) {
            ILegendPlayer player = (ILegendPlayer) self;
            compound.setByte("Stage", player.getLegendStage());
            compound.setByte("SoulGrade", player.getLegendSoulGrade());
        }
        compound.setInteger("DamagePower", this.damagePower);
        compound.setInteger("Crit", this.crit);
        compound.setInteger("CritDamage", this.critDamage);
        compound.setInteger("Parry", this.parry);
        compound.setInteger("Puncture", this.puncher);
        compound.setInteger("Dodge", this.dodge);
        compound.setInteger("Accuracy", this.accuracy);
        compound.setFloat("GemDamage", this.gemDamage);
        compound.setBoolean("isForceSpawn", this.legend$forceSpawn);
        if (legend$spawnInitialized) compound.setBoolean("LegendSpawnInitialized", true);
    }

    // 原版读取生命值时会按 getMaxHealth() 截断，必须先恢复怪物的魂环和魂阶。
    @Inject(method = "readEntityFromNBT", at = @At("HEAD"))
    private void legend$readMobRings(NBTTagCompound compound, CallbackInfo ci) {
        if ((Object) this instanceof ILegendMob mob) {
            mob.readLegendMobRings(compound);
            if (compound.hasKey("Stage")) mob.setLegendStage(compound.getByte("Stage"));
            if (compound.hasKey("SoulGrade")) mob.setLegendSoulGrade(compound.getByte("SoulGrade"));
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void legend$readRings(NBTTagCompound compound, CallbackInfo ci) {
        Object self = this;
        boolean hasDodge = compound.hasKey("Dodge");
        if (compound.hasKey("DamagePower")) this.damagePower = compound.getInteger("DamagePower");
        if (compound.hasKey("Crit")) this.crit = compound.getInteger("Crit");
        if (compound.hasKey("CritDamage")) this.critDamage = compound.getInteger("CritDamage");
        if (compound.hasKey("Parry")) this.parry = compound.getInteger("Parry");
        if (compound.hasKey("Puncture")) this.puncher = compound.getInteger("Puncture");
        if (hasDodge) this.dodge = compound.getInteger("Dodge");
        if (compound.hasKey("Accuracy")) this.accuracy = compound.getInteger("Accuracy");
        if (compound.hasKey("GemDamage")) this.gemDamage = compound.getFloat("GemDamage");
        if (compound.hasKey("isForceSpawn")) this.legend$forceSpawn = compound.getBoolean("isForceSpawn");

        EntityLivingBase entity = (EntityLivingBase) self;
        // 旧档即使没初始化也写入全零属性。已有魂环或基础属性的生物不能重复强化。
        if (LegendMobRings.needsWorldInitialization(entity)) {
            legend$spawnInitialized = compound.getBoolean("LegendSpawnInitialized")
                    || (self instanceof ILegendMob mob ? !mob.getLegendMobRings().isEmpty()
                    : this.accuracy != 0 || this.puncher != 0);
        }
        if (!hasDodge && self instanceof ILegendMob && worldObj != null && !worldObj.isRemote
                && (!LegendMobRings.isBoss(entity) || legend$spawnInitialized)) {
            LegendMobRings.applyLoadedAttributes(entity);
        }
    }

    // 旧版 EntityLivingBase.getMaxHealth：怪物每点魂环强度 +20，玩家由 LegendPlayerAttribute 单独计算。
    @Inject(method = "getMaxHealth()F", at = @At("RETURN"), cancellable = true)
    private void legend$mobRingHealth(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ILegendMob) {
            int rate = LegendLivingData.getSoulRingRateSum((EntityLivingBase) (Object) this);
            if (rate > 0) cir.setReturnValue(cir.getReturnValueF() + rate * 20.0F);
        }
    }

    // 改为注入 getExperienceValue 本身的 RETURN，避让 exp_baubles 对 onDeathUpdate 内调用的 @Redirect（同点冲突会被跳过）。
    // 我们在方法层加魂环经验，对方在调用处再加它的，两者叠加、互不冲突。
    @Inject(method = "getExperienceValue", at = @At("RETURN"), cancellable = true)
    private void legend$modifyDeathExperience(CallbackInfoReturnable<Integer> cir) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self instanceof EntityMob && !legend$forceSpawn) {
            cir.setReturnValue(cir.getReturnValue() + LegendLivingData.getSoulRingRateSum(self) * 50);
        }
    }

    @Inject(method = "onDeath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/EntityLivingBase;dropFewItems(ZLnet/minecraft/DamageSource;)V",
            shift = At.Shift.AFTER))
    private void legend$dropLegendLoot(DamageSource source, CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self.worldObj == null || self.worldObj.isRemote) return;
        if (!self.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) return;
        if (!(self instanceof EntityMob) || this.recentlyHit <= 0) return;

        int rate = LegendLivingData.getSoulRingRateSum(self);
        if (self.rand.nextFloat() < 0.2F
                + (LegendLivingData.isShowExtraInfo(self) ? 0.1F : 0F)
                + rate * 0.1F) {
            self.dropItemStack(new ItemStack(LegendItems.gemBox, 1));
        }

        if (legend$forceSpawn) return;

        List<Integer> tiers = LegendLivingData.tiers(self);
        if (tiers.isEmpty()) return;

        // OLD 使用 Enchantment.soulCoreGain 提升魂核掉率；当前映射环境无该附魔，因此加成为 0
        float enchantRate = 0.0F;
        if (self.rand.nextFloat() < 0.2F + enchantRate + rate * 0.05F) {
            self.dropItemStack(new ItemStack(LegendItems.soulCore, 1));
        }

        int maxSoulRing = LegendLivingData.getMaxSoulRing(self);
        float rate1 = (10F - maxSoulRing) / 10F;
        float rate2 = rate / 200F;
        if (maxSoulRing == EnumSoulRing.TenmillionsRing.ordinal()) {
            self.dropItemStack(new ItemStack(LegendItems.soulRingShard, 4, maxSoulRing));
        } else if (self.rand.nextFloat() < rate1 + rate2) {
            self.dropItemStack(new ItemStack(LegendItems.soulRingShard, 1, maxSoulRing));
        }
    }
}
