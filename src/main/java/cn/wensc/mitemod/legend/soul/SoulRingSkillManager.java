package cn.wensc.mitemod.legend.soul;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.item.ItemSoulRing;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 魂环技能运行态管理（与实体解耦的纯逻辑层）。
 *
 * 重要设计：
 *  - 技能类型（SkillId）与冷却（SkillCD）都存储在【魂环物品自身的 NBT】中，
 *    而非玩家 NBT。因此魂环可随时插拔，CD 随魂环本体带走/恢复。
 *  - 本管理器不持有任何权威状态，仅提供"读取魂环 NBT / 递减 / 施放 / 汇总"
 *    的纯逻辑，并负责把展示数据同步到客户端（DataWatcher 仅为渲染镜像）。
 *
 * 数据流：
 *  - 插入/拔出魂环 → SlotSoulRing.onSlotChanged → 重建魂环属性集合
 *  - 每 20 tick     → tickCooldowns() 递减各装备魂环 NBT 中的冷却
 *  - 按技能键       → castFirstReady() 施放第一个就绪的魂环技能并写回其 NBT 冷却
 *  - HUD / P 界面   → getHudEntries()（客户端读 DataWatcher 镜像，服务端读真实 NBT）
 */
public class SoulRingSkillManager
{
    /** OLD 的 MITEConstant.SOUL_RING_SLOT_START / COUNT（标准 MITE jar 无此字段，照搬常量值） */
    public static final int SOUL_RING_SLOT_START = 11;
    public static final int SOUL_RING_SLOT_COUNT = 7;

    /** HUD / P 界面条目 */
    public static final class Entry
    {
        public final int slot;          // 本地槽位下标 0..COUNT-1
        public final int skillId;       // SoulRingSkillType 的 id
        public final int cdRemaining;   // 剩余冷却（秒）
        public final int cdMax;         // 冷却上限（秒）

        public Entry(int slot, int skillId, int cdRemaining, int cdMax)
        {
            this.slot = slot;
            this.skillId = skillId;
            this.cdRemaining = cdRemaining;
            this.cdMax = cdMax;
        }
    }

    private final EntityPlayer player;
    /** 当前激活的魂环技能本地槽位下标；-1 表示未选择（施法时退回"第一个就绪"） */
    private int activeSlot = -1;
    private String cachedState;
    private List<Entry> cachedEntries = List.of();

    public SoulRingSkillManager(EntityPlayer player)
    {
        this.player = player;
    }

    public int getActiveSlot()
    {
        return activeSlot;
    }

    public void setActiveSlot(int slot)
    {
        activeSlot = slot;
    }

    /** 取得已装备（带技能）的魂环本地槽位列表（按下标升序） */
    private List<Integer> getEquippedSlots()
    {
        List<Integer> equipped = new ArrayList<Integer>();
        for (int i = 0; i < SOUL_RING_SLOT_COUNT; i++)
        {
            if (getSkillIdForLocalSlot(i) >= 0)
            {
                equipped.add(i);
            }
        }
        return equipped;
    }

    /**
     * 非循环切换激活项（Alt+滚轮）：
     *  - dir=+1 向更高槽（更靠后）移动，到【最后一个】即停（不回绕）；
     *  - dir=-1 向更低槽（更靠前）移动，到【第一个】即停（不回绕）；
     *  - 未选择时第一次滚动从第一个开始。
     */
    public void stepActiveSlot(int dir)
    {
        List<Integer> equipped = getEquippedSlots();
        if (equipped.isEmpty())
        {
            activeSlot = -1;
            return;
        }
        int idx = equipped.indexOf(activeSlot);
        if (idx < 0)
        {
            // 未选择或指向已失效的槽：从第一个开始
            activeSlot = equipped.get(0);
            pushStateIfServer();
            return;
        }
        int next = idx + dir;
        if (next < 0)
        {
            next = 0;
        }
        else if (next >= equipped.size())
        {
            next = equipped.size() - 1;
        }
        activeSlot = equipped.get(next);
        pushStateIfServer();
    }

