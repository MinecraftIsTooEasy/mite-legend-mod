package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.entity.EntitySoulSkillHealthAbsorb;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import cn.wensc.mitemod.legend.soulSkills.EnumSoulSkill;
import cn.wensc.mitemod.legend.soulSkills.EntitySoulSkillFireball;
import net.minecraft.EntityArrow;
import net.minecraft.EntityBat;
import net.minecraft.EntityCreature;
import net.minecraft.EntityCubic;
import net.minecraft.EntityEnderPearl;
import net.minecraft.EntityLiving;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityThrowable;
import net.minecraft.EntityWeb;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.World;
import net.minecraft.WorldServer;

import java.util.List;

/**
 * 魂环技能定义层（与具体魂环物品解耦）。
 * 每一项对应一种可由魂环携带的技能，包含：
 *  - 底层行为枚举 {@link EnumSoulSkill}（复用现有魂技行为）
 *  - 冷却时间（秒）
 *  - 中文展示名（避免依赖语言文件）
 *
 * 各技能效果（发射带火的箭矢/爆炸火球/蛛网/瞬移/吸血/回复强化/迟缓/隐身 等）统一迁移至此，
 * 由玩家（SoulRingSkillManager）与怪物（attackEntityWithRangedAttackSoulSkill）共用，
 * 强度统一取自身 getSoulRingRateSum()（即"魂环等级决定强度"）。
 */
public enum SoulRingSkillType
{
    WEB(EnumSoulSkill.web, 56, "蛛网"),
    FIRE(EnumSoulSkill.fire, 56, "火焰"),
    EXPLOSION(EnumSoulSkill.explosion, 56, "爆炸"),
    TELEPORT(EnumSoulSkill.teleport, 56, "传送"),
    HEALTH_ABSORB(EnumSoulSkill.healthAbsorb, 56, "汲取"),
    RECOVER(EnumSoulSkill.recoverAndEnhance, 66, "亢奋"),
    SLOWDOWN(EnumSoulSkill.slowdown, 56, "速度"),
    INVISIBLE(EnumSoulSkill.invisible, 56, "隐身");

    public final EnumSoulSkill skill;
    public final int cooldownSeconds;
    public final String displayName;

    SoulRingSkillType(EnumSoulSkill skill, int cooldownSeconds, String displayName)
    {
        this.skill = skill;
        this.cooldownSeconds = cooldownSeconds;
        this.displayName = displayName;
    }

    public int getId()
    {
        return this.ordinal();
    }

    public static SoulRingSkillType getById(int id)
    {
        if (id < 0 || id >= values().length)
        {
            return null;
        }
        return values()[id];
    }

    /**
     * 计算某魂环释放技能后的实际冷却（秒）。
     * 实际冷却 = 技能基础冷却 - 技能等级*8（即 base - 等级*8），最低 1s。
     * 技能等级由魂环 NBT(RingSkillLevel) 承载，其上限受年限控制（tier+1），
     * 两枚同年限同技能魂环合成可提升等级以减少冷却。
     * 玩家与怪物共用此公式，冷却依附于环、按环独立。
     *
     * @param skillLevel 魂环技能等级（0 起），由 NBT 存储，上限 = 年限档 ordinal + 1
     * @param skillBaseCooldown 该技能配置的总需冷却时间（秒），即 cooldownSeconds，由策划调参
     */
    public static int getRingCooldown(int skillLevel, int skillBaseCooldown)
    {
        return Math.max(skillBaseCooldown - skillLevel * 8, 1);
    }

    /** 隐身魂技的 buff 时长（tick），随施法者魂环强度增长，至少 4 秒（80 tick） */
    public int getInvisibleDurationTicks(EntityLivingBase caster)
    {
        int base = 80;
        return Math.max(base + Math.round((float) LegendLivingData.getSoulRingRateSum(caster) / 5f) * 20, base);
    }

    /**
     * 计算施法后写入魂环 NBT 的实际冷却（秒）。
     * 普通技能：base - 等级*8（见 getRingCooldown）。
     * 隐身技能：最终冷却 = BUFF 时间(秒) + 技能冷却时间（等级递减后），即隐身期间该环整体不可用，
     * 隐身结束且冷却走完才能再次释放。
     */
    public int getEffectiveCooldown(int skillLevel, EntityLivingBase caster)
    {
        int cd = getRingCooldown(skillLevel, this.cooldownSeconds);
        if (this == INVISIBLE && caster != null)
        {
            cd += getInvisibleDurationTicks(caster) / 20;
        }
        return cd;
    }

