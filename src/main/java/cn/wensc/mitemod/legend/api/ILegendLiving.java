package cn.wensc.mitemod.legend.api;

import cn.wensc.mitemod.legend.utils.DamageMonitorAtom;

import java.util.List;

public interface ILegendLiving {
    List<DamageMonitorAtom> getDamageMonitor();

    void addDamageMonitor(DamageMonitorAtom atom);

    void initializeLegendSpawnAttributes();
}
