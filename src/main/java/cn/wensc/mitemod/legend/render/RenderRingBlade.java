package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.entity.EntityRingBlade;
import cn.wensc.mitemod.legend.item.ItemRingBlade;
import cn.wensc.mitemod.legend.model.ModelRingBlade;
import net.minecraft.Entity;
import net.minecraft.Render;
import net.minecraft.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderRingBlade extends Render {
    private final ResourceLocation[] textures = new ResourceLocation[ItemRingBlade.getMetalCount()];
    private final ModelRingBlade model = new ModelRingBlade();

    public RenderRingBlade() {
        this.shadowSize = 0.0F;
    }

    private ResourceLocation getRingTexture(int materialIndex) {
        int index = Math.max(0, Math.min(materialIndex, this.textures.length - 1));
        if (this.textures[index] == null) {
            this.textures[index] = new ResourceLocation(LegendInit.MOD_ID,
                    ItemRingBlade.getEntityTexturePath(index));
        }
        return this.textures[index];
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTick) {
        EntityRingBlade ring = (EntityRingBlade) entity;
        float scale = ring.getScale(partialTick);

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glRotatef(12.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(ring.getSpinAngle(partialTick), 0.0F, 1.0F, 0.0F);
        GL11.glScalef(scale, scale, scale);
        this.bindTexture(this.getRingTexture(ring.getMaterialIndex()));
        this.model.render(0.0625F);
        GL11.glPopMatrix();
    }

    @Override
    public ResourceLocation getEntityTexture(Entity entity) {
        return this.getRingTexture(((EntityRingBlade) entity).getMaterialIndex());
    }
}
