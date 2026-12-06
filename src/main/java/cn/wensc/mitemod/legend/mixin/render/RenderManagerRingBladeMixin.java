package cn.wensc.mitemod.legend.mixin.render;

import cn.wensc.mitemod.legend.entity.EntityRingBlade;
import cn.wensc.mitemod.legend.render.RenderRingBlade;
import net.minecraft.RenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(RenderManager.class)
public abstract class RenderManagerRingBladeMixin {
    @Shadow
    private Map entityRenderMap;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void legend$registerRingBladeRenderer(CallbackInfo ci) {
        RenderRingBlade renderer = new RenderRingBlade();
        renderer.setRenderManager((RenderManager) (Object) this);
        this.entityRenderMap.put(EntityRingBlade.class, renderer);
    }
}
