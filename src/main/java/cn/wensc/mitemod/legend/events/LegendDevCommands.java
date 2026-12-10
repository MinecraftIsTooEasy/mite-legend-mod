package cn.wensc.mitemod.legend.events;

import com.google.common.eventbus.Subscribe;
import moddedmite.rustedironcore.registry.Registries;
import net.minecraft.EntityPlayer;
import net.minecraft.Minecraft;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.reload.event.HandleChatCommandEvent;

/** 照搬 OLD CommandHandler L195/L248-267 的 dev effect 指令，扩展 RIC 名字查询，兼容数字 ID。 */
public class LegendDevCommands {

    @Subscribe
    public void handleChatCommand(HandleChatCommandEvent event) {
        if (!Minecraft.inDevMode()) return;
        String command = event.getCommand();
        EntityPlayer player = event.getPlayer();
        if (player == null || command == null) return;

        if (command.startsWith("legend.effect ")) {
            // /legend.effect mite_legend:invincible 1200 0
            String msg = command.substring("legend.effect ".length()).trim();
            if ("reset".equals(msg)) {
                player.clearActivePotions();
                player.addChatMessage("[Legend] 已清除所有药水效果");
                event.setExecuteSuccess(true);
                return;
            }
            String[] pos = msg.split(" ");
            if (pos.length != 3) {
                player.addChatMessage("[Legend] 用法: /legend.effect <药水ID或名字> <duration tick> <amplifier>");
                event.setExecuteSuccess(true);
                return;
            }
            Potion potion = resolvePotion(pos[0]);
            if (potion == null) {
                player.addChatMessage("[Legend] 未找到药水效果: " + pos[0]);
                event.setExecuteSuccess(true);
                return;
            }
            try {
                int duration = Integer.parseInt(pos[1]);
                int amplifier = Integer.parseInt(pos[2]);
                player.addPotionEffect(new PotionEffect(potion.getId(), duration, amplifier));
                player.addChatMessage("[Legend] 已添加药水: " + potion.getName() + " " + duration + "tick lv" + amplifier);
            } catch (NumberFormatException e) {
                player.addChatMessage("[Legend] duration/amplifier 必须是整数");
            }
            event.setExecuteSuccess(true);
        }
    }

    /** 先按 RIC 注册名（含 ':'）查，再按数字 id 查；都找不到返回 null，不抛异常。 */
    private static Potion resolvePotion(String arg) {
        if (arg.indexOf(':') >= 0) {
            try {
                return Registries.MOD_POTION.getValue(new ResourceLocation(arg));
            } catch (Exception ignored) {
                return null;
            }
        }
        try {
            int id = Integer.parseInt(arg);
            return id >= 0 && id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
