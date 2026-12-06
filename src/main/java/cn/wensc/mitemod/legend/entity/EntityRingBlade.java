package cn.wensc.mitemod.legend.entity;

import cn.wensc.mitemod.legend.item.ItemRingBlade;
import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentDamage;
import net.minecraft.EnchantmentHelper;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.Vec3;
import net.minecraft.World;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class EntityRingBlade extends Entity {
    public static final int SPAWN_TYPE = 701;
    public static final int LIFETIME_TICKS = 30;
    public static final int HIT_INTERVAL_TICKS = 6;
    public static final float CUT_DAMAGE = 8.0F;
    public static final int SEGMENT_COUNT = 5;
    public static final float MIN_HIT_DAMAGE = 1.0F;
    public static final int IMMOBILIZE_TICKS = 30;
    public static final int IMMOBILIZE_AMPLIFIER = 5;

    private static final double CUT_RADIUS = 1.6D;
    private static final double CUT_HALF_HEIGHT = 1.1D;
    private static final double THROW_DISTANCE = 2.5D;
    private static final double MIN_THROW_DISTANCE = 0.5D;
    private static final double RAY_STEP = 0.25D;
    private static final double GROUND_CLEARANCE = 0.6D;
    private static final double CEILING_CLEARANCE = 0.6D;
    private static final double MAX_RISE_ABOVE_EYES = 3.0D;

    private EntityPlayer owner;
    private ItemStack weapon;
    private float baseDamage;
    private final Map<Integer, Integer> lastHitTick = new HashMap<>();
    private int watcherMaterial;
    private int age;

    public EntityRingBlade(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
        this.noClip = true;
        this.ignoreFrustumCheck = true;
        this.forceSpawn = true;
    }

    public EntityRingBlade(World world, EntityPlayer owner) {
        this(world);
        this.owner = owner;
        ItemStack held = owner.getHeldItemStack();
        this.weapon = held != null ? held.copy() : null;
        int materialIndex = this.weapon != null && this.weapon.getItem() instanceof ItemRingBlade
                ? ((ItemRingBlade) this.weapon.getItem()).getMaterialIndex() : 0;
        this.dataWatcher.updateObject(this.watcherMaterial, Integer.valueOf(materialIndex));
        this.baseDamage = owner.calcRawMeleeDamageVs(null, false, false);
        if (this.baseDamage <= 0.0F) {
            this.baseDamage = CUT_DAMAGE;
        }

        Vec3 look = owner.getLookVec();
        double eyeX = owner.posX;
        double eyeY = owner.getEyePosY();
        double eyeZ = owner.posZ;
        double distance = THROW_DISTANCE;
        double x;
        double y;
        double z;

        while (true) {
            x = eyeX + look.xCoord * distance;
            y = eyeY + look.yCoord * distance;
            z = eyeZ + look.zCoord * distance;
            if (distance <= MIN_THROW_DISTANCE || !isSolidBlock(world, x, y, z)) break;
            distance -= RAY_STEP;
        }

        int bx = MathHelper.floor_double(x);
        int bz = MathHelper.floor_double(z);
        int eyeBlockY = MathHelper.floor_double(eyeY);
        int groundY = findGroundY(world, bx, bz, eyeBlockY);
        int ceilingY = findCeilingY(world, bx, bz, eyeBlockY);

        double minY = Math.min((double) groundY + GROUND_CLEARANCE, (double) world.getActualHeight() - 2.0D);
        double maxY = Math.min((double) ceilingY - CEILING_CLEARANCE, (double) world.getActualHeight() - 2.0D);
        maxY = Math.min(maxY, eyeY + MAX_RISE_ABOVE_EYES);
        if (maxY < minY) maxY = minY;

        y = Math.max(minY, Math.min(maxY, y));
        if (isSolidBlock(world, x, y, z)) {
            y = Math.min(maxY, (double) (MathHelper.floor_double(y) + 1) + 0.1D);
        }

        this.setPosition(x, y, z);
        this.rotationYaw = owner.rotationYaw;
    }

    public EntityRingBlade(World world, double x, double y, double z) {
        this(world);
        this.setPosition(x, y, z);
    }

    private static boolean isSolidBlock(World world, double x, double y, double z) {
        return isSolidBlock(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
    }

    private static boolean isSolidBlock(World world, int bx, int by, int bz) {
        if (by < 0 || by >= world.getActualHeight()) return false;
        Block block = Block.getBlock(world.getBlockId(bx, by, bz));
        return block != null && block.blockMaterial.isSolid();
    }

    private static int findGroundY(World world, int bx, int bz, int fromY) {
        for (int y = Math.min(fromY, world.getActualHeight() - 1); y > 0; --y) {
            if (isSolidBlock(world, bx, y, bz)) return y + 1;
        }
        return 1;
    }

    private static int findCeilingY(World world, int bx, int bz, int fromY) {
        for (int y = Math.max(fromY, 0); y < world.getActualHeight(); ++y) {
            if (isSolidBlock(world, bx, y, bz)) return y;
        }
        return world.getActualHeight();
    }

    @Override
    public void entityInit() {
        this.watcherMaterial = this.dataWatcher.getNextAvailableId();
        this.dataWatcher.addObject(this.watcherMaterial, Integer.valueOf(0));
    }

    @Override
    public boolean canCatchFire() {
        return false;
    }

    @Override
    public boolean isHarmedByFire() {
        return false;
    }

    @Override
    public boolean isHarmedByLava() {
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        ++this.age;
        if (this.owner != null && this.owner.isDead) {
            this.setDead();
            return;
        }
        if (this.age > LIFETIME_TICKS) {
            this.setDead();
            return;
        }
        if (this.onServer()) {
            this.cutNearbyEntities();
        }
    }

    private void cutNearbyEntities() {
        AxisAlignedBB area = this.boundingBox.expand(CUT_RADIUS, CUT_HALF_HEIGHT, CUT_RADIUS);
        List targets = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
        Iterator iterator = targets.iterator();

        while (iterator.hasNext()) {
            EntityLivingBase target = (EntityLivingBase) iterator.next();
            if (target == null || target.isDead
                    || (this.owner != null && !this.owner.isDead
                        && (target == this.owner || this.owner.isOnSameTeam(target)))) {
                continue;
            }

            Integer entityId = Integer.valueOf(target.entityId);
            Integer lastTick = this.lastHitTick.get(entityId);
            if (lastTick != null && this.age - lastTick.intValue() < HIT_INTERVAL_TICKS) continue;

            double dx = target.posX - this.posX;
            double dz = target.posZ - this.posZ;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            double verticalDistance = Math.abs(target.posY + (double) (target.height * 0.5F) - this.posY);
            double reach = CUT_RADIUS + (double) (target.width * 0.5F);
            if (horizontalDistance > reach
                    || verticalDistance > CUT_HALF_HEIGHT + (double) (target.height * 0.5F)) {
                continue;
            }

            float damage = this.baseDamage / (float) SEGMENT_COUNT;
            float enchantmentBonus = EnchantmentDamage.getDamageModifiers(this.weapon, target)
                    - EnchantmentDamage.getDamageModifiers(this.weapon, (EntityLivingBase) null);
            damage = Math.max(MIN_HIT_DAMAGE, damage + enchantmentBonus);

            int fireAspect = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect, this.weapon);
            int knockback = EnchantmentHelper.getEnchantmentLevel(Enchantment.knockback, this.weapon);
            DamageSource source = this.owner != null && !this.owner.isDead
                    ? DamageSource.causeThrownDamage(this, this.owner)
                    : DamageSource.causeThrownDamage(this, this);
            EntityDamageResult result = target.attackEntityFrom(new Damage(source, damage).setFireAspect(fireAspect > 0));
            boolean affected = result != null && result.entityWasNegativelyAffected();
            if (!affected) continue;

            if (fireAspect > 0) target.setFire(fireAspect * 4);
            if (knockback > 0) {
                double kx = target.posX - this.posX;
                double kz = target.posZ - this.posZ;
                double kd = Math.sqrt(kx * kx + kz * kz);
                if (kd > 0.0D) {
                    target.addVelocity((kx / kd) * (double) knockback * 0.5D, 0.1D,
                            (kz / kd) * (double) knockback * 0.5D);
                }
            }

            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, IMMOBILIZE_TICKS, IMMOBILIZE_AMPLIFIER));
            target.motionX = 0.0D;
            target.motionY = 0.0D;
            target.motionZ = 0.0D;
            this.lastHitTick.put(entityId, Integer.valueOf(this.age));
        }
    }

    public int getMaterialIndex() {
        return this.dataWatcher.getWatchableObjectInt(this.watcherMaterial);
    }

    public float getSpinAngle(float partialTick) {
        return ((float) this.age + partialTick) * 36.0F;
    }

    public float getScale(float partialTick) {
        float progress = ((float) this.age + partialTick) / (float) LIFETIME_TICKS;
        float fade = Math.min(progress * 6.0F, (1.0F - progress) * 6.0F);
        return Math.max(0.1F, Math.min(1.0F, fade));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
    }
}
