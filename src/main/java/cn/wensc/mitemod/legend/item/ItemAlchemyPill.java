package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.Slot;
import net.minecraft.Translator;

import java.util.List;

/**
 * 照搬 OLD ItemAlchemyPill：P 属性界面槽位 9 的保命符，共 7 阶。
 */
public class ItemAlchemyPill extends Item {
    public static Icon slotIcon;

    public ItemAlchemyPill(int id) {
        super(id, LegendInit.RESOURCE_PREFIX + "alchemy_pill", 7);
        this.setMaterial(LegendMaterials.ALCHEMY);
        this.setUnlocalizedName("alchemy_pill");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setMaxStackSize(1);
    }

    @Override
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        slotIcon = register.registerIcon(LegendInit.RESOURCE_PREFIX + "slot_alchemy_pill");
    }

    @Override
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int meta = 0; meta < this.getNumSubtypes(); meta++) {
            list.add(new ItemStack(itemId, 1, meta));
        }
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        if (stack == null) return super.getUnlocalizedName();
        int meta = MathHelper.clamp_int(stack.getItemSubtype(), 0, this.getNumSubtypes());
        return super.getUnlocalizedName() + "." + meta;
    }

    /** 照搬 OLD ItemAlchemyPill.calcCooldownTime L51-57：meta0-4 为 5/4/3/2/1 小时，meta5 为 40 分钟，meta6 为 20 分钟。 */
    public int calcCooldownTime(ItemStack stack) {
        int meta = stack.getItemSubtype();
        if (meta < 5) {
            return (this.getNumSubtypes() - 2 - meta) * 3600;
        }
        return (this.getNumSubtypes() - meta) * 1200;
    }

    public String formatCooldownTime(int time) {
        int hour = time / 3600;
        int minute = (time - hour * 3600) / 60;
        int second = time - hour * 3600 - minute * 60;
        return String.format("%02d:%02d:%02d", hour, minute, second);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        info.add(EnumChatFormatting.LIGHT_GRAY + Translator.getFormatted("item.tooltip.pill_cooldown",
                new Object[]{this.formatCooldownTime(this.calcCooldownTime(stack))}));
    }
}
