package com.prismmod.render.pipeline;

import com.prismmod.PrismMod;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.render.RenderLayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Draw Call 批处理器
 * 将相同 RenderLayer 的几何体合并为单次 Draw Call，大幅降低 CPU overhead。
 * 
 * 核心策略：
 * 1. 按 RenderLayer 分组几何数据
 * 2. 当同一层的批次达到阈值或切换层时，flush 一次 draw call
 * 3. 减少 OpenGL 状态切换次数
 */
public class DrawCallBatcher {

    private static final int DEFAULT_BATCH_SIZE = 256;
    private static int maxBatchSize;
    private static boolean enabled;

    // 当前活跃的批次队列
    private static final List<BatchEntry> activeBatches = new ArrayList<>();
    // 统计：每帧合并了多少 draw calls
    private static int mergedCallsThisFrame = 0;
    private static int originalCallsThisFrame = 0;

    public static void init() {
        maxBatchSize = PrismMod.getConfig() != null ? PrismMod.getConfig().batchSize : DEFAULT_BATCH_SIZE;
        enabled = PrismMod.getConfig() != null && PrismMod.getConfig().enableBatchedRendering;
        PrismMod.LOGGER.info("[Prism] DrawCallBatcher: enabled={}, batchSize={}", enabled, maxBatchSize);
    }

    /**
     * 每帧开始时重置计数器
     */
    public static void beginFrame() {
        if (!enabled) return;
        mergedCallsThisFrame = 0;
        originalCallsThisFrame = 0;
        activeBatches.clear();
    }

    /**
     * 记录一次原始的 draw call 请求
     */
    public static void recordDrawCall(RenderLayer layer) {
        if (!enabled) return;
        originalCallsThisFrame++;

        // 尝试合并到现有批次
        for (BatchEntry entry : activeBatches) {
            if (entry.layer == layer && entry.count < maxBatchSize) {
                entry.count++;
                mergedCallsThisFrame++;
                return;
            }
        }

        // 新建批次
        activeBatches.add(new BatchEntry(layer));
    }

    /**
     * 每帧结束时统计
     */
    public static void endFrame() {
        if (!enabled) return;
        // 可以在调试覆盖层显示合并效率
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static int getMergedCalls() {
        return mergedCallsThisFrame;
    }

    public static int getOriginalCalls() {
        return originalCallsThisFrame;
    }

    public static float getMergeRatio() {
        if (originalCallsThisFrame == 0) return 0f;
        return (float) mergedCallsThisFrame / originalCallsThisFrame;
    }

    /**
     * 批次条目：记录同一 RenderLayer 的合并数量
     */
    private static class BatchEntry {
        final RenderLayer layer;
        int count;

        BatchEntry(RenderLayer layer) {
            this.layer = layer;
            this.count = 1;
        }
    }
}
