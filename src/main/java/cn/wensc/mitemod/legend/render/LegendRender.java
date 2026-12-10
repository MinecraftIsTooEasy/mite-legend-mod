package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.config.LegendManyLibConfig;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityMob;
import net.minecraft.EntityPlayer;
import net.minecraft.Minecraft;
import net.minecraft.OpenGlHelper;
import net.minecraft.ResourceLocation;
import net.minecraft.Tessellator;
import org.lwjgl.opengl.GL11;

import java.util.List;

public final class LegendRender {
    private static final String[] COLORS = {"yellow", "purple", "black", "blue", "pink", "cyan", "red", "god"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[8];

    static {
        for (int i = 0; i < 8; i++) {
            TEXTURES[i] = new ResourceLocation(LegendInit.MOD_ID, "textures/blocks/soul_ring/soul_ring_" + COLORS[i] + ".png");
        }
    }

    private LegendRender() {
    }

    public static void render(EntityLivingBase entity, double x, double y, double z) {
        if (entity.isInvisible()) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer self = mc == null ? null : mc.thePlayer;
        if (entity instanceof EntityPlayer) {
            boolean isSelf = entity == self;
            if (isSelf
                    ? !LegendManyLibConfig.SHOW_SELF_SOUL_RINGS.getBooleanValue()
                    : !LegendManyLibConfig.SHOW_PLAYER_SOUL_RINGS.getBooleanValue()) return;
        } else if (entity instanceof EntityMob && !LegendManyLibConfig.SHOW_MOB_SOUL_RINGS.getBooleanValue()) {
            return;
        }
        List<Integer> tiers = LegendLivingData.tiers(entity);
        if (tiers == null || tiers.isEmpty()) return;

        for (int i = 0; i < tiers.size() && i < 8; i++) {
            int tier = Math.max(0, Math.min(7, tiers.get(i)));
            renderSoulRing(entity, x, y, z, i, tier);
        }
    }

    private static void renderSoulRing(EntityLivingBase e, double x, double y, double z, int index, int ring) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        Tessellator var12 = Tessellator.instance;
        float var16 = (float) (e.posY - e.boundingBox.minY);

        GL11.glRotatef(90f, 1.0F, 0f, 0.0F);
        GL11.glTranslatef(0f, 0f, var16 - 0.2f - (float) index * 0.1f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float dir = (index % 2 == 0) ? 1.0F : -1.0F;
        GL11.glRotatef((Minecraft.getSystemTime() % 100000L) * 0.006F * dir, 0.0F, 0.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        var12.startDrawingQuads();
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURES[ring]);
        double size = 1d + (double) index * 0.5d;
        var12.addVertexWithUV(size, -size, 0, 1.0D, 1.0D);
        var12.addVertexWithUV(-size, -size, 0, 0.0D, 1.0D);
        var12.addVertexWithUV(-size, size, 0, 0.0D, 0.0D);
        var12.addVertexWithUV(size, size, 0, 1.0D, 0.0D);
        var12.draw();
        OpenGlHelper.restorePreviousLightmapTextureCoords();
        GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_LIGHTING);
    }
}