    /**
     * 递减一组魂环物品（玩家插槽堆叠或怪物 mobSoulRings 堆叠）的冷却，各环独立。
     * 与玩家 SoulRingSkillManager 共用，避免怪物侧再实现一遍冷却递减。
     */
    public static boolean tickRingCooldowns(List<ItemStack> rings)
    {
        if (rings == null) return false;
        boolean changed = false;
        for (ItemStack stack : rings)
        {
            changed |= tickRingCooldown(stack);
        }
        return changed;
    }

    static boolean tickRingCooldown(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemSoulRing)) return false;
        int cd = ItemSoulRing.getRingSkillCD(stack);
        if (cd <= 0) return false;
        ItemSoulRing.setRingSkillCD(stack, cd - 1);
        return true;
    }

    /**
     * 施放一组魂环里【第一个就绪（{@code CD <= 0}）】的技能，写回该环 NBT 冷却，返回 skillId，无可用返回 -1。
     * caster 为施法者（玩家或怪物），target 为被攻击者（怪物近身施放传入，玩家传 null）。
     * 玩家与怪物共用此入口，确保总冷却/附加/减少逻辑完全一致。
     */
    public static int castFirstReadyRing(List<ItemStack> rings, EntityLivingBase caster, EntityLivingBase target)
    {
        if (rings == null)
        {
            return -1;
        }
        for (ItemStack stack : rings)
        {
            int r = castStack(stack, caster, target);
            if (r >= 0)
            {
                return r;
            }
        }
        return -1;
    }

    /** 施放单个魂环（若就绪）：按 caster 类型分派到 applyByPlayer / applyByMob，并写回按档位计算的冷却。就绪且施放成功返回 skillId，否则 -1 */
    static int castStack(ItemStack stack, EntityLivingBase caster, EntityLivingBase target)
    {
        if (stack == null || !(stack.getItem() instanceof ItemSoulRing))
        {
            return -1;
        }
        int skillId = ItemSoulRing.getRingSkillId(stack);
        int cd = ItemSoulRing.getRingSkillCD(stack);
        if (skillId < 0 || cd > 0)
        {
            return -1;
        }
        SoulRingSkillType type = getById(skillId);
        if (type == null)
        {
            return -1;
        }
        if (caster instanceof EntityPlayer)
        {
            type.applyByPlayer((EntityPlayer) caster);
        }
        else
        {
            // applyByMob(target, thrower)：第一参为被攻击者，第二参为施法者（怪物）
            type.applyByMob(target, caster);
        }
        ItemSoulRing.setRingSkillCD(stack, type.getEffectiveCooldown(ItemSoulRing.getRingSkillLevel(stack), caster));
        return skillId;
    }

    /** 通过底层行为枚举反查技能类型（物品图标注册时用来取正确的文件名） */
    public static SoulRingSkillType getBySkill(EnumSoulSkill skill)
    {
        for (SoulRingSkillType t : values())
        {
            if (t.skill == skill)
            {
                return t;
            }
        }
        return null;
    }

    /** 图标在物品图集中的注册名，对应 assets/minecraft/textures/items/soulRing/skill_xxx.png（xxx 取本枚举名小写） */
    public String getIconRegisterName()
    {
        return "soulRing/skill_" + this.name().toLowerCase();
    }

    /** 玩家释放（经魂环系统触发） */
    public void applyByPlayer(EntityPlayer player)
    {
        switch (this)
        {
            case WEB:
            {
                WorldServer world = player.getWorldServer();

                world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.rand.nextFloat() * 0.4F + 0.8F));
                int count = Math.max(Math.round(LegendLivingData.getSoulRingRateSum(player) / 7f), 1);
                for (int i = 0; i < count ; i++)
                {
                    world.spawnEntityInWorld(new EntityWeb(world, player));
                }
                break;
            }
            case FIRE:
            {
                // 弓箭+着火：按玩家视线发射带火的箭矢（复用 ItemBow 火焰附魔生成带火箭矢的逻辑）
                spawnFireArrows(player.getWorldServer(), player, null);
                break;
            }
            case EXPLOSION:
            {
                WorldServer world = player.getWorldServer();

                world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.rand.nextFloat() * 0.4F + 0.8F));
                world.spawnEntityInWorld(new EntitySoulSkillFireball(world, player, true));
                break;
            }
            case TELEPORT:
            {
                WorldServer world = player.getWorldServer();

                world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.rand.nextFloat() * 0.4F + 0.8F));
                world.spawnEntityInWorld(new EntityEnderPearl(world, player));
                break;
            }
            case HEALTH_ABSORB:
            {
                WorldServer world = player.getWorldServer();

                world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (player.rand.nextFloat() * 0.4F + 0.8F));
                world.spawnEntityInWorld(new EntitySoulSkillHealthAbsorb(world, player));
                break;
            }
            case RECOVER:
            {

                addRecoverEffect(player);
                List list = player.getNearbyEntities(10, 10);
                if(list.size() > 0){
                    for(int i = 0; i < list.size(); i++){
                        if(list.get(i) instanceof EntityPlayer){
                            EntityPlayer entity = (EntityPlayer)list.get(i);
                            addRecoverEffect(entity);
                        }
                    }
                }
                break;
            }
            case SLOWDOWN:
            {

                player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, Math.max(Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 10f) * 20, 60), Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 10f)));
                int range = Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 5f) + 5;
                List list = player.getNearbyEntities(range, range);
                if(list.size() > 0){
                    for(int i = 0; i < list.size(); i++){
                        if(isMob(list.get(i))){
                            EntityLivingBase entity = (EntityLivingBase)list.get(i);
                            entity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, Math.max(160 - Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 5f) * 20, 60), Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 10f)));
                        } else if(list.get(i) instanceof EntityPlayer){
                            EntityPlayer entity = (EntityPlayer)list.get(i);
                            entity.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, Math.max(Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 10f) * 20, 60), Math.round((float) LegendLivingData.getSoulRingRateSum(player) / 10f)));
                        }
                    }
                }
                break;
            }
            case INVISIBLE:
            {
                // 参考隐身药水：给自己上隐身效果，模型不可见；同时清空附近怪物对该玩家的索敌状态
                int duration = getInvisibleDurationTicks(player);
                player.addPotionEffect(new PotionEffect(Potion.invisibility.id, duration, 0));
                List list = player.getNearbyEntities(16.0F, 16.0F);
                if (list != null && !list.isEmpty())
                {
                    for (int i = 0; i < list.size(); i++)
                    {
                        Object o = list.get(i);
                        if (o instanceof EntityLivingBase && o != player)
                        {
                            LegendLivingData.clearTargetOf((EntityLivingBase) o, player);
                        }
                    }
                }
                break;
            }
        }
    }

    /** 怪物释放（携带技能，强度取自身 getSoulRingRateSum()） */
    public void applyByMob(EntityLivingBase target, EntityLivingBase thrower)
    {
        switch (this)
        {
            case WEB:
            {
                WorldServer world = thrower.getWorldServer();
                thrower.playSound("random.bow", 1.0F, 1.0F / (thrower.rand.nextFloat() * 0.4F + 0.8F));
                int count = Math.max(Math.round((float)LegendLivingData.getSoulRingRateSum(thrower) / 7f), 1);
                for (int i = 0; i < count ; i++) {
                    EntityThrowable entityThrowable = new EntityWeb(world, thrower);
                    byte lead = 10;
                    double var4 = target.getPredictedPosX((float)lead) - thrower.posX;
                    double var6 = target.posY + (double)target.getEyeHeight() - 1.100000023841858D - entityThrowable.posY;
                    double var8 = target.getPredictedPosZ((float)lead) - thrower.posZ;
                    float var10 = MathHelper.sqrt_double(var4 * var4 + var8 * var8) * 0.2F;
                    entityThrowable.setThrowableHeading(var4, var6 + (double)var10, var8, 0.8F, 0.0F);
                    thrower.worldObj.spawnEntityInWorld(entityThrowable);
                }
                break;
            }
            case FIRE:
            {
                // 弓箭+着火：朝目标发射带火的箭矢（复用 EntitySkeletonArcher 生成带火箭矢的逻辑）
                spawnFireArrows(thrower.getWorldServer(), thrower, target);
                break;
            }
            case EXPLOSION:
            {
                WorldServer world = thrower.getWorldServer();

                spawnLeadThrowable(new EntitySoulSkillFireball(world, thrower, true), target, thrower);
                break;
            }
            case TELEPORT:
            {
                WorldServer world = thrower.getWorldServer();

                spawnLeadThrowable(new EntityEnderPearl(world, thrower), target, thrower);
                break;
            }
            case HEALTH_ABSORB:
            {
                WorldServer world = thrower.getWorldServer();

                spawnLeadThrowable(new EntitySoulSkillHealthAbsorb(world, thrower), target, thrower);
                break;
            }
            case RECOVER:
            {

                addRecoverEffect(thrower);
                List list = thrower.getNearbyEntities(10, 10);
                if(list.size() > 0){
                    for(int i = 0; i < list.size(); i++){
                        if(isMob(list.get(i))){
                            EntityLivingBase entity = (EntityLivingBase)list.get(i);
                            addRecoverEffect(entity);
                        }
                    }
                }
                break;
            }
            case SLOWDOWN:
            {

                thrower.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, Math.max(Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 10f) * 20, 60), Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 10f)));
                int range = Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 5f) + 5;
                List list = thrower.getNearbyEntities(range, range);
                if(list.size() > 0){
                    for(int i = 0; i < list.size(); i++){
                        if(list.get(i) instanceof EntityPlayer){
                            EntityPlayer entity = (EntityPlayer)list.get(i);
                            entity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, Math.max(160 - Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 5f) * 20, 60), Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 10f)));
                        } else if(isMob(list.get(i))) {
                            EntityLivingBase entity = (EntityLivingBase) list.get(i);
                            entity.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, Math.max(Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 10f) * 20, 60), Math.round((float) LegendLivingData.getSoulRingRateSum(thrower) / 10f)));
                        }
                    }
                }
                break;
            }
            case INVISIBLE:
            {
                // 怪物隐身：自身进入隐身状态，渲染层依据 isInvisible 不再渲染模型、魂环与名称
                int duration = getInvisibleDurationTicks(thrower);
                thrower.addPotionEffect(new PotionEffect(Potion.invisibility.id, duration, 0));
                break;
            }
        }
    }

    /**
     * FIRE 魂技：发射带火的箭矢（弓箭+着火），玩家与怪物共用。
     * 复用现有的"生成带火箭矢"逻辑：ItemBow.onPlayerStoppedUsing 中火焰附魔的
     * "带 ItemArrow 的构造器 + setFire(100)"，以及 EntitySkeletonArcher.attackEntityWithRangedAttack
     * 的朝目标发射参数；箭命中实体时由 EntityArrow 自动点燃。
     * 玩家(target=null)按视线满蓄力发射，怪物传入被攻击者按弹道发射；
     * 伤害与箭数随施法者 getSoulRingRateSum() 增长，技能箭不可被拾取。
     */
    private static void spawnFireArrows(WorldServer world, EntityLivingBase shooter, EntityLivingBase target)
    {
        int rate = LegendLivingData.getSoulRingRateSum(shooter);
        int count = Math.max(Math.round(rate / 10f), 1);
        double damage = 2.0D + (double)rate / 5.0D;
        shooter.playSound("random.bow", 1.0F, 1.0F / (shooter.rand.nextFloat() * 0.4F + 0.8F));

        for (int i = 0; i < count; i++)
        {
            EntityArrow arrow;
            if (target == null)
            {
                // 等价 ItemBow 满蓄力(var6*2.0F 上限 2.0F)的朝向发射
                arrow = new EntityArrow(world, shooter, 2.0F, Item.arrowFlint, false);
            }
            else
            {
                // 与 EntitySkeletonArcher / EntitySkeleton 远程攻击同款参数
                arrow = new EntityArrow(world, shooter, target, 1.6F, (float)(14 - world.difficultySetting * 4), Item.arrowRustedIron, false);
            }
            arrow.setDamage(damage);
            arrow.setFire(100 + count * 20);
            arrow.canBePickedUp = 0;
            world.spawnEntityInWorld(arrow);
        }
    }

    private static void spawnLeadThrowable(EntityThrowable entityThrowable, EntityLivingBase target, EntityLivingBase thrower)
    {
        byte lead = 10;
        double var4 = target.getPredictedPosX((float)lead) - thrower.posX;
        double var6 = target.posY + (double)target.getEyeHeight() - 1.100000023841858D - entityThrowable.posY;
        double var8 = target.getPredictedPosZ((float)lead) - thrower.posZ;
        float var10 = MathHelper.sqrt_double(var4 * var4 + var8 * var8) * 0.2F;
        entityThrowable.setThrowableHeading(var4, var6 + (double)var10, var8, 0.8F, 0.0F);
        thrower.playSound("random.bow", 1.0F, 1.0F / (thrower.rand.nextFloat() * 0.4F + 0.8F));
        thrower.worldObj.spawnEntityInWorld(entityThrowable);
    }

    private static void addRecoverEffect(EntityLivingBase entityLivingBase)
    {
        entityLivingBase.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, Math.round((float)LegendLivingData.getSoulRingRateSum(entityLivingBase) / 10f)));
        entityLivingBase.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 200, Math.round((float)LegendLivingData.getSoulRingRateSum(entityLivingBase) / 25f)));
    }

    public static boolean isMob(Object e)
    {
        return (e instanceof EntityMob || e instanceof EntityBat || e instanceof EntityCubic);
    }
}
