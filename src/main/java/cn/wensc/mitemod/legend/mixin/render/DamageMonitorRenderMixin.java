package cn.wensc.mitemod.legend.mixin.render;

import cn.wensc.mitemod.legend.api.ILegendLiving;
import cn.wensc.mitemod.legend.utils.DamageMonitorAtom;
import net.minecraft.EntityLivingBase;
import net.minecraft.FontRenderer;
import net.minecraft.Minecraft;
import net.minecraft.RenderManager;
import net.minecraft.RendererLivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.List;

@Mixin(RendererLivingEntity.class)
public abstract class DamageMonitorRenderMixin {

    @Inject(method = "doRenderLiving", at = @At("RETURN"))
    private void legend$renderDamageMonitor(EntityLivingBase entity, double x, double y, double z,
                                            float entityYaw, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (entity.isInvisibleToPlayer(mc.thePlayer)) return;
        if (entity == mc.thePlayer) return;
        RendererLivingEntity renderer = (RendererLivingEntity) (Object) this;
        List<DamageMonitorAtom> monitor = ((ILegendLiving) entity).getDamageMonitor();
        if (monitor == null || monitor.isEmpty()) return;

        FontRenderer font = renderer.getFontRendererFromRenderManager();
        RenderManager rm = RenderManager.instance;
        if (font == null || rm == null) return;
        float scale = 1.6F;
        float var14 = 0.016666668F * scale;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + entity.height + 0.5F, (float) z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(rm.playerViewX,
                rm.options.thirdPersonView == 2 ? -1.0F : 1.0F, 0.0F, 0.0F);
        GL11.glScalef(-var14, -var14, var14);
        GL11.glDisable(GL11.GL_LIGHTING);

        int startY = 40;
        int startX = 0;
        Iterator<DamageMonitorAtom> iterator = monitor.iterator();
        while (iterator.hasNext()) {
            DamageMonitorAtom element = iterator.next();
            if (element.timer == 0) {
                iterator.remove();
            } else {
                element.offset += 1;
                element.timer--;
                String text = String.valueOf(element.amount);
                int offset = Math.min(element.offset / 5, 20);
                switch (element.type) {
                    case -1:
                        text = "闪避";
                        font.drawString(text, startX + offset - font.getStringWidth(text) / 2, startY - offset, 16711935);
                        break;
                    case 1:
                        text = "暴击" + String.format("%.1f", element.amount);
                        font.drawString(text, startX + offset - font.getStringWidth(text) / 2, startY - offset, 16750848);
                        break;
                    case 3:
                        text = "暴击格挡" + String.format("%.1f", element.amount);
                        font.drawString(text, startX + offset - font.getStringWidth(text) / 2, startY - offset, 16750848);
                        break;
                    case 2:
                        text = "格挡" + String.format("%.1f", element.amount);
                        font.drawString(text, startX + offset - font.getStringWidth(text) / 2, startY - offset, 303529);
                        break;
                    default:
                        font.drawString(String.format("%.1f", element.amount), startX + offset - font.getStringWidth(text) / 2, startY - offset, 16777215);
                        break;
                }
            }
        }
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