    /**
     * 增/删魂环后校正激活项（仅服务端调用）：
     *  - 当前激活槽被移除 → 迁移到"下一个更高槽"，无更高槽则取最后一个；
     *  - 列表为空 → 置 -1（未选择）。
     */
    public void validateActiveSlot()
    {
        List<Integer> equipped = getEquippedSlots();
        if (equipped.isEmpty())
        {
            if (activeSlot != -1)
            {
                activeSlot = -1;
                pushStateIfServer();
            }
            return;
        }
        if (activeSlot < 0 || !equipped.contains(activeSlot))
        {
            if (activeSlot < 0)
            {
                return; // 从未选择：保持 -1，不影响 first-ready 行为
            }
            int removed = activeSlot;
            int candidate = -1;
            for (int e : equipped)
            {
                if (e > removed)
                {
                    candidate = e;
                    break;
                }
            }
            if (candidate < 0)
            {
                candidate = equipped.get(equipped.size() - 1);
            }
            activeSlot = candidate;
            pushStateIfServer();
        }
    }

    /** 服务端：把当前状态（含激活项）推送到 DataWatcher，供客户端渲染镜像 */
    private void pushStateIfServer()
    {
        if (!player.worldObj.isRemote)
        {
            ((ILegendPlayer) player).setLegendSkillState(buildStateString());
        }
    }

    /** 取得某本地槽位中的魂环物品（非魂环返回 null） */
    private ItemStack getRingStack(int localSlot)
    {
        int invSlot = SOUL_RING_SLOT_START + localSlot;
        ItemStack stack = ((ILegendPlayer) player).getLegendProperties().getStackInSlot(invSlot);
        if (stack != null && stack.getItem() instanceof ItemSoulRing)
        {
            return stack;
        }
        return null;
    }

    /** 读取某本地槽位魂环所携带的技能 id（魂环 NBT），无环返回 -1 */
    public int getSkillIdForLocalSlot(int localSlot)
    {
        ItemStack stack = getRingStack(localSlot);
        if (stack == null)
        {
            return -1;
        }
        return ItemSoulRing.getRingSkillId(stack);
    }

    /** 读取某本地槽位魂环当前的技能冷却（秒，存于魂环 NBT），无环返回 0 */
    public int getCooldownSeconds(int localSlot)
    {
        ItemStack stack = getRingStack(localSlot);
        if (stack == null)
        {
            return 0;
        }
        return ItemSoulRing.getRingSkillCD(stack);
    }

    /** 每 20 tick：递减每个已装备魂环 NBT 中的冷却（拔出即暂停、插入即续算）。复用通用逻辑 */
    public boolean tickCooldowns()
    {
        boolean changed = false;
        for (int slot = 0; slot < SOUL_RING_SLOT_COUNT; slot++) {
            changed |= SoulRingSkillType.tickRingCooldown(getRingStack(slot));
        }
        return changed;
    }

    /** 施放第一个就绪（NBT 冷却 {@code <= 0}）的魂环技能，返回 skillId，无可用返回 -1。复用通用逻辑 */
    public int castFirstReady()
    {
        return SoulRingSkillType.castFirstReadyRing(getRingStacks(), player, null);
    }

    /** 施放当前激活的魂环技能；未选择激活项时退回"第一个就绪"，保持旧行为 */
    public int castActive()
    {
        if (activeSlot < 0)
        {
            return castFirstReady();
        }
        ItemStack stack = getRingStack(activeSlot);
        if (stack == null)
        {
            activeSlot = -1;
            return castFirstReady();
        }
        return SoulRingSkillType.castStack(stack, player, null);
    }

    /** 汇总当前已装备（带技能）的魂环物品堆叠，供通用逻辑统一处理 */
    private List<ItemStack> getRingStacks()
    {
        List<ItemStack> list = new ArrayList<ItemStack>();
        for (int i = 0; i < SOUL_RING_SLOT_COUNT; i++)
        {
            ItemStack s = getRingStack(i);
            if (s != null)
            {
                list.add(s);
            }
        }
        return list;
    }

