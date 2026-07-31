package com.prismmod.mixin.render;

import com.prismmod.PrismMod;
import com.prismmod.render.pipeline.DrawCallBatcher;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * GameRenderer Mixin
 * 注入游戏渲染器的核心循环，集成帧级别的渲染优化。
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void prism$beforeWorldRender(CallbackInfo ci) {
        DrawCallBatcher.beginFrame();
    }

    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void prism$afterWorldRender(CallbackInfo ci) {
        DrawCallBatcher.endFrame();
    }
}
