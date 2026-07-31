package com.prismmod.mixin.world;

import com.prismmod.PrismMod;
import com.prismmod.render.culling.FrustumCuller;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Frustum Mixin
 * 注入原版视锥体类，使用 Prism 的优化剔除算法替代原版实现。
 */
@Mixin(Frustum.class)
public class FrustumMixin {

    /**
     * 替换原版的 isVisible 判断
     * 使用 Prism 的 6 平面快速剔除
     */
    @Inject(method = "isVisible(Lnet/minecraft/util/math/Box;)Z", at = @At("HEAD"), cancellable = true)
    private void prism$onIsVisible(Box box, CallbackInfoReturnable<Boolean> cir) {
        if (!FrustumCuller.isEnabled()) return;

        boolean visible = FrustumCuller.prism$isBoxVisible(
                (float) box.minX, (float) box.minY, (float) box.minZ,
                (float) box.maxX, (float) box.maxY, (float) box.maxZ
        );

        if (!visible) {
            cir.setReturnValue(false);
        }
    }
}
