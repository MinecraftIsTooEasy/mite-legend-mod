package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import cn.wensc.mitemod.legend.soul.EnumSoulRing;
import net.minecraft.CreativeTabs;
import cn.wensc.mitemod.legend.soul.SoulRingSkillType;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import net.minecraft.EntityPlayer;

import java.util.List;
import java.util.Random;

public class ItemSoulRing extends Item{
    public static Icon []slot_icon = new Icon[EnumSoulRing.values().length];
    private static final Random rng = new Random();

    public ItemSoulRing(int par1) {
        super(par1, LegendInit.RESOURCE_PREFIX + "soulRing/soul_ring_", EnumSoulRing.values().length);
        this.setMaterial(LegendMaterials.SOUL);
        this.setUnlocalizedName("soul_ring");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setMaxStackSize(1);
        this.setCraftingDifficultyAsComponent(25.0F);
    }

    public Icon getIconFromSubtype(int par1)
    {
        int var2 = MathHelper.clamp_int(par1, 0, EnumSoulRing.values().length);
        return slot_icon[var2];
    }

    @Override
    public void registerIcons(IconRegister par1IconRegister) {
        super.registerIcons(par1IconRegister);
        for (int i = 0; i < EnumSoulRing.values().length; i++) {
            slot_icon[i] = par1IconRegister.registerIcon(LegendInit.RESOURCE_PREFIX + "soulRing/soul_ring_" + i);
        }
    }

    /**
     * 读取魂环所携带的技能 id（存于物品 NBT）。
     * 若不存在则随机分配一种并写回，保证每个年限档的魂环都能携带任意技能。
     */
    public static int getRingSkillId(ItemStack itemStack)
    {
        if (itemStack == null)
        {
            return -1;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag == null)
        {
            tag = new NBTTagCompound();
            itemStack.setTagCompound(tag);
        }
        if (!tag.hasKey("RingSkillId"))
        {
            tag.setInteger("RingSkillId", rng.nextInt(SoulRingSkillType.values().length));
        }
        return tag.getInteger("RingSkillId");
    }

    /** 显式写入魂环 NBT 中的技能类型（创造模式枚举 / 特定注入时使用，避免随机分配） */
    public static void setRingSkillId(ItemStack itemStack, int skillId)
    {
        if (itemStack == null)
        {
            return;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag == null)
        {
            tag = new NBTTagCompound();
            itemStack.setTagCompound(tag);
        }
        tag.setInteger("RingSkillId", skillId);
    }

    /** 取出每枚碎片合成魂环时强制重随机技能；升级产物（带技能等级）沿用原有技能。 */
    public static void rollRandomRingSkill(ItemStack itemStack)
    {
        if (getRingSkillLevel(itemStack) > 0)
        {
            return;
        }
        setRingSkillId(itemStack, rng.nextInt(SoulRingSkillType.values().length));
    }

    /** 是否已确定技能（NBT 中存在 RingSkillId）。只读，不触发随机分配。 */
    public static boolean hasRingSkillId(ItemStack itemStack)
    {
        if (itemStack == null)
        {
            return false;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        return tag != null && tag.hasKey("RingSkillId");
    }

    /** 只读读取已确定的技能 id（不触发随机分配）；无记录返回 -1 */
    public static int peekRingSkillId(ItemStack itemStack)
    {
        if (itemStack == null)
        {
            return -1;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        return tag != null && tag.hasKey("RingSkillId") ? tag.getInteger("RingSkillId") : -1;
    }

    /** 读取魂环 NBT 中的技能等级（用于递减冷却）；无记录视为 0 */
    public static int getRingSkillLevel(ItemStack itemStack)
    {
        if (itemStack == null)
        {
            return 0;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        return tag != null && tag.hasKey("RingSkillLevel") ? tag.getInteger("RingSkillLevel") : 0;
    }

    /** 写入魂环 NBT 中的技能等级 */
    public static void setRingSkillLevel(ItemStack itemStack, int level)
    {
        if (itemStack == null)
        {
            return;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag == null)
        {
            tag = new NBTTagCompound();
            itemStack.setTagCompound(tag);
        }
        tag.setInteger("RingSkillLevel", Math.max(0, level));
    }

    /** 某年限档魂环的技能等级上限（受年限控制）：百年(tier0)=1，千年(tier1)=2，万年(tier2)=3……即 tier+1 */
    public static int maxSkillLevel(int tier)
    {
        return tier + 1;
    }

    /** 读取魂环 NBT 中存储的技能冷却（秒）；无记录视为 0（就绪） */
    public static int getRingSkillCD(ItemStack itemStack)
    {
        if (itemStack == null)
        {
            return 0;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag == null || !tag.hasKey("RingSkillCD"))
        {
            return 0;
        }
        return tag.getInteger("RingSkillCD");
    }

    /** 写入魂环 NBT 中的技能冷却（秒），最小值 0 */
    public static void setRingSkillCD(ItemStack itemStack, int cd)
    {
        if (itemStack == null)
        {
            return;
        }
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag == null)
        {
            tag = new NBTTagCompound();
            itemStack.setTagCompound(tag);
        }
        tag.setInteger("RingSkillCD", Math.max(0, cd));
    }

    /**
     * 创造模式物品栏枚举：把"每种年限魂环 × 每种魂技"的全部组合都列出来。
     * 与附魔书/药水同理——meta(subtype)只表示年限档，技能靠 NBT 子码(RingSkillId)承载，
     * 因此同一年限档能长出多种带不同技能的魂环，玩家在创造栏可直接取用指定组合。
     */
    public void getSubItems(int par1, CreativeTabs par2CreativeTabs, List par3List)
    {
        for (int tier = 0; tier < EnumSoulRing.values().length; ++tier)
        {
            for (int s = 0; s < SoulRingSkillType.values().length; ++s)
            {
                ItemStack stack = new ItemStack(par1, 1, tier);
                setRingSkillId(stack, s);
                par3List.add(stack);
            }
        }
    }

    public String getUnlocalizedName(ItemStack par1ItemStack)
    {
        if (par1ItemStack == null)
        {
            return super.getUnlocalizedName();
        }
        else
        {
            int var2 = MathHelper.clamp_int(par1ItemStack.getItemSubtype(), 0, this.getNumSubtypes());
            return super.getUnlocalizedName() + "." + var2;
        }
    }

    public void addInformation(ItemStack item_stack, EntityPlayer player, List info, boolean extended_info, Slot slot)
    {
        if (!hasRingSkillId(item_stack))
        {
            info.add(EnumChatFormatting.GRAY + "技能：制作后随机确定");
            return;
        }
        int id = getRingSkillId(item_stack);
        SoulRingSkillType type = SoulRingSkillType.getById(id);
        if (type != null)
        {
            int level = getRingSkillLevel(item_stack);
            int maxLevel = maxSkillLevel(item_stack.getItemSubtype());
            info.add(EnumChatFormatting.GOLD + "技能：" + type.displayName);
            info.add(EnumChatFormatting.GRAY + "技能等级：" + level + "/" + maxLevel);
            int cd = SoulRingSkillType.getRingCooldown(level, type.cooldownSeconds);
            info.add(EnumChatFormatting.GRAY + "冷却：" + cd + "s");
        }
    }
}
