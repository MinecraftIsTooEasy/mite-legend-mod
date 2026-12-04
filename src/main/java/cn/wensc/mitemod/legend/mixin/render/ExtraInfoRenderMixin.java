package cn.wensc.mitemod.legend.mixin.render;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityPlayer;
import net.minecraft.FontRenderer;
import net.minecraft.RenderManager;
import net.minecraft.RendererLivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RendererLivingEntity.class)
public abstract class ExtraInfoRenderMixin {

    @Inject(method = "doRenderLiving", at = @At("RETURN"))
    private void legend$renderExtraInfo(EntityLivingBase entity, double x, double y, double z,
                                        float entityYaw, float partialTicks, CallbackInfo ci) {
        if (!isShowExtraInfo(entity)) return;
        RendererLivingEntity renderer = (RendererLivingEntity) (Object) this;
        FontRenderer font = renderer.getFontRendererFromRenderManager();
        RenderManager rm = RenderManager.instance;
        if (font == null || rm == null) return;

        StringBuilder extra = new StringBuilder();
        if (entity instanceof EntityMob) {
            extra.append("[强化+").append((int) (((ILegendAttributes) entity).getDodge() / 10)).append("]");
        }
        if (entity instanceof EntityPlayer) {
            ILegendPlayer lp = (ILegendPlayer) entity;
            extra.append("[").append(stageText(lp.getLegendStage())).append("·")
                 .append(gradeText(lp.getLegendSoulGrade())).append("]");
        }
        int yearSum = LegendLivingData.soulRingYearSum(entity);
        if (yearSum > 0) {
            extra.append("[").append(yearSum).append("年]");
        }
        if (extra.length() == 0) return;

        String text = extra.toString();
        float var13 = 1.6F;
        float var14 = 0.016666668F * var13;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + entity.height + 0.5F, (float) z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(rm.playerViewX, rm.options.thirdPersonView == 2 ? -1.0F : 1.0F, 0.0F, 0.0F);
        GL11.glScalef(-var14, -var14, var14);
        GL11.glDisable(GL11.GL_LIGHTING);
        font.drawString(text, -font.getStringWidth(text) / 2, -10, 16738922);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    private static boolean isShowExtraInfo(EntityLivingBase e) {
        ILegendAttributes a = (ILegendAttributes) e;
        if (!LegendLivingData.tiers(e).isEmpty() || a.getParry() > 0 || a.getDodge() > 0) return true;
        if (e instanceof ILegendPlayer) {
            ILegendPlayer p = (ILegendPlayer) e;
            return p.getLegendStage() > 0 || p.getLegendSoulGrade() > 0;
        }
        if (e instanceof ILegendMob) {
            ILegendMob m = (ILegendMob) e;
            return m.getLegendStage() > 0 || m.getLegendSoulGrade() > 0;
        }
        return false;
    }

    private static String stageText(byte stage) { return String.valueOf(stage + 1); }
    private static String gradeText(byte grade) { return String.valueOf(grade + 1); }
}
