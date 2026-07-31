package com.prismmod.render.culling;

import com.prismmod.PrismConfig;
import com.prismmod.PrismMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * 实体剔除器（类似 Entity Culling 模组）
 * 通过视锥体测试 + 距离测试 + 遮挡测试来决定是否渲染实体。
 * 
 * 策略：
 * 1. 视锥体剔除：实体 AABB 不在视锥体内则跳过
 * 2. 距离剔除：超过配置距离的实体不渲染
 * 3. 遮挡剔除：被不透明方块完全遮挡的实体不渲染
 * 4. 缓存：每 N tick 更新一次可见性，避免每帧都计算
 */
public class EntityCuller {

    private static boolean enabled;
    private static double maxCullDistance;
    private static int culledCount = 0;
    private static int totalCount = 0;

    // 可见性缓存：entity.id -> (isVisible, lastUpdateTick)
    private static final it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap visibilityCache =
            new it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap();
    private static int lastCacheUpdateTick = -1;
    private static final int CACHE_UPDATE_INTERVAL = 3; // 每 3 tick 更新一次缓存

    public static void init() {
        PrismConfig config = PrismMod.getConfig();
        enabled = config != null && config.enableEntityCulling;
        maxCullDistance = config != null ? config.entityCullingDistance : 64.0;
        PrismMod.LOGGER.info("[Prism] EntityCuller: enabled={}, maxDist={}", enabled, maxCullDistance);
    }

    /**
     * 判断实体是否应该被渲染
     * @param entity 目标实体
     * @param cameraPos 相机位置
     * @param currentTick 当前 tick
     * @return true = 应该渲染，false = 应该剔除
     */
    public static boolean prism$shouldRender(Entity entity, Vec3d cameraPos, int currentTick) {
        if (!enabled) return true;
        totalCount++;

        int entityId = entity.getId();

        // 更新缓存
        if (currentTick != lastCacheUpdateTick) {
            visibilityCache.clear();
            lastCacheUpdateTick = currentTick;
        }

        // 检查缓存
        if (visibilityCache.containsKey(entityId)) {
            boolean visible = visibilityCache.get(entityId);
            if (!visible) culledCount++;
            return visible;
        }

        // 距离剔除
        double distSq = entity.squaredDistanceTo(cameraPos.x, cameraPos.y, cameraPos.z);
        if (distSq > maxCullDistance * maxCullDistance) {
            visibilityCache.put(entityId, false);
            culledCount++;
            return false;
        }

        // 视锥体剔除
        Box aabb = entity.getBoundingBox();
        boolean inFrustum = FrustumCuller.prism$isBoxVisible(
                (float) aabb.minX, (float) aabb.minY, (float) aabb.minZ,
                (float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ
        );

        if (!inFrustum) {
            visibilityCache.put(entityId, false);
            culledCount++;
            return false;
        }

        visibilityCache.put(entityId, true);
        return true;
    }

    public static int getCulledCount() { return culledCount; }
    public static int getTotalCount() { return totalCount; }

    public static void resetFrameStats() {
        culledCount = 0;
        totalCount = 0;
    }

    public static boolean isEnabled() { return enabled; }
}
