package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.S2CAttributes;
import cn.wensc.mitemod.legend.soul.LegendMobRings;
import cn.wensc.mitemod.legend.soul.SoulRingSkillType;
import net.minecraft.EntityCreature;
import net.minecraft.EntityMob;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(EntityMob.class)
public abstract class EntityMobMixin extends EntityCreature implements ILegendMob {
    public EntityMobMixin(World world) {
        super(world);
    }

    @Unique
    private List<ItemStack> legendMobRings = new ArrayList<>();
    @Unique
    private int[] legendSyncedAttributes = new int[8];
    @Unique
    private List<Integer> legendSyncedTiers = new ArrayList<>();
    @Unique
    private String legendSkillState = "";
    @Unique
    private byte legendStage;
    @Unique
    private byte legendSoulGrade;

    @Unique
    private void legend$ensure() {
        if (legendMobRings == null) legendMobRings = new ArrayList<>();
        if (legendSyncedAttributes == null) legendSyncedAttributes = new int[8];
        if (legendSyncedTiers == null) legendSyncedTiers = new ArrayList<>();
        if (legendSkillState == null) legendSkillState = "";
    }

    @Override
    public List<ItemStack> getLegendMobRings() {
        legend$ensure();
        return legendMobRings;
    }

    @Override
    public void setLegendMobRings(List<ItemStack> rings) {
        legendMobRings = rings == null ? new ArrayList<>() : new ArrayList<>(rings);
    }

    @Override
    public List<Integer> getLegendSoulRingTiers() {
        legend$ensure();
        if (worldObj != null && worldObj.isRemote) {
            return legendSyncedTiers;
        }
        return LegendMobRings.fromStacks(legendMobRings);
    }

    @Override
    public int getLegendSoulRingYearSum() {
        return LegendMobRings.sumYears(getLegendSoulRingTiers());
    }

    @Override
    public int[] getLegendAttributes() {
        legend$ensure();
        if (worldObj != null && worldObj.isRemote) return legendSyncedAttributes;
        int sum = getLegendSoulRingYearSum();
        int[] values = new int[8];
        values[0] = sum / 50000;
        values[1] = sum / 10000;
        values[2] = Math.max(1, sum / 500000);
        values[3] = Math.max(1, sum / 1000000);
        return values;
    }

    @Override
    public void applyLegendSync(int[] attributes, List<Integer> tiers, String state, byte stage, byte soulGrade) {
        legend$ensure();
        legendSyncedAttributes = Arrays.copyOf(attributes, 8);
        legendSyncedTiers = new ArrayList<>(tiers);
        legendSkillState = state == null ? "" : state;
        setLegendStage(stage);
        setLegendSoulGrade(soulGrade);
    }

    @Override
    public byte getLegendStage() {
        return legendStage;
    }

    @Override
    public void setLegendStage(byte stage) {
        legendStage = stage;
    }

    @Override
    public byte getLegendSoulGrade() {
        return legendSoulGrade;
    }

    @Override
    public void setLegendSoulGrade(byte soulGrade) {
        legendSoulGrade = soulGrade;
    }

    @Override
    public String getLegendSkillState() {
        legend$ensure();
        return legendSkillState;
    }

    @Override
    public void setLegendSkillState(String state) {
        legend$ensure();
        legendSkillState = state == null ? "" : state;
    }

    @Override
    public void writeLegendMobRings(NBTTagCompound compound) {
        legend$ensure();
        if (legendMobRings.isEmpty()) return;
        NBTTagList list = new NBTTagList();
        for (ItemStack stack : legendMobRings) {
            NBTTagCompound entry = new NBTTagCompound();
            if (stack != null) stack.writeToNBT(entry);
            list.appendTag(entry);
        }
        compound.setTag("SoulRingItems", list);
    }

    @Override
    public void readLegendMobRings(NBTTagCompound compound) {
        legend$ensure();
        legendMobRings.clear();
        if (!compound.hasKey("SoulRingItems") && !compound.hasKey("LegendSoulRings")) return;
        NBTTagList list = compound.hasKey("SoulRingItems")
                ? compound.getTagList("SoulRingItems") : compound.getTagList("LegendSoulRings");
        for (int i = 0; i < list.tagCount(); i++) {
            legendMobRings.add(ItemStack.loadItemStackFromNBT((NBTTagCompound) list.tagAt(i)));
        }
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    public void legend$onUpdate(CallbackInfo ci) {
        legend$ensure();
        if (worldObj == null || worldObj.isRemote) return;
        if (ticksExisted % 20 == 0) {
            SoulRingSkillType.tickRingCooldowns(legendMobRings);
        }
        if (ticksExisted % 20 == 0) {
            net.minecraft.EntityLivingBase target = getTarget();
            if (target != null && getDistanceToEntity(target) <= 8.0D
                    && canSeeTarget(true)
                    && cn.wensc.mitemod.legend.soul.LegendLivingData.getSoulRingRateSum(this) > 0) {
                LegendMobRings.castFirstReady((EntityMob) (Object) this, target);
            }
            LegendNetwork.sendToAllPlayers(new S2CAttributes((EntityMob) (Object) this));
        }
    }
}
