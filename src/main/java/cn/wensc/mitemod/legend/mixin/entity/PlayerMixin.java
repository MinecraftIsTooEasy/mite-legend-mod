package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.inventory.LegendStorage;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.S2CAttributes;
import cn.wensc.mitemod.legend.network.S2CLegendStorage;
import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.soul.EnumSoulRing;
import cn.wensc.mitemod.legend.soul.LegendAttributes;
import cn.wensc.mitemod.legend.soul.SoulRingSkillManager;
import net.minecraft.ChatMessageComponent;
import net.minecraft.Container;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.InventoryPlayer;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.ServerPlayer;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(EntityPlayer.class)
public abstract class PlayerMixin extends EntityLivingBase implements ILegendPlayer {
    public PlayerMixin(World world) {
        super(world);
    }

    @Shadow
    public InventoryPlayer inventory;
    @Shadow
    public Container openContainer;
    @Shadow
    public int experience;

    @Unique
    private LegendStorage legendProperties;
    @Unique
    private List<Integer> legendSoulRingTiers = new ArrayList<>();
    @Unique
    private int[] legendSyncedAttributes = new int[8];
    @Unique
    private List<Integer> legendSyncedTiers = new ArrayList<>();
    @Unique
    private boolean legendTiersSynced = false;
    @Unique
    private String legendSkillState = "";
    @Unique
    private byte legendStage;
    @Unique
    private byte legendSoulGrade;
    @Unique
    private int legendLevelTimer = 0;
    @Unique
    private int legendGradeTimer = 0;
    @Unique
    private SoulRingSkillManager soulRingSkillManager;
    @Unique
    private int legendLevelX, legendLevelY, legendLevelZ;
    @Unique
    private int legendGradeX, legendGradeY, legendGradeZ;
    @Unique
    private float legendLevelFailReturn;
    @Unique
    private float legendGradeFailReturn;
    @Unique
    private int legendPillCooldown;
    @Unique
    private int legendPillInvincibleTicks;

    @Unique
    private void legend$ensure() {
        if (legendProperties == null) legendProperties = new LegendStorage();
        if (legendSoulRingTiers == null) legendSoulRingTiers = new ArrayList<>();
        if (legendSyncedAttributes == null) legendSyncedAttributes = new int[8];
        if (legendSyncedTiers == null) legendSyncedTiers = new ArrayList<>();
        if (legendSkillState == null) legendSkillState = "";
    }

    @Unique
    private LegendStorage legend$properties() {
        legend$ensure();
        return legendProperties;
    }

    @Override
    public LegendStorage getLegendProperties() {
        return legend$properties();
    }

    @Override
    public LegendStorage getLegendStorage() {
        return legend$properties();
    }

    @Override
    public int getPillCooldownTime() {
        return legendPillCooldown;
    }

    @Override
    public void setPillCooldownTime(int time) {
        legendPillCooldown = Math.max(0, time);
    }

    @Override
    public int getPillInvincibleTicks() {
        return legendPillInvincibleTicks;
    }

    @Override
    public void setPillInvincibleTicks(int ticks) {
        legendPillInvincibleTicks = Math.max(0, ticks);
    }

    @Override
    public List<Integer> getLegendSoulRingTiers() {
        legend$ensure();
        return legendTiersSynced ? legendSyncedTiers : legendSoulRingTiers;
    }

    @Override
    public void rebuildLegendSoulRings() {
        legendSoulRingTiers = new ArrayList<>();
        for (int slot = SoulRingSkillManager.SOUL_RING_SLOT_START; slot < SoulRingSkillManager.SOUL_RING_SLOT_START + SoulRingSkillManager.SOUL_RING_SLOT_COUNT; slot++) {
            ItemStack stack = legend$properties().getStackInSlot(slot);
            if (stack != null && stack.getItem() == LegendItems.soulRing) {
                int tier = Math.max(0, Math.min(7, stack.getItemSubtype()));
                legendSoulRingTiers.add(tier);
            }
        }
    }

