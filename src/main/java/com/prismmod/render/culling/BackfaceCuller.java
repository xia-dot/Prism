package com.prismmod.render.culling;

import com.prismmod.PrismMod;
import org.joml.Vector3f;

/**
 * 背面剔除器
 * 在 CPU 侧判断三角形面是否背向相机，如果是则跳过该面的渲染。
 * 
 * 原理：
 * 计算三角形法线与视线方向的点积，如果 > 0 则面背向相机。
 * 这在区块构建阶段使用，避免将不可见面写入顶点缓冲区。
 */
public class BackfaceCuller {

    private static boolean enabled;
    private static int facesCulled = 0;
    private static int facesTested = 0;

    public static void init() {
        enabled = PrismMod.getConfig() != null && PrismMod.getConfig().enableBackfaceCulling;
        PrismMod.LOGGER.info("[Prism] BackfaceCuller: enabled={}", enabled);
    }

    /**
     * 判断一个三角形面是否背向相机
     * @param v0, v1, v2 三角形三个顶点
     * @param viewDir 相机视线方向（归一化）
     * @return true = 背面（应剔除），false = 正面（应渲染）
     */
    public static boolean prism$isBackface(Vector3f v0, Vector3f v1, Vector3f v2, Vector3f viewDir) {
        if (!enabled) return false;
        facesTested++;

        // 计算三角形法线 (edge1 × edge2)
        float e1x = v1.x - v0.x;
        float e1y = v1.y - v0.y;
        float e1z = v1.z - v0.z;

        float e2x = v2.x - v0.x;
        float e2y = v2.y - v0.y;
        float e2z = v2.z - v0.z;

        // 叉积 = 法线
        float nx = e1y * e2z - e1z * e2y;
        float ny = e1z * e2x - e1x * e2z;
        float nz = e1x * e2y - e1y * e2x;

        // 法线与视线方向的点积
        float dot = nx * viewDir.x + ny * viewDir.y + nz * viewDir.z;

        if (dot > 0) {
            facesCulled++;
            return true; // 背面
        }

        return false; // 正面
    }

    /**
     * 快速背面剔除：使用预编码的法线方向
     * 适用于已知面法线方向的场景（如方块的6个面）
     * @param normalX, normalY, normalZ 面法线分量
     * @param viewDirX, viewDirY, viewDirZ 视线方向分量
     * @return true = 背面
     */
    public static boolean prism$isBackfaceFast(float normalX, float normalY, float normalZ,
                                                float viewDirX, float viewDirY, float viewDirZ) {
        if (!enabled) return false;
        facesTested++;

        float dot = normalX * viewDirX + normalY * viewDirY + normalZ * viewDirZ;
        if (dot > 0) {
            facesCulled++;
            return true;
        }
        return false;
    }

    public static void resetStats() {
        facesCulled = 0;
        facesTested = 0;
    }

    public static int getFacesCulled() { return facesCulled; }
    public static int getFacesTested() { return facesTested; }
    public static boolean isEnabled() { return enabled; }
}
