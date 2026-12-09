package cn.wensc.mitemod.legend.mixin.command;

import cn.wensc.mitemod.legend.api.ILegendGM;
import cn.wensc.mitemod.legend.gm.GmAuth;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.network.S2CGmState;
import com.google.gson.Gson;
import net.minecraft.CommandHandler;
import net.minecraft.EnumGameType;
import net.minecraft.EntityPlayer;
import net.minecraft.ICommandSender;
import net.minecraft.MD5String;
import net.minecraft.ServerPlayer;
import net.minecraft.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/** 严格照搬 OLD CommandHandler 的 /gm 分支与 isUserPrivileged 的 GM 判断。 */
@Mixin(CommandHandler.class)
public abstract class CommandHandlerGmMixin {
    @Inject(
            method = "executeCommand(Lnet/minecraft/ICommandSender;Ljava/lang/String;Z)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void legend$gmCommand(ICommandSender sender, String command, boolean permissionOverride,
                                  CallbackInfoReturnable<Integer> cir) {
        String par2Str = command.trim();
        if (par2Str.startsWith("/")) {
            par2Str = par2Str.substring(1);
        }
        if (!par2Str.startsWith("gm")) return;

        WorldServer world = (WorldServer) sender.getEntityWorld();
        EntityPlayer entityPlayer = world.getPlayerEntityByName(sender.getCommandSenderName());
        if (entityPlayer == null) return;

        String password = par2Str.length() > 2 ? par2Str.substring(3) : "";
        MD5String md5String = new MD5String("wensc");

        String md5key2 = null;
        try {
            Gson gson = new Gson();
            Map<String, String> req = new HashMap<String, String>();
            req.put("password", password);
            req.put("player", entityPlayer.getCommandSenderName());
            req.put("machine_code", GmAuth.getMachinecode());
            req.put("ip", ((ServerPlayer) entityPlayer).getPlayerIP());
            String res = GmAuth.sendPostJson("https://wensc.cn/mite-broadcast/gm", gson.toJson(req));
            Map<String, Object> resp = gson.fromJson(res, Map.class);
            if (resp != null && resp.get("code") != null && ((Number) resp.get("code")).intValue() == 0) {
                md5key2 = (String) resp.get("password");
            }
        } catch (Exception e) {
            // OLD：接口异常时 md5key2 保持 null，比对失败不授权
        }

        ServerPlayer playerMP = (ServerPlayer) entityPlayer;
        ILegendGM gm = (ILegendGM) (Object) entityPlayer;
        if (md5String.getMD5String(password).equals(md5key2)) {
            gm.setGm(true);
            entityPlayer.capabilities.isCreativeMode = true;
            entityPlayer.capabilities.allowFlying = true;
            playerMP.setGameType(EnumGameType.CREATIVE);
            LegendNetwork.sendToPlayer(playerMP, new S2CGmState(true));
        } else {
            boolean isOp = gm.isGm();
            gm.setGm(false);
            entityPlayer.capabilities.isCreativeMode = false;
            entityPlayer.capabilities.allowFlying = false;
            if (isOp) {
                LegendNetwork.sendToPlayer(playerMP, new S2CGmState(false));
                playerMP.setGameType(EnumGameType.SURVIVAL);
            }
        }
        playerMP.sendPlayerAbilities();
        cir.setReturnValue(1);
    }

    @Inject(method = "isUserPrivileged", at = @At("HEAD"), cancellable = true)
    private void legend$isUserPrivileged(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && ((ILegendGM) (Object) player).isGm()) {
            cir.setReturnValue(true);
        }
    }
}
