package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.soul.LegendMobRings;
import net.minecraft.EntityDragon;
import net.minecraft.EntityLiving;
import net.minecraft.EntityMob;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@Mixin({EntityMob.class, EntityDragon.class})
public abstract class EntityMobMixin extends EntityLiving implements ILegendMob {
    public EntityMobMixin(World world) {
        super(world);
    }

    @Unique
    private List<ItemStack> legendMobRings = new ArrayList<>();
    @Unique
    private int[] legendSyncedAttributes;
    @Unique
    private List<Integer> legend$tiers = List.of();
    @Unique private int legend$years;
    @Unique private int legend$rate;
    @Unique private int legend$maxTier = -1;
    @Unique
    private String legendSkillState = "";
    @Unique
    private byte legendStage;
    @Unique
    private byte legendSoulGrade;

    @Unique
    private void legend$ensure() {
        if (legendMobRings == null) legendMobRings = new ArrayList<>();
        if (legend$tiers == null) legend$tiers = List.of();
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
        legend$cacheTiers(LegendMobRings.fromStacks(legendMobRings));
    }

    @Unique
    private void legend$cacheTiers(List<Integer> tiers) {
        legend$tiers = List.copyOf(tiers);
        legend$years = LegendMobRings.sumYears(legend$tiers);
        legendSyncedAttributes = null;
        legend$maxTier = -1;
        for (int tier : legend$tiers) legend$maxTier = Math.max(legend$maxTier, tier);
        legend$updateRate();
    }

    @Unique
    private void legend$updateRate() {
        legend$rate = 0;
        for (int tier : legend$tiers) if (tier <= legendSoulGrade) legend$rate += tier + 1;
    }

    @Override
    public List<Integer> getLegendSoulRingTiers() {
        legend$ensure();
        return legend$tiers;
    }

    @Override
    public int getLegendSoulRingYearSum() {
        return legend$years;
    }

    @Override public int getLegendSoulRingRateSum() { return legend$rate; }
    @Override public int getLegendMaxSoulRing() { return legend$maxTier; }

    @Override
    public int[] getLegendAttributes() {
        legend$ensure();
        if (legendSyncedAttributes != null) return legendSyncedAttributes;
        int sum = getLegendSoulRingYearSum();
        int[] values = new int[8];
        values[0] = sum / 50000;
        values[1] = sum / 10000;
        values[2] = Math.max(1, sum / 500000);
        values[3] = Math.max(1, sum / 1000000);
        legendSyncedAttributes = values;
        return values;
    }

    @Override
    public void applyLegendSync(int[] attributes, List<Integer> tiers, String state, byte stage, byte soulGrade) {
        legend$ensure();
        legendSoulGrade = soulGrade;
        legend$cacheTiers(tiers);
        // Mixin 0.8.5 在转换数组的 clone 指令时会尝试加载 [I。
        if (attributes != null) legendSyncedAttributes = java.util.Arrays.copyOf(attributes, attributes.length);
        legendSkillState = state == null ? "" : state;
        setLegendStage(stage);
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
        legend$updateRate();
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
        if (!compound.hasKey("SoulRingItems") && !compound.hasKey("LegendSoulRings")) {
            legend$cacheTiers(List.of());
            return;
        }
        NBTTagList list = compound.hasKey("SoulRingItems")
                ? compound.getTagList("SoulRingItems") : compound.getTagList("LegendSoulRings");
        for (int i = 0; i < list.tagCount(); i++) {
            legendMobRings.add(ItemStack.loadItemStackFromNBT((NBTTagCompound) list.tagAt(i)));
        }
        legend$cacheTiers(LegendMobRings.fromStacks(legendMobRings));
    }

}
