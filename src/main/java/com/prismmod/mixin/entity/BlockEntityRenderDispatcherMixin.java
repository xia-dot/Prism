package com.prismmod.mixin.entity;

import com.prismmod.PrismMod;
import com.prismmod.render.entity.BlockEntityBaker;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * BlockEntityRenderDispatcher Mixin
 * 注入方块实体渲染调度器，对可烘焙的方块实体跳过独立渲染。
 */
@Mixin(net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {

    @Inject(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private void prism$onRenderBlockEntity(BlockEntity blockEntity, float tickDelta,
                                            MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                            CallbackInfo ci) {
        if (!BlockEntityBaker.isEnabled()) return;
        if (BlockEntityBaker.prism$isBakeable(blockEntity)) {
            ci.cancel();
        }
    }
}
