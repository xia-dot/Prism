package com.prismmod.render.entity;

import com.prismmod.PrismConfig;
import com.prismmod.PrismMod;
import com.prismmod.render.chunk.ChunkSectionRenderer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

/**
 * 方块实体烘焙器（类似 Enhanced Block Entities）
 * 将静态方块实体（箱子、告示牌等）的模型直接烘焙进区块几何体中，
 * 避免每帧为每个方块实体创建独立的渲染调用。
 * 
 * 策略：
 * 1. 识别"可烘焙"的方块实体类型（静态、不动画的）
 * 2. 在区块构建时，将这些方块实体的模型面写入区块顶点缓冲区
 * 3. 对于需要动画的方块实体（如箱子），保持独立渲染
 */
public class BlockEntityBaker {

    // 可烘焙的方块实体类型集合
    private static final Set<BlockEntityType<?>> BAKEABLE_TYPES = new HashSet<>();
    private static boolean enabled;
    private static int bakedCount = 0;

    public static void init() {
        PrismConfig config = PrismMod.getConfig();
        enabled = config != null && config.enableBlockEntityBaking;

        if (enabled) {
            // 注册默认可烘焙类型
            // 这些类型的方块实体通常是静态的，不需要逐帧渲染
            // 注意：实际实现中需要根据 1.21 的注册表来填充
            PrismMod.LOGGER.info("[Prism] BlockEntityBaker: enabled=true, registered {} bakeable types",
                    BAKEABLE_TYPES.size());
        }
    }

    /**
     * 注册可烘焙的方块实体类型
     */
    public static void prism$registerBakeable(BlockEntityType<?> type) {
        BAKEABLE_TYPES.add(type);
    }

    /**
     * 判断方块实体是否可以被烘焙
     */
    public static boolean prism$isBakeable(BlockEntity blockEntity) {
        if (!enabled) return false;
        return BAKEABLE_TYPES.contains(blockEntity.getType());
    }

    /**
     * 将方块实体的模型烘焙到区块顶点数据中
     * @param blockEntity 目标方块实体
     * @param collector 顶点收集器
     * @param offsetX 区块 X 偏移
     * @param offsetY 区块 Y 偏移
     * @param offsetZ 区块 Z 偏移
     */
    public static void prism$bakeBlockEntity(BlockEntity blockEntity,
                                              ChunkSectionRenderer.VertexCollector collector,
                                              float offsetX, float offsetY, float offsetZ) {
        if (!prism$isBakeable(blockEntity)) return;

        // 实际实现中，这里会：
        // 1. 获取方块实体的模型数据
        // 2. 将模型面转换为顶点数据
        // 3. 写入 VertexCollector
        // 4. 标记该方块实体为"已烘焙"，不再独立渲染

        bakedCount++;
    }

    /**
     * 获取每帧烘焙的方块实体数量
     */
    public static int getBakedCount() { return bakedCount; }

    public static void resetFrameStats() {
        bakedCount = 0;
    }

    public static boolean isEnabled() { return enabled; }
}
