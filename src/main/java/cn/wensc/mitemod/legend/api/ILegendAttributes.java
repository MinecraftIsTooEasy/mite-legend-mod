package cn.wensc.mitemod.legend.api;

import cn.wensc.mitemod.legend.soul.EnumProperties;
import net.minecraft.ItemStack;

public interface ILegendAttributes {
    int getPropertiesRingLevel();

    int getPropertyByBagua(ItemStack itemStack, EnumProperties prop);

    float getCurrentRawDamage();

    float getGemDamage();
    int getDamagePower();
    int getCrit();
    int getCritDamage();
    int getParry();
    int getPuncture();
    int getDodge();
    int getAccuracy();

    void setGemDamage(float value);
    void setDamagePower(int value);
    void setCrit(int value);
    void setCritDamage(int value);
    void setParry(int value);
    void setPuncture(int value);
    void setDodge(int value);
    void setAccuracy(int value);

    void addAllAttributeDependsOnRate(int rate);

    // OLD PacketEntityLivingBaseAttribute 传的是未加词条/戒指系数的原始字段值
    float getRawGemDamage();
    int getRawDamagePower();
    int getRawCrit();
    int getRawCritDamage();
    int getRawParry();
    int getRawPuncture();
    int getRawDodge();
    int getRawAccuracy();
}
