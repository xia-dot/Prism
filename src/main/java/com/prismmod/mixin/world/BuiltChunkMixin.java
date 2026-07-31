package com.prismmod.mixin.world;

import com.prismmod.PrismMod;
import com.prismmod.render.culling.FrustumCuller;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * BuiltChunk Mixin
 * 注入已构建区块的渲染判断，集成视锥体剔除。
 */
@Mixin(BuiltChunk.class)
public class BuiltChunkMixin {

    /**
     * 在判断区块是否可见时，添加 Prism 的视锥体剔除
     */
    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void prism$onIsVisible(CallbackInfoReturnable<Boolean> cir) {
        if (!FrustumCuller.isEnabled()) return;

        // 实际实现中，需要获取当前区块段的坐标
        // 然后调用 FrustumCuller.prism$isChunkSectionVisible() 判断
        // 如果被剔除，cir.setReturnValue(false)
    }
}
