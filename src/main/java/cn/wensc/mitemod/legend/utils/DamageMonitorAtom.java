package cn.wensc.mitemod.legend.utils;

public class DamageMonitorAtom {
    public byte type; // -1 闪避 0普通 1暴击 2格挡 3暴击格挡
    public float amount;
    public int timer;
    public int offset;

    public DamageMonitorAtom(byte type, float amount, int timer, int offset) {
        this.type = type;
        this.amount = amount;
        this.timer = timer;
        this.offset = offset;
    }
}
