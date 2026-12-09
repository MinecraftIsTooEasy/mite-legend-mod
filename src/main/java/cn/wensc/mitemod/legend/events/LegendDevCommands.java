package cn.wensc.mitemod.legend.events;

import com.google.common.eventbus.Subscribe;
import net.minecraft.EntityPlayer;
import net.minecraft.Minecraft;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.xiaoyu233.fml.reload.event.HandleChatCommandEvent;

/** 照搬 OLD CommandHandler L195/L248-267：dev 模式下的 effect / effect_reset 指令。 */
public class LegendDevCommands {

    @Subscribe
    public void handleChatCommand(HandleChatCommandEvent event) {
        if (!Minecraft.inDevMode()) return;
        String command = event.getCommand();
        System.out.println("LegendDevCommands: " + command);
        EntityPlayer player = event.getPlayer();
        if (player == null) return;

        if (command.startsWith("legend.effect ")) {
            try {
                String msg = command.substring("legend.effect ".length());
                String[] pos = msg.split(" ");
                if (pos.length == 3) {
                    int potionId = Integer.parseInt(pos[0]);
                    if (potionId > 0 && potionId < Potion.potionTypes.length
                            && Potion.potionTypes[potionId] != null) {
                        player.addPotionEffect(new PotionEffect(
                                potionId, Integer.parseInt(pos[1]), Integer.parseInt(pos[2])));
                    }
                }
            } catch (Exception e) {
                throw e;
            }
            event.setExecuteSuccess(true);
            return;
        }

        if (command.startsWith("legend.effect reset")) {
            player.clearActivePotions();
            event.setExecuteSuccess(true);
        }
    }
}
