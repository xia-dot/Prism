package com.prismmod.mixin.world;

import com.prismmod.PrismMod;
import com.prismmod.render.chunk.PrismChunkBuilder;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 区块渲染调度器 Mixin
 * 注入原版 ChunkBuilder 的调度逻辑，替换为 Prism 的异步构建器。
 */
@Mixin(ChunkBuilder.class)
public class ChunkRenderDispatcherMixin {

    /**
     * 在区块重建请求时，尝试使用 Prism 的异步构建器
     */
    @Inject(method = "scheduleChunkRender", at = @At("HEAD"), cancellable = true)
    private void prism$onScheduleChunkRender(int x, int y, int z, CallbackInfo ci) {
        if (!PrismChunkBuilder.isEnabled()) return;

        // 使用 Prism 的异步区块构建器替代原版同步构建
        // 实际实现中需要根据相机距离计算优先级
        // PrismChunkBuilder.prism$submitRebuild(world, new ChunkPos(x >> 4), priority);
        // ci.cancel(); // 取消原版调度
    }
}
