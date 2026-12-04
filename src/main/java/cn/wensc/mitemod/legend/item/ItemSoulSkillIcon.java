package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.soul.SoulRingSkillType;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.Material;

/** 照搬 OLD ItemSoulSkillIcon：把 8 个魂技图标注册进物品图集，仅供 HUD renderItemIntoGUI 用 */
public class ItemSoulSkillIcon extends Item {
    public static Icon[] skillIcons = new Icon[SoulRingSkillType.values().length];

    public ItemSoulSkillIcon(int id) {
        super(id, Material.iron, LegendInit.RESOURCE_PREFIX + "soulRing/soul_ring_");
    }

    @Override
    public void registerIcons(IconRegister register) {
        for (int i = 0; i < SoulRingSkillType.values().length; i++) {
            skillIcons[i] = register.registerIcon(LegendInit.RESOURCE_PREFIX + SoulRingSkillType.values()[i].getIconRegisterName());
        }
    }

    @Override
    public Icon getIconFromSubtype(int meta) {
        int idx = Math.max(0, Math.min(skillIcons.length - 1, meta));
        return skillIcons[idx];
    }
}
