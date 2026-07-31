package com.prismmod.mixin.world;

import com.prismmod.PrismMod;
import com.prismmod.render.culling.EntityCuller;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ClientWorld Mixin
 * 注入客户端世界实体遍历逻辑，集成实体剔除。
 */
@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    // 实体剔除的注入点在 WorldRenderer 中处理
    // 此处预留用于世界级别的优化注入
}
