package com.prismmod.mixin.render;

import com.prismmod.PrismMod;
import com.prismmod.render.pipeline.CompactVertexEncoder;
import net.minecraft.client.render.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * VertexFormat Mixin
 * 注入顶点格式相关逻辑，支持紧凑顶点格式的切换。
 */
@Mixin(VertexFormat.class)
public class VertexFormatMixin {

    @Inject(method = "getVertexSizeByte", at = @At("HEAD"), cancellable = true, remap = false)
    private void prism$onGetVertexSize(CallbackInfoReturnable<Integer> cir) {
        // 实际实现中，需要根据当前使用的 VertexFormat 判断
        // 如果启用了紧凑编码，返回 CompactVertexEncoder.COMPACT_VERTEX_SIZE
    }
}
