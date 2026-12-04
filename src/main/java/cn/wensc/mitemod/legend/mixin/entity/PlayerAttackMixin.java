package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import net.minecraft.EnchantmentDamage;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntitySkeleton;
import net.minecraft.EnumLevelBonus;
import net.minecraft.Item;
import net.minecraft.Material;
import net.minecraft.Skill;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(EntityPlayer.class)
public abstract class PlayerAttackMixin {

    /**
     * 照搬 OLD EntityPlayer.calcRawMeleeDamageVs(Entity,boolean,boolean)：
     * 基础伤害用 getCurrentRawDamage()（attackDamage + 攻击宝石 gemDamage + 魂环），
     * 而不是原版只读 attackDamage 属性。
     */
    @Overwrite
    public float calcRawMeleeDamageVs(Entity target, boolean critical, boolean suspended_in_liquid) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        float damage = ((ILegendAttributes) player).getCurrentRawDamage();

        if (damage <= 0.0F) {
            return 0.0F;
        } else {
            float enchantment_modifiers = 0.0F;

            if (target == null || target instanceof EntityLivingBase) {
                enchantment_modifiers = EnchantmentDamage.getDamageModifiers(player.getHeldItemStack(), (EntityLivingBase) target);
            }

            if (damage > 0.0F || enchantment_modifiers > 0.0F) {
                if (critical && damage > 0.0F) {
                    damage *= 1.5F;
                }

                if (player.getLevelModifier(EnumLevelBonus.MELEE_DAMAGE) < 0.0F
                        || !player.worldObj.areSkillsEnabled()
                        || player.hasSkill(Skill.FIGHTING)) {
                    damage *= 1.0F + player.getLevelModifier(EnumLevelBonus.MELEE_DAMAGE);
                }

                Item held_item = player.getHeldItemStack() == null ? null : player.getHeldItemStack().getItem();

                if (held_item != null) {
                    if (target instanceof EntityLivingBase && ((EntityLivingBase) target).isEntityUndead() && held_item.hasMaterial(Material.silver)) {
                        damage *= 1.25F;
                    }

                    if (target instanceof EntitySkeleton && (held_item instanceof net.minecraft.ItemCudgel || held_item instanceof net.minecraft.ItemWarHammer)) {
                        damage *= 2.0F;
                    }
                }

                damage += enchantment_modifiers;

                if (suspended_in_liquid && damage > 1.0F) {
                    damage = 1.0F + (damage - 1.0F) * 0.5F;
                }
            }

            return damage;
        }
    }
}
