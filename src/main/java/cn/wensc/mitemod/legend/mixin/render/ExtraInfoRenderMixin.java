package cn.wensc.mitemod.legend.mixin.render;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.api.ILegendPlayer;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import cn.wensc.mitemod.legend.soul.LegendMobRings;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.FontRenderer;
import net.minecraft.Minecraft;
import net.minecraft.RenderManager;
import net.minecraft.RendererLivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RendererLivingEntity.class)
public abstract class ExtraInfoRenderMixin {

    @Shadow
    protected abstract boolean func_110813_b(EntityLivingBase entity);

    @Inject(method = "doRenderLiving", at = @At("RETURN"))
    private void legend$renderExtraInfo(EntityLivingBase entity, double x, double y, double z,
                                        float entityYaw, float partialTicks, CallbackInfo ci) {
        if (entity.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)) return;
        if (!LegendLivingData.isShowExtraInfo(entity)) return;
        RendererLivingEntity renderer = (RendererLivingEntity) (Object) this;
        FontRenderer font = renderer.getFontRendererFromRenderManager();
        RenderManager rm = RenderManager.instance;
        if (font == null || rm == null) return;

        StringBuilder extra = new StringBuilder();
        String strength = null;
        String ringYears = "";
        if (LegendMobRings.hasSpawnAttributes(entity)) {
            strength = "[强化+" + (((ILegendAttributes) entity).getDodge() / 10) + "]";
            int years = LegendLivingData.soulRingYearSum(entity);
            if (years > 0) ringYears = "[" + years + "年]";
        }
        if (entity instanceof EntityPlayer) {
            ILegendPlayer lp = (ILegendPlayer) entity;
            extra.append("[").append(lp.getLegendStage()).append("灵")
                 .append(lp.getLegendSoulGrade()).append("魂]");
        }
        if (extra.length() == 0 && strength == null) return;

        float var13 = 1.6F;
        float var14 = 0.016666668F * var13;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + entity.height + 0.5F, (float) z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(rm.playerViewX, rm.options.thirdPersonView == 2 ? -1.0F : 1.0F, 0.0F, 0.0F);
        GL11.glScalef(-var14, -var14, var14);
        GL11.glDisable(GL11.GL_LIGHTING);

        if (strength != null) {
            int strengthWidth = font.getStringWidth(strength);
            int strengthX = -(strengthWidth + font.getStringWidth(ringYears)) / 2;
            if (func_110813_b(entity)) {
                // 有名称时接在名称右侧，不再写在名称上方
                strengthX = font.getStringWidth(entity.getTranslatedEntityName()) / 2 + 4;
            }
            font.drawString(strength, strengthX, 0, 0xFF55FF);
            if (!ringYears.isEmpty()) {
                font.drawString(ringYears, strengthX + strengthWidth, 0, 0xf36700);
            }
        }
        if (extra.length() > 0) {
            String text = extra.toString();
            int textX = -font.getStringWidth(text) / 2;
            if (func_110813_b(entity)) {
                // 有名称时接在名称右侧；无名称时居中显示在名称位置
                textX = font.getStringWidth(entity.getTranslatedEntityName()) / 2 + 4;
            }
            font.drawString(text, textX, 0, 16738922);
        }

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

}
