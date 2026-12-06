package cn.wensc.mitemod.legend.mixin.client.gui;

import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.item.ItemSoulSkillIcon;
import cn.wensc.mitemod.legend.soul.SoulRingSkillManager;
import cn.wensc.mitemod.legend.soul.SoulRingSkillType;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Gui;
import net.minecraft.GuiIngame;
import net.minecraft.Icon;
import net.minecraft.Minecraft;
import net.minecraft.RenderHelper;
import net.minecraft.RenderItem;
import net.minecraft.ScaledResolution;
import net.minecraft.Tessellator;
import net.minecraft.TextureMap;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** 照搬 OLD GuiIngame.drawSoulRingSkillHUD。所有 quad 用固定 z（不碰 GuiIngame.zLevel），注入点处于正交 HUD 阶段。 */
@Mixin(GuiIngame.class)
public abstract class GuiIngameMixin {
    @Shadow private Minecraft mc;

    @Inject(
            method = "renderGameOverlay",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Profiler;endSection()V", ordinal = 4, shift = At.Shift.AFTER)
    )
    private void legend$drawSkillHud(float partialTicks, boolean flag, int mouseX, int mouseY, CallbackInfo ci) {

        ScaledResolution res = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight);
        int sw = res.getScaledWidth();
        int sh = res.getScaledHeight();
        if (this.mc.thePlayer == null) return;
        EntityPlayer player = this.mc.thePlayer;
        if (!(player instanceof ILegendPlayer)) return;
        SoulRingSkillManager manager = ((ILegendPlayer) player).getSoulRingSkillManager();
        List<SoulRingSkillManager.Entry> entries = manager.getHudEntries();
        if (entries == null || entries.isEmpty()) return;

        int size = 16, gap = 2, box = 14, iconPx = 12;
        int totalW = entries.size() * size + (entries.size() - 1) * gap;
        int startX = sw / 2 - totalW / 2;
        int y = sh - 22 - 42;
        int active = manager.getActiveSlot();

        // 背景 + 图标：static Gui.drawRect(z=0 固定) + 直接 Tessellator quad(z=0)，不碰实例 zLevel
        this.mc.renderEngine.bindTexture(TextureMap.locationItemsTexture);
        Tessellator t = Tessellator.instance;
        for (int idx = 0; idx < entries.size(); idx++) {
            SoulRingSkillManager.Entry e = entries.get(idx);
            int x = startX + idx * (size + gap);
            Gui.drawRect(x, y, x + box, y + box, 0x80000000);
            if (e.skillId >= 0 && e.skillId < ItemSoulSkillIcon.skillIcons.length) {
                Icon icon = ItemSoulSkillIcon.skillIcons[e.skillId];
                if (icon != null) {
                    GL11.glColor4f(1, 1, 1, 1);
                    float minU = icon.getMinU(), maxU = icon.getMaxU();
                    float minV = icon.getMinV(), maxV = icon.getMaxV();
                    int ix = x + 1, iy = y + 1;
                    t.startDrawingQuads();
                    t.addVertexWithUV(ix, iy + iconPx, 0, minU, maxV);
                    t.addVertexWithUV(ix + iconPx, iy + iconPx, 0, maxU, maxV);
                    t.addVertexWithUV(ix + iconPx, iy, 0, maxU, minV);
                    t.addVertexWithUV(ix, iy, 0, minU, minV);
                    t.draw();
                }
            }
        }

        // 冷却遮罩 + 激活金框 + 技能名
        for (int idx = 0; idx < entries.size(); idx++) {
            SoulRingSkillManager.Entry e = entries.get(idx);
            int x = startX + idx * (size + gap);
            if (e.cdRemaining > 0 && e.cdMax > 0) {
                float frac = (float) e.cdRemaining / (float) e.cdMax;
                int h = (int) (iconPx * frac);
                Gui.drawRect(x + 1, y + 1 + (iconPx - h), x + 1 + iconPx, y + 1 + iconPx, 0xAA000000);
                String s = String.valueOf(e.cdRemaining);
                this.mc.fontRenderer.drawString(s, x + box / 2 - this.mc.fontRenderer.getStringWidth(s) / 2, y + 3, 16777215);
            }
            if (e.slot == active) {
                int gold = 0xFFFFD700;
                Gui.drawRect(x - 1, y - 1, x + box + 1, y, gold);
                Gui.drawRect(x - 1, y + box, x + box + 1, y + box + 1, gold);
                Gui.drawRect(x - 1, y - 1, x, y + box + 1, gold);
                Gui.drawRect(x + box, y - 1, x + box + 1, y + box + 1, gold);
            }
            SoulRingSkillType type = SoulRingSkillType.getById(e.skillId);
            String name = type != null ? type.displayName : "";
            if (!name.isEmpty()) {
                int nw = this.mc.fontRenderer.getStringWidth(name);
                this.mc.fontRenderer.drawString(name, x + box / 2 - nw / 2, y - 10, 0xFFFFFFFF);
            }
        }
    }

    @Inject(method = "renderGameOverlay", at = @At("RETURN"))
    private void legend$drawDifficultyHud(float partialTicks, boolean flag, int mouseX, int mouseY, CallbackInfo ci) {
        Minecraft mc = this.mc;
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) return;
        ScaledResolution res = new ScaledResolution(mc.gameSettings, mc.displayWidth, mc.displayHeight);
        String text = "难度: " + EnumChatFormatting.GOLD + LegendConfig.difficultyName();
        int x = res.getScaledWidth() - mc.fontRenderer.getStringWidth(text) - 2;
        mc.fontRenderer.drawString(text, x, 2, 14737632);
    }
}
