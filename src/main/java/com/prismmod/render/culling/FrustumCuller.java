package com.prismmod.render.culling;

import com.prismmod.PrismMod;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * 视锥体剔除器
 * 实现 6 平面视锥体剔除（Near/Far/Left/Right/Top/Bottom），
 * 快速判断区块段是否在相机视野内。
 * 
 * 算法：
 * 1. 从 VP 矩阵（View-Projection）提取 6 个裁剪平面
 * 2. 对每个区块段的 AABB 进行平面测试
 * 3. 如果 AABB 完全在所有平面的"外侧"，则该区块段不可见
 * 
 * 优化：
 * - 使用 SIMD 友好的平面存储格式
 * - 先做粗糙测试（区块列），再做精细测试（区块段）
 */
public class FrustumCuller {

    // 6 个裁剪平面 (nx, ny, nz, d) × 6
    private static final float[][] frustumPlanes = new float[6][4];
    private static boolean enabled;

    // 统计
    private static int chunksTested = 0;
    private static int chunksCulled = 0;

    public static void init() {
        enabled = PrismMod.getConfig() != null && PrismMod.getConfig().enableFrustumCulling;
        PrismMod.LOGGER.info("[Prism] FrustumCuller: enabled={}", enabled);
    }

    /**
     * 从 VP 矩阵提取裁剪平面
     * 每帧调用一次，在 WorldRenderer.render() 开始时
     */
    public static void prism$extractPlanes(Matrix4f viewProjection) {
        if (!enabled) return;

        // 从 VP 矩阵的行提取平面方程
        // Left:   row3 + row0
        // Right:  row3 - row0
        // Bottom: row3 + row1
        // Top:    row3 - row1
        // Near:   row3 + row2
        // Far:    row3 - row2

        float[] m = new float[16];
        viewProjection.get(m);

        // Left plane
        setPlane(0, m[12] + m[0], m[13] + m[1], m[14] + m[2], m[15] + m[3]);
        // Right plane
        setPlane(1, m[12] - m[0], m[13] - m[1], m[14] - m[2], m[15] - m[3]);
        // Bottom plane
        setPlane(2, m[12] + m[4], m[13] + m[5], m[14] + m[6], m[15] + m[7]);
        // Top plane
        setPlane(3, m[12] - m[4], m[13] - m[5], m[14] - m[6], m[15] - m[7]);
        // Near plane
        setPlane(4, m[12] + m[8], m[13] + m[9], m[14] + m[10], m[15] + m[11]);
        // Far plane
        setPlane(5, m[12] - m[8], m[13] - m[9], m[14] - m[10], m[15] - m[11]);
    }

    private static void setPlane(int index, float nx, float ny, float nz, float d) {
        float len = MathHelper.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 0) {
            frustumPlanes[index][0] = nx / len;
            frustumPlanes[index][1] = ny / len;
            frustumPlanes[index][2] = nz / len;
            frustumPlanes[index][3] = d / len;
        }
    }

    /**
     * 测试区块段 AABB 是否在视锥体内
     * @param minX, minY, minZ AABB 最小角
     * @param maxX, maxY, maxZ AABB 最大角
     * @return true = 可见（至少部分在视锥体内），false = 完全在外
     */
    public static boolean prism$isBoxVisible(float minX, float minY, float minZ,
                                              float maxX, float maxY, float maxZ) {
        if (!enabled) return true;
        chunksTested++;

        for (int i = 0; i < 6; i++) {
            float nx = frustumPlanes[i][0];
            float ny = frustumPlanes[i][1];
            float nz = frustumPlanes[i][2];
            float d  = frustumPlanes[i][3];

            // 找到 AABB 上距离平面"内侧"最远的顶点（正顶点）
            float px = nx > 0 ? maxX : minX;
            float py = ny > 0 ? maxY : minY;
            float pz = nz > 0 ? maxZ : minZ;

            // 如果正顶点在平面外侧，整个 AABB 不可见
            if (nx * px + ny * py + nz * pz + d < 0) {
                chunksCulled++;
                return false;
            }
        }

        return true;
    }

    /**
     * 快捷方法：测试一个区块段（16x16x16）
     */
    public static boolean prism$isChunkSectionVisible(int sectionX, int sectionY, int sectionZ) {
        float minX = sectionX * 16.0f;
        float minY = sectionY * 16.0f;
        float minZ = sectionZ * 16.0f;
        return prism$isBoxVisible(minX, minY, minZ, minX + 16, minY + 16, minZ + 16);
    }

    /**
     * 快捷方法：测试一个区块列（用于粗糙剔除）
     */
    public static boolean prism$isChunkColumnVisible(ChunkPos pos, int minY, int maxY) {
        float minX = pos.getStartX();
        float minZ = pos.getStartZ();
        return prism$isBoxVisible(minX, minY, minZ, minX + 16, maxY, minZ + 16);
    }

    public static void resetStats() {
        chunksTested = 0;
        chunksCulled = 0;
    }

    public static int getChunksTested() { return chunksTested; }
    public static int getChunksCulled() { return chunksCulled; }
    public static boolean isEnabled() { return enabled; }
}
