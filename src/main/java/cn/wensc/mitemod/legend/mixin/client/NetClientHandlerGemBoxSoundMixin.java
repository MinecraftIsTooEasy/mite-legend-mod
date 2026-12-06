package cn.wensc.mitemod.legend.mixin.client;

import cn.wensc.mitemod.legend.register.LegendItems;
import net.minecraft.EnumEntityFX;
import net.minecraft.Item;
import net.minecraft.NetClientHandler;
import net.minecraft.Packet85SimpleSignal;
import net.minecraft.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 源码 NetClientHandler 在 item_breaking 且物品为宝箱时只播放 gembox_open，
 * 当前基础游戏会额外播放默认 random.break/glass，这里屏蔽该默认音效。
 */
@Mixin(NetClientHandler.class)
public abstract class NetClientHandlerGemBoxSoundMixin {
    @Unique
    private boolean legend$playingGemBoxBreak;

    @Inject(method = "handleEntityFX", at = @At("HEAD"))
    private void legend$markGemBoxBreak(Packet85SimpleSignal packet, CallbackInfo ci) {
        legend$playingGemBoxBreak = false;
        if (packet.signal_subtype != EnumEntityFX.item_breaking) return;
        Item item = Item.getItem(packet.getShort());
        legend$playingGemBoxBreak = item == LegendItems.gemBox || item == LegendItems.baguaBox;
    }

    @Redirect(method = "handleEntityFX",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/WorldClient;playSound(DDDLjava/lang/String;FFZ)V"))
    private void legend$suppressDefaultBreakSound(WorldClient world, double x, double y, double z,
                                                  String name, float volume, float pitch, boolean flag) {
        if (!legend$playingGemBoxBreak) {
            world.playSound(x, y, z, name, volume, pitch, flag);
        }
    }

    @Inject(method = "handleEntityFX", at = @At("RETURN"))
    private void legend$clearGemBoxBreak(Packet85SimpleSignal packet, CallbackInfo ci) {
        legend$playingGemBoxBreak = false;
    }
}