    /** 服务端：基于魂环 NBT 构建同步字符串 "localSlot|skillId|cd;..."（客户端仅作渲染镜像） */
    public String buildStateString()
    {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SOUL_RING_SLOT_COUNT; i++)
        {
            ItemStack stack = getRingStack(i);
            if (stack != null)
            {
                int skillId = ItemSoulRing.getRingSkillId(stack);
                if (skillId >= 0)
                {
                    if (sb.length() > 0)
                    {
                        sb.append(";");
                    }
                    SoulRingSkillType type = SoulRingSkillType.getById(skillId);
                    // 真实冷却上限 = 按技能等级递减后的实际值，隐身技能额外叠加 BUFF 时间（与施法写入环 NBT 的一致），否则 HUD 比例/起始位置错位
                    int max = type != null ? type.getEffectiveCooldown(ItemSoulRing.getRingSkillLevel(stack), player) : 0;
                    sb.append(i).append("|").append(skillId).append("|").append(ItemSoulRing.getRingSkillCD(stack)).append("|").append(max);
                }
            }
        }
        // 末尾附带当前激活槽（以 '~' 分隔，便于登录/增删后同步到客户端）
        String state = sb.toString() + "~" + activeSlot;
        // DataWatcher 字符串上限（与服务端读取侧一致），超长时丢弃冷却细节，仅保留槽位与技能 id 以免越界报错
        if (state.length() > 1024)
        {
            StringBuilder compact = new StringBuilder();
            for (int i = 0; i < SOUL_RING_SLOT_COUNT; i++)
            {
                ItemStack stack = getRingStack(i);
                if (stack != null)
                {
                    int skillId = ItemSoulRing.getRingSkillId(stack);
                    if (skillId >= 0)
                    {
                        if (compact.length() > 0)
                        {
                            compact.append(";");
                        }
                        compact.append(i).append("|").append(skillId);
                    }
                }
            }
            state = compact.toString() + "~" + activeSlot;
        }
        return state;
    }

    /** HUD 和属性栏共享解析结果，只有收到不同的技能状态时才重新解析。 */
    private List<Entry> getClientEntries()
    {
        String state = ((ILegendPlayer) player).getLegendSkillState();
        if (!java.util.Objects.equals(state, cachedState)) {
            cachedEntries = List.copyOf(parseClientEntries(state));
            cachedState = state;
        }
        return cachedEntries;
    }

    private List<Entry> parseClientEntries(String s)
    {
        List<Entry> list = new ArrayList<Entry>();
        if (s == null || s.isEmpty())
        {
            this.activeSlot = -1;
            return list;
        }
        int tilde = s.indexOf('~');
        if (tilde >= 0)
        {
            try
            {
                this.activeSlot = Integer.parseInt(s.substring(tilde + 1));
            }
            catch (NumberFormatException ignored) {}
            s = s.substring(0, tilde);
        }
        if (s.isEmpty())
        {
            return list;
        }
        for (String part : s.split(";"))
        {
            if (part.isEmpty())
            {
                continue;
            }
            String[] kv = part.split("\\|");
            if (kv.length >= 3)
            {
                try
                {
                    int slot = Integer.parseInt(kv[0]);
                    int skillId = Integer.parseInt(kv[1]);
                    int cd = Integer.parseInt(kv[2]);
                    SoulRingSkillType type = SoulRingSkillType.getById(skillId);
                    int max = type != null ? type.cooldownSeconds : 0;
                    if (kv.length >= 4)
                    {
                        try
                        {
                            max = Integer.parseInt(kv[3]);
                        }
                        catch (NumberFormatException ignored) {}
                    }
                    list.add(new Entry(slot, skillId, cd, max));
                }
                catch (NumberFormatException ignored) {}
            }
        }
        return list;
    }

    private List<Entry> getServerEntries()
    {
        List<Entry> list = new ArrayList<Entry>();
        for (int i = 0; i < SOUL_RING_SLOT_COUNT; i++)
        {
            ItemStack stack = getRingStack(i);
            if (stack != null)
            {
                int skillId = ItemSoulRing.getRingSkillId(stack);
                if (skillId >= 0)
                {
                    SoulRingSkillType type = SoulRingSkillType.getById(skillId);
                    // 真实冷却上限（按技能等级递减，隐身技能额外叠加 BUFF 时间），与施法写入环 NBT 的一致
                    int max = type != null ? type.getEffectiveCooldown(ItemSoulRing.getRingSkillLevel(stack), player) : 0;
                    list.add(new Entry(i, skillId, ItemSoulRing.getRingSkillCD(stack), max));
                }
            }
        }
        return list;
    }

    /** HUD / P 界面统一取数：服务端取真实 NBT，客户端取同步镜像 */
    public List<Entry> getHudEntries()
    {
        if (!player.worldObj.isRemote)
        {
            return getServerEntries();
        }
        return getClientEntries();
    }
}
