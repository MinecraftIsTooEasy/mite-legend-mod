package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.soul.EnumProperties;
import net.minecraft.CreativeTabs;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EntityPlayer;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Slot;
import net.minecraft.SlotCrafting;
import net.minecraft.Translator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ItemBagua extends Item{
    public static final String[] subItems = new String[] {"pos1", "pos2", "pos3", "pos4", "pos5", "pos6", "pos7", "pos8"};
    public static final String[] emptyBaguaSlot = new String[] {"empty_bagua_slot_1", "empty_bagua_slot_2", "empty_bagua_slot_3", "empty_bagua_slot_4","empty_bagua_slot_5", "empty_bagua_slot_6", "empty_bagua_slot_7", "empty_bagua_slot_8",  "empty_bagua_slot_9"};
    public int level;
    public Icon[] subItemsIcons;

    public static Icon[] emptyBaguaSlotIcons;

    public Material effective_material;
    private final String textureName;

    public ItemBagua(int par1, Material material, int level, String texture)
    {
        super(par1, LegendInit.RESOURCE_PREFIX + texture, subItems.length);
        this.setMaterial(LegendMaterials.CHALCEDONY, material);
        this.effective_material = material;
        this.textureName = texture;
        this.setMaxStackSize(1);
        this.level = level;
    }

    public String getTextureName() { return this.textureName; }

    public String getUnlocalizedName(ItemStack par1ItemStack)
    {
        if (par1ItemStack == null)
        {
            return super.getUnlocalizedName();
        }
        else
        {
            int var2 = MathHelper.clamp_int(par1ItemStack.getItemSubtype(), 0, 7);
            return super.getUnlocalizedName() + "." + subItems[var2];
        }
    }

    /**
     * returns a list of items with the same ID, but different meta (eg: dye returns 16 items)
     */
    public void getSubItems(int par1, CreativeTabs par2CreativeTabs, List par3List)
    {
        for (int var4 = 0; var4 < 8; ++var4)
        {
            par3List.add(new ItemStack(par1, 1, var4));
        }
    }

    public Icon getIconFromSubtype(int par1)
    {
        int var2 = MathHelper.clamp_int(par1, 0, 7);
        return this.subItemsIcons[var2];
    }

    public void registerIcons(IconRegister par1IconRegister)
    {
        this.subItemsIcons = new Icon[subItems.length];
        emptyBaguaSlotIcons = new Icon[emptyBaguaSlot.length];

        for (int var2 = 0; var2 < subItemsIcons.length; ++var2)
        {
            this.subItemsIcons[var2] = par1IconRegister.registerIcon(LegendInit.RESOURCE_PREFIX + "bagua/" + this.getTextureName() + "_" + subItems[var2]);
        }

        for (int var2 = 0; var2 < emptyBaguaSlotIcons.length; ++var2)
        {
            emptyBaguaSlotIcons[var2] = par1IconRegister.registerIcon(LegendInit.RESOURCE_PREFIX + "bagua/" + emptyBaguaSlot[var2]);
        }
    }

    public void initialProperties(ItemStack itemStack){
        if(itemStack.stackTagCompound == null){
            itemStack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound nbtTagCompound = new NBTTagCompound();
        NBTTagList nbtTagList = new NBTTagList("properties");
        this.accourdingToSubtypeInitProperties(itemStack, nbtTagList);
        nbtTagCompound.setTag("properties", nbtTagList);
        itemStack.stackTagCompound.setCompoundTag("properties", nbtTagCompound);
    }

    public void accourdingToSubtypeInitProperties(ItemStack itemStack, NBTTagList nbtTagList)  {
        int subtype = itemStack.getItemSubtype();
        NBTTagCompound singleProperties = new NBTTagCompound();
        // 攻击     功力     暴击       暴击伤害       格挡      穿刺      闪避    命中
        switch (subtype){
            case 0:
                singleProperties.setString("prop",  EnumProperties.gemDamage.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 1:
                singleProperties.setString("prop",  EnumProperties.damagePower.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 2:
                singleProperties.setString("prop",  EnumProperties.crit.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 3:
                singleProperties.setString("prop",  EnumProperties.critDamage.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 4:
                singleProperties.setString("prop",  EnumProperties.parry.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 5:
                singleProperties.setString("prop",  EnumProperties.puncher.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 6:
                singleProperties.setString("prop",  EnumProperties.dodge.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
            case 7:
                singleProperties.setString("prop",  EnumProperties.accuracy.name());
                singleProperties.setInteger("value",  this.getRandomPropertiesBetweenMinMax());
                nbtTagList.appendTag(singleProperties);
                break;
        }
    }

    public final int getSingleProperty(ItemStack itemStack, EnumProperties  enumProperties)
    {
        NBTTagCompound nbtTagCompound = itemStack.stackTagCompound.getCompoundTag("properties");
        if(nbtTagCompound != null){
            NBTTagList  nbtTagList = nbtTagCompound.getTagList("properties");
            if(nbtTagList != null){
                for (int var3 = 0; var3 < nbtTagList.tagCount(); ++var3)
                {
                    NBTTagCompound var4 = (NBTTagCompound)nbtTagList.tagAt(var3);
                    if(var4.getString("prop").equals(enumProperties.name())){
                        return var4.getInteger("value");
                    }
                }
            }
        }
        return 0;
    }

    public static int generateDecreasingRandom(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        // 计算每个数值的权重（数值越大，权重越小）
        Map<Integer, Integer> weightMap = new HashMap<>();
        for (int i = min; i <= max; i++) {
            weightMap.put(i, max - i + 1); // 权重 = (max - value + 1)
        }

        // 计算总权重
        int totalWeight = weightMap.values().stream().mapToInt(Integer::intValue).sum();

        // 生成随机数并选择对应的数值
        Random random = new Random();
        int randomValue = random.nextInt(totalWeight) + 1; // 1~totalWeight

        int cumulativeWeight = 0;
        for (Map.Entry<Integer, Integer> entry : weightMap.entrySet()) {
            cumulativeWeight += entry.getValue();
            if (randomValue <= cumulativeWeight) {
                return entry.getKey();
            }
        }

        return min; // 默认返回最小值（理论上不会执行到这里）
    }

    public int getRandomPropertiesBetweenMinMax(){
        int min = this.getMinProperties();
        int max = (int) (this.getMaxProperties() * (1.25d - (double)LegendConfig.difficulty() * 0.25d));
        return generateDecreasingRandom(min, max);
    }

    public int getMinProperties(){
        return this.effective_material == Material.copper ? 6 : 1;
    }

    public int getMaxProperties(){
        return this.getRateValue(this.level + 1);
    }

    public int getRateValue(int level){
        return (int) (1 * Math.pow(level, 3) + 5 * (int)Math.pow(level, 2) + 10);
    }

    public void addInformation(ItemStack item_stack, EntityPlayer player, List info, boolean extended_info, Slot slot)
    {
        if(item_stack.stackTagCompound != null) {
            NBTTagCompound nbtTagCompound = item_stack.stackTagCompound.getCompoundTag("properties");
            if(nbtTagCompound != null){
                NBTTagList  nbtTagList = nbtTagCompound.getTagList("properties");
                if(nbtTagList != null){
                    for (int var3 = 0; var3 < nbtTagList.tagCount(); ++var3)
                    {
                        NBTTagCompound var4 = (NBTTagCompound)nbtTagList.tagAt(var3);
                        String name  = var4.getString("prop");
                        Integer value = var4.getInteger("value");
                        if(value > 0) {
                            if(name.equals(EnumProperties.gemDamage.name())){
                                info.add(EnumChatFormatting.LIGHT_GRAY + Translator.getFormatted("item.tooltip.bagua."+name, new Object[] {String.format("%.1f",value * 0.1f),  String.format("%.1f",this.getMinProperties() * 0.1f) , String.format("%.1f",this.getMaxProperties()* 0.1f)}));
                            } else {
                                info.add(EnumChatFormatting.LIGHT_GRAY + Translator.getFormatted("item.tooltip.bagua."+name, new Object[] {Integer.valueOf(value), this.getMinProperties(), this.getMaxProperties()}));
                            }
                        }
                    }
                }
            }
        }
        info.add(EnumChatFormatting.YELLOW + Translator.getFormatted("item.tooltip.bagua.limit." + this.level));
        if(slot instanceof SlotCrafting){
            info.add(EnumChatFormatting.YELLOW + Translator.getFormatted("item.tooltip.bagua.conbine"));
        }
    }
}
