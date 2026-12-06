package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.CreativeTabs;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;

import java.util.List;

public class ItemGem extends Item {
    public static final String[] gemTypes = new String[] {"White", "Red", "Purple", "Aquamarine", "Green", "Yellow", "Pink", "Blue"};
    private Icon[] icons = new Icon[gemTypes.length];

    public ItemGem(int id) {
        super(id, LegendInit.RESOURCE_PREFIX + "gem/EquipGem_1Phase_White", gemTypes.length);
        this.setMaterial(Material.diamond);
        this.setUnlocalizedName("gem_1Phase");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        if (stack == null) return super.getUnlocalizedName();
        int meta = stack.getItemSubtype();
        if (meta < 0 || meta >= gemTypes.length) meta = 0;
        return super.getUnlocalizedName() + "." + gemTypes[meta];
    }

    @Override
    public void registerIcons(IconRegister register) {
        icons = new Icon[gemTypes.length];
        for (int i = 0; i < gemTypes.length; i++) {
            icons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + "gem/EquipGem_1Phase_" + gemTypes[i]);
        }
    }

    @Override
    public Icon getIconFromSubtype(int meta) {
        return icons[Math.max(0, Math.min(icons.length - 1, meta))];
    }

    @Override
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int meta = 0; meta < gemTypes.length; meta++) {
            list.add(new ItemStack(this, 1, meta));
        }
    }

    public double getAttributeValueWhenSacrificed(ItemStack itemStack) {
        return itemStack.getItemSubtype() == 0 ? 0.1D : 1D;
    }

    // 照搬 OLD ItemGem1Phase L35-113：宝石写入/校验的是玩家实体字段（raw），
    // 不是八卦+戒指合并后的 getter；两类数值只在最终展示/计算时由 getter 临时相加。
    private void addProperty(int subtype, net.minecraft.EntityPlayer player, int total) {
        ILegendAttributes a = (ILegendAttributes) player;
        switch (subtype) {
            case 0: a.setGemDamage(a.getRawGemDamage() + total * 0.1f); break;
            case 1: a.setDamagePower(a.getRawDamagePower() + total); break;
            case 2: a.setCrit(a.getRawCrit() + total); break;
            case 3: a.setCritDamage(a.getRawCritDamage() + total); break;
            case 4: a.setParry(a.getRawParry() + total); break;
            case 5: a.setPuncture(a.getRawPuncture() + total); break;
            case 6: a.setDodge(a.getRawDodge() + total); break;
            case 7: a.setAccuracy(a.getRawAccuracy() + total); break;
            default: break;
        }
    }

    private int getCurrentProperty(int subtype, net.minecraft.EntityPlayer player) {
        ILegendAttributes a = (ILegendAttributes) player;
        switch (subtype) {
            case 0: return net.minecraft.MathHelper.floor_float(a.getRawGemDamage() * 10f);
            case 1: return a.getRawDamagePower();
            case 2: return a.getRawCrit();
            case 3: return a.getRawCritDamage();
            case 4: return a.getRawParry();
            case 5: return a.getRawPuncture();
            case 6: return a.getRawDodge();
            case 7: return a.getRawAccuracy();
            default: return 0;
        }
    }

    private boolean checkCanAdd(int subtype, net.minecraft.EntityPlayer player, ItemStack stack, boolean ctrl) {
        ILegendPlayer lp = (ILegendPlayer) player;
        int value = (lp.getLegendStage() < 7 && lp.getLegendSoulGrade() < 7)
                ? (lp.getLegendStage() + 1) * (lp.getLegendSoulGrade() + 1) * 5 : Integer.MAX_VALUE;
        // OLD 还有体质大等级上限 (bodyStrengthBigLevel+1)*50，新环境无 bodyStrength，跳过
        if (getCurrentProperty(subtype, player) >= value) {
            player.addChatMessage(net.minecraft.Translator.getFormatted("gem.limit.stageGrade", new Object[]{value}));
            return false;
        }
        int distance = Math.min(value - getCurrentProperty(subtype, player), stack.stackSize);
        addProperty(subtype, player, ctrl ? distance : 1);
        player.causeBreakingItemEffect(this, player.inventory.currentItem);
        if (ctrl) {
            if (distance >= stack.stackSize) player.setHeldItemStack(null);
            else player.setHeldItemStack(stack.setStackSize(stack.stackSize - distance));
        } else {
            player.convertOneOfHeldItem(null);
        }
        return true;
    }

    @Override
    public boolean onItemRightClick(net.minecraft.EntityPlayer player, float partialTick, boolean ctrl) {
        ItemStack stack = player.getHeldItemStack();
        if (stack == null) return false;
        int subtype = stack.getItemSubtype();
        if (player.onServer()) return checkCanAdd(subtype, player, stack.copy(), ctrl);
        player.bobItem();
        return true;
    }

    @Override
    public void addInformation(ItemStack stack, net.minecraft.EntityPlayer player, List info, boolean extended, net.minecraft.Slot slot) {
        if (extended) {
            info.add("");
            info.add(net.minecraft.EnumChatFormatting.BLUE + net.minecraft.Translator.getFormatted("item.tooltip.attributeGem.ctrl"));
            if (stack != null) {
                int subtype = stack.getItemSubtype();
                String attr;
                switch (subtype) {
                    case 0: attr = "attribute.name.generic.baseDamage"; break;
                    case 1: attr = "attribute.name.generic.damagePower"; break;
                    case 2: attr = "attribute.name.generic.crit"; break;
                    case 3: attr = "attribute.name.generic.critDamage"; break;
                    case 4: attr = "attribute.name.generic.parry"; break;
                    case 5: attr = "attribute.name.generic.puncture"; break;
                    case 6: attr = "attribute.name.generic.dodge"; break;
                    case 7: attr = "attribute.name.generic.accuracy"; break;
                    default: attr = null; break;
                }
                if (attr != null) {
                    info.add(net.minecraft.EnumChatFormatting.LIGHT_PURPLE + net.minecraft.Translator.getFormatted("item.tooltip.attributeGem",
                            new Object[]{net.minecraft.I18n.getString(attr), this.getAttributeValueWhenSacrificed(stack)}));
                }
            }
        }
        super.addInformation(stack, player, info, extended, slot);
    }
}
