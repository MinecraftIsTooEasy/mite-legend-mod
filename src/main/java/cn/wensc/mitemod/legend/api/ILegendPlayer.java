package cn.wensc.mitemod.legend.api;

import cn.wensc.mitemod.legend.inventory.LegendStorage;
import cn.wensc.mitemod.legend.soul.SoulRingSkillManager;

import java.util.List;

public interface ILegendPlayer {
    LegendStorage getLegendProperties();

    LegendStorage getLegendStorage();

    List<Integer> getLegendSoulRingTiers();

    void rebuildLegendSoulRings();

    int getLegendSoulRingYearSum();

    int[] getLegendAttributes();

    void applyLegendSync(int[] attributes, List<Integer> tiers, String skillState, byte stage, byte soulGrade, boolean syncTiers);

    String getLegendSkillState();

    void setLegendSkillState(String state);

    int castLegendSoulSkill();

    SoulRingSkillManager getSoulRingSkillManager();

    void openLegendPropertiesGui();

    byte getLegendStage();

    void setLegendStage(byte stage);

    byte getLegendSoulGrade();

    void setLegendSoulGrade(byte soulGrade);

    void startLegendAscension(boolean grade, int x, int y, int z, int meta);

    /** 保命符冷却（秒），照搬 OLD EntityPlayer.alchemyPillCoolTime。 */
    int getPillCooldownTime();

    void setPillCooldownTime(int time);

    /** 保命符触发后的无敌剩余 tick；当前环境无 OLD Potion.invincible，用同语义的计时器代替。 */
    int getPillInvincibleTicks();

    void setPillInvincibleTicks(int ticks);
}
