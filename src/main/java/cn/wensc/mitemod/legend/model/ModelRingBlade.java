package cn.wensc.mitemod.legend.model;

import net.minecraft.ModelBase;
import net.minecraft.ModelRenderer;

public class ModelRingBlade extends ModelBase {
    private static final int SEGMENT_COUNT = 8;
    private static final float RADIUS = 15.0F;

    private final ModelRenderer[] segments = new ModelRenderer[SEGMENT_COUNT];

    public ModelRingBlade() {
        for (int i = 0; i < SEGMENT_COUNT; ++i) {
            double angle = (double) i * Math.PI * 2.0D / (double) SEGMENT_COUNT;
            ModelRenderer segment = new ModelRenderer(this, 0, 0);
            segment.addBox(-5.5F, -0.5F, -1.0F, 11, 1, 2);
            segment.setRotationPoint((float) (Math.cos(angle) * (double) RADIUS), 0.0F,
                    (float) (Math.sin(angle) * (double) RADIUS));
            segment.rotateAngleY = (float) -angle;
            this.segments[i] = segment;
        }
    }

    public void render(float scale) {
        for (ModelRenderer segment : this.segments) {
            segment.render(scale);
        }
    }
}
