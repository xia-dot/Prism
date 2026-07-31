package com.prismmod.mixin.world;

import com.prismmod.PrismMod;
import com.prismmod.render.culling.FrustumCuller;
import com.prismmod.render.pipeline.DrawCallBatcher;
import com.prismmod.render.pipeline.RenderStateManager;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 世界渲染器 Mixin
 * 注入 WorldRenderer 的核心渲染循环，集成 Prism 的剔除和批处理系统。
 */
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void prism$onRenderStart(CallbackInfo ci) {
        DrawCallBatcher.beginFrame();
        RenderStateManager.resetFrameState();
        FrustumCuller.resetStats();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void prism$onRenderEnd(CallbackInfo ci) {
        DrawCallBatcher.endFrame();
    }
}