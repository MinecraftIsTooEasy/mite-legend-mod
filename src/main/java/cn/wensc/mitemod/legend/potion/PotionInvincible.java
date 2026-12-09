package cn.wensc.mitemod.legend.potion;

import moddedmite.rustedironcore.api.util.PotionExtend;

/** 照搬 OLD PotionInvincible（L1-25）：空壳药水，无敌效果在 setHealth 锁血处实现。
 *  用 RIC 的 PotionExtend（public 构造器）代替直接 extends Potion，避免依赖 accesswidener。 */
public class PotionInvincible extends PotionExtend {
    public PotionInvincible(int id, boolean bad, int color) {
        super(id, bad, color);
    }

    @Override
    public boolean isInstant() {
        return true;
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration >= 1;
    }
}