    @Override
    public int getLegendSoulRingYearSum() {
        int sum = 0;
        for (int tier : getLegendSoulRingTiers()) sum += EnumSoulRing.get(tier).year;
        return sum;
    }

    @Override
    public int[] getLegendAttributes() {
        legend$ensure();
        if (worldObj != null && worldObj.isRemote) return legendSyncedAttributes;
        return LegendAttributes.compute(this);
    }

    @Override
    public void applyLegendSync(int[] attributes, List<Integer> tiers, String state, byte stage, byte soulGrade, boolean syncTiers) {
        legend$ensure();
        legendSyncedAttributes = Arrays.copyOf(attributes, 8);
        if (syncTiers) {
            legendSyncedTiers = new ArrayList<>(tiers);
            legendTiersSynced = true;
        }
        legendSkillState = state == null ? "" : state;
        legendStage = stage;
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
    public int castLegendSoulSkill() {
        if (worldObj != null && worldObj.isRemote) return -1;
        return getSoulRingSkillManager().castActive();
    }

    @Override
    public SoulRingSkillManager getSoulRingSkillManager() {
        if (soulRingSkillManager == null) {
            soulRingSkillManager = new SoulRingSkillManager((EntityPlayer) (Object) this);
        }
        return soulRingSkillManager;
    }

    @Override
    public void openLegendPropertiesGui() {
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
    public void startLegendAscension(boolean grade, int x, int y, int z, int meta) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if ((!grade && legendLevelTimer > 0) || (grade && legendGradeTimer > 0)) return;
        int current = grade ? legendSoulGrade : legendStage;
        if (current != meta || current >= 8 || !legend$validStructure(grade, x, y, z, meta)) {
            legend$sendUnsatisfied(player);
            return;
        }
        if (!grade) {
            int need = 1000 + 2000 * meta;
            if (experience < need) {
                player.addChatMessage((meta + 1) + "阶升灵经验不足，需要经验：" + need);
                return;
            }
        }
        if (grade) {
            legendGradeTimer = 100;
            legendGradeX = x;
            legendGradeY = y;
            legendGradeZ = z;
        } else {
            legendLevelTimer = 100;
            legendLevelX = x;
            legendLevelY = y;
            legendLevelZ = z;
        }
        player.addChatMessage("开始第 " + (meta + 1) + " 阶" + (grade ? "升魂" : "升灵") + "，5S后执行，概率：" + Math.round(legend$rate(meta, grade) * 100) + "%");
    }

    @Unique
    private void legend$sendUnsatisfied(EntityPlayer player) {
        // 服务端没有初始化 I18n.i18nLocale，不能调用 I18n.getString；
        // 照搬 OLD 的 ChatMessageComponent.createFromTranslationKey，由客户端本地化。
        if (player instanceof ServerPlayer) {
            ((ServerPlayer) player).sendChatToPlayer(
                    ChatMessageComponent.createFromTranslationKey("level_soulring.unsatisfied"));
        } else {
            player.addChatMessage("灵魂框架等级或结构不符");
        }
    }

    @Unique
    private boolean legend$validStructure(boolean grade, int x, int y, int z, int meta) {
        boolean base = worldObj.getBlockId(x, y - 1, z) == LegendBlocks.soulRingBase.blockID
                && worldObj.getBlockMetadata(x, y - 1, z) == meta;
        if (base) return true;
        int frames = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (worldObj.getBlockId(x + dx, y, z + dz) == LegendBlocks.soulRingFrame.blockID
                        && worldObj.getBlockMetadata(x + dx, y, z + dz) == meta) frames++;
            }
        }
        return frames == 8;
    }

    @Unique
    private float legend$rate(int meta, boolean grade) {
        float base = grade ? 1.0F / (meta + 2.0F + meta / 2.0F) : 1.0F / (meta + 2.0F);
        return base + (grade ? legendGradeFailReturn : legendLevelFailReturn);
    }

    @Unique
    private void legend$tickAscension() {
        if (ticksExisted % 10 != 0) return;
        EntityPlayer player = (EntityPlayer) (Object) this;
        legend$tickOne(false, legendLevelX, legendLevelY, legendLevelZ, legendLevelTimer);
        legend$tickOne(true, legendGradeX, legendGradeY, legendGradeZ, legendGradeTimer);
    }

    @Unique
    private void legend$tickOne(boolean grade, int x, int y, int z, int timer) {
        if (timer <= 0) return;
        EntityPlayer player = (EntityPlayer) (Object) this;
        int blockId = grade ? LegendBlocks.levelSoulRingGradeCore.blockID : LegendBlocks.levelSoulRingCore.blockID;
        if (worldObj.getBlockId(x, y, z) != blockId) {
            if (grade) {
                legendGradeTimer = 0;
                legendGradeX = legendGradeY = legendGradeZ = 0;
            } else {
                legendLevelTimer = 0;
                legendLevelX = legendLevelY = legendLevelZ = 0;
            }
            player.addChatMessage("取消" + (grade ? "升魂" : "升灵"));
            return;
        }
        int meta = worldObj.getBlockMetadata(x, y, z);
        if (grade) legendGradeTimer -= 10; else legendLevelTimer -= 10;
        if ((grade ? legendGradeTimer : legendLevelTimer) <= 0) {
            legend$perform(grade, x, y, z, meta);
        }
    }

    @Unique
    private void legend$perform(boolean grade, int x, int y, int z, int meta) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (!legend$validStructure(grade, x, y, z, meta)) {
            legend$sendUnsatisfied(player);
            return;
        }
        boolean base = worldObj.getBlockId(x, y - 1, z) == LegendBlocks.soulRingBase.blockID;
        if (!grade) {
            int need = 1000 + 2000 * meta;
            if (experience < need) {
                player.addChatMessage((meta + 1) + "阶升灵经验不足，需要经验：" + need);
                legendLevelTimer = 0;
                return;
            }
            experience -= need;
        }

        boolean success = rand.nextFloat() < legend$rate(meta, grade);
        if (grade) {
            worldObj.setBlockToAir(x, y, z);
            if (success) {
                if (base) worldObj.setBlockToAir(x, y - 1, z);
                legendGradeFailReturn = 0;
                setLegendSoulGrade((byte) (meta + 1));
                player.addChatMessage("升魂成功");
                player.playSound("random.levelup", 0.75F, 1.0F);
            } else {
                legendGradeFailReturn += 1.0F / ((meta + 2.0F + meta / 2.0F) * 3.0F);
                player.addChatMessage("升魂失败，增加概率：" + Math.round(legendGradeFailReturn * 100) + "%");
                player.playSound("imported.random.level_drain", 0.75F, 1.0F);
            }
            legendGradeTimer = 0;
            legendGradeX = legendGradeY = legendGradeZ = 0;
        } else {
            if (success) {
                worldObj.setBlockToAir(x, y, z);
                if (base) worldObj.setBlockToAir(x, y - 1, z);
                legendLevelFailReturn = 0;
                setLegendStage((byte) (meta + 1));
                player.addChatMessage("升灵成功");
                player.playSound("random.levelup", 0.75F, 1.0F);
            } else {
                legendLevelFailReturn += 1.0F / ((meta + 2.0F) * 3.0F);
                player.addChatMessage("升灵失败，增加概率：" + Math.round(legendLevelFailReturn * 100) + "%");
                player.playSound("imported.random.level_drain", 0.75F, 1.0F);
            }
            legendLevelTimer = 0;
            legendLevelX = legendLevelY = legendLevelZ = 0;
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    public void legend$readNBT(NBTTagCompound compound, CallbackInfo ci) {
        legend$properties().readFromNBT(compound);
        if (compound.hasKey("levelSoulRingFailReuturn")) legendLevelFailReturn = compound.getFloat("levelSoulRingFailReuturn");
        if (compound.hasKey("levelSoulRingGradeFailReuturn")) legendGradeFailReturn = compound.getFloat("levelSoulRingGradeFailReuturn");
        if (compound.hasKey("SoulRingMap")) {
            byte[] map = compound.getByteArray("SoulRingMap");
            legendSoulRingTiers = new ArrayList<>();
            for (byte b : map) {
                int idx = b & 255;
                if (idx >= 0 && idx < EnumSoulRing.values().length) legendSoulRingTiers.add(idx);
            }
        }
        if (compound.hasKey("ActiveSoulRingSlot")) {
            getSoulRingSkillManager().setActiveSlot(compound.getInteger("ActiveSoulRingSlot"));
        }
        if (compound.hasKey("alchemyPillCoolTime")) setPillCooldownTime(compound.getInteger("alchemyPillCoolTime"));
        if (compound.hasKey("alchemyPillInvincibleTicks")) setPillInvincibleTicks(compound.getInteger("alchemyPillInvincibleTicks"));
        rebuildLegendSoulRings();
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    public void legend$writeNBT(NBTTagCompound compound, CallbackInfo ci) {
        legend$properties().writeToNBT(compound);
        compound.setFloat("levelSoulRingFailReuturn", legendLevelFailReturn);
        compound.setFloat("levelSoulRingGradeFailReuturn", legendGradeFailReturn);
        byte[] map = new byte[legendSoulRingTiers.size()];
        for (int i = 0; i < map.length; i++) map[i] = (byte) legendSoulRingTiers.get(i).intValue();
        compound.setByteArray("SoulRingMap", map);
        compound.setInteger("ActiveSoulRingSlot", getSoulRingSkillManager().getActiveSlot());
        compound.setInteger("alchemyPillCoolTime", legendPillCooldown);
        compound.setInteger("alchemyPillInvincibleTicks", legendPillInvincibleTicks);
    }

    @Inject(method = "clonePlayer", at = @At("RETURN"))
    public void legend$clone(EntityPlayer original, boolean respawn, CallbackInfo ci) {
        NBTTagCompound source = new NBTTagCompound();
        original.getLegendStorage().writeToNBT(source);
        legend$properties().readFromNBT(source);
        setLegendStage(original.getLegendStage());
        setLegendSoulGrade(original.getLegendSoulGrade());
        setPillCooldownTime(((ILegendPlayer) original).getPillCooldownTime());
        setPillInvincibleTicks(((ILegendPlayer) original).getPillInvincibleTicks());

        ILegendAttributes sourceAttributes = (ILegendAttributes) original;
        ILegendAttributes targetAttributes = (ILegendAttributes) (Object) this;
        targetAttributes.setGemDamage(sourceAttributes.getRawGemDamage());
        targetAttributes.setDamagePower(sourceAttributes.getRawDamagePower());
        targetAttributes.setParry(sourceAttributes.getRawParry());
        targetAttributes.setPuncture(sourceAttributes.getRawPuncture());
        targetAttributes.setDodge(sourceAttributes.getRawDodge());
        targetAttributes.setAccuracy(sourceAttributes.getRawAccuracy());
        targetAttributes.setCrit(sourceAttributes.getRawCrit());
        targetAttributes.setCritDamage(sourceAttributes.getRawCritDamage());

        rebuildLegendSoulRings();
    }

    @Inject(method = "onLivingUpdate", at = @At("RETURN"))
    public void legend$tick(CallbackInfo ci) {
        rebuildLegendSoulRings();
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (legendPillInvincibleTicks > 0) legendPillInvincibleTicks--;
        if (!player.onServer()) return;

        legend$tickAscension();
        if (legend$properties().isDirty()) {
            LegendNetwork.sendToAllPlayers(new S2CLegendStorage(player));
            legend$properties().clearDirty();
        }
        if (ticksExisted % 20 == 0) {
            // 照搬 OLD EntityPlayer.onUpdate L947-952：还魂丹冷却每秒 -1
            if (getPillCooldownTime() > 0) setPillCooldownTime(getPillCooldownTime() - 1);
            getSoulRingSkillManager().tickCooldowns();
            setLegendSkillState(getSoulRingSkillManager().buildStateString());
            LegendNetwork.sendToAllPlayers(new S2CAttributes(player));
        }
    }
}
