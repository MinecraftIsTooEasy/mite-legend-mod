package cn.wensc.mitemod.legend.mixin.world;

import net.minecraft.Material;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 严格按 OLD World.getRunegateDomainRadius 与 MITEConstant 修正三种符文门域半径。
 */
@Mixin(World.class)
public abstract class WorldRunegateRadiusMixin {
    @Inject(method = "getRunegateDomainRadius", at = @At("HEAD"), cancellable = true)
    private void legend$oldRunegateRadius(Material material, CallbackInfoReturnable<Integer> cir) {
        int blockRadius = ((World) (Object) this).getBlockDomainRadius();

        // OLD MITEConstant.runegate_domain_radius_limit = 100000
        int adamantium = Math.min(blockRadius / 2, 200000);
        // OLD MITEConstant.runegate_adamantium_to_mithril_distance_ratio = 2
        int mithril = adamantium / 2;
        // OLD MITEConstant.runegate_mithril_to_iron_distance_ratio = 5
        int iron = mithril / 5;

        if (material == Material.adamantium) {
            cir.setReturnValue(adamantium);
        } else if (material == Material.iron) {
            cir.setReturnValue(iron);
        } else {
            cir.setReturnValue(mithril);
        }
    }
}
