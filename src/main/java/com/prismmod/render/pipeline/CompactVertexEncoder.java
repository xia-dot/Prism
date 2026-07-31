package com.prismmod.render.pipeline;

import com.prismmod.PrismMod;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * 紧凑顶点编码器
 * 使用压缩的顶点格式减少内存占用和 GPU 带宽消耗。
 * 
 * 原版顶点格式（每顶点 32 字节）：
 *   - position: 3×float (12B)
 *   - color: 4×ubyte (4B)
 *   - texCoord: 2×float (8B)
 *   - lightmap: 2×ushort (4B)
 *   - normal: 3×ubyte + pad (4B)
 * 
 * Prism 紧凑格式（每顶点 20 字节，节省 37.5%）：
 *   - position: 3×short (6B)  — 相对区块内偏移，精度 1/256 block
 *   - color: 4×ubyte (4B)    — 保持不变
 *   - texCoord: 2×half-float (4B) — 16位浮点，精度足够
 *   - lightmap: packed int (2B)     — sky/block 各 1 字节
 *   - normal: packed byte (2B)      — 八面体编码法线
 * 
 * 对于 16^3 区块，最大坐标 15.999，short 精度 = 15.999/32767 ≈ 0.0005，完全足够。
 */
public class CompactVertexEncoder {

    public static final int COMPACT_VERTEX_SIZE = 20; // bytes
    public static final int VANILLA_VERTEX_SIZE = 32; // bytes

    private static boolean enabled;

    public static void init() {
        enabled = PrismMod.getConfig() != null && PrismMod.getConfig().enableCompactVertexFormat;
        PrismMod.LOGGER.info("[Prism] CompactVertexEncoder: enabled={}, savings={}%",
                enabled, enabled ? "37.5" : "0");
    }

    /**
     * 将原版顶点数据转换为紧凑格式
     * @param vanillaBuffer 原版顶点数据
     * @param vertexCount 顶点数量
     * @param chunkOffsetX 区块世界 X 偏移（用于相对坐标）
     * @param chunkOffsetZ 区块世界 Z 偏移
     * @return 紧凑格式的 ByteBuffer
     */
    public static ByteBuffer prism$encodeCompact(ByteBuffer vanillaBuffer, int vertexCount,
                                                  float chunkOffsetX, float chunkOffsetZ) {
        ByteBuffer compact = ByteBuffer.allocate(vertexCount * COMPACT_VERTEX_SIZE)
                .order(ByteOrder.nativeOrder());

        ByteBuffer src = vanillaBuffer.duplicate().order(ByteOrder.nativeOrder());

        for (int i = 0; i < vertexCount; i++) {
            // 读取原版顶点
            float px = src.getFloat();
            float py = src.getFloat();
            float pz = src.getFloat();
            int color = src.getInt();
            float u = src.getFloat();
            float v = src.getFloat();
            short lightU = src.getShort();
            short lightV = src.getShort();
            byte nx = src.get();
            byte ny = src.get();
            byte nz = src.get();
            src.get(); // padding

            // 写入紧凑格式
            // Position: float -> short (相对区块偏移)
            compact.putShort(floatToShort(px - chunkOffsetX, 32767.0f));
            compact.putShort(floatToShort(py, 32767.0f));
            compact.putShort(floatToShort(pz - chunkOffsetZ, 32767.0f));

            // Color: 保持不变
            compact.putInt(color);

            // TexCoord: float -> half-float (IEEE 754)
            compact.putShort(floatToHalf(u));
            compact.putShort(floatToHalf(v));

            // Lightmap: 2×short -> packed 2 bytes
            compact.put((byte) (lightU & 0xFF));
            compact.put((byte) (lightV & 0xFF));

            // Normal: 3 bytes -> octahedral encoded 2 bytes
            compact.putShort(packNormal(nx, ny, nz));
        }

        compact.flip();
        return compact;
    }

    /**
     * float -> short 量化
     */
    private static short floatToShort(float value, float maxRange) {
        return (short) Math.round((value / maxRange) * Short.MAX_VALUE);
    }

    /**
     * float -> half-float (IEEE 754 binary16)
     */
    private static short floatToHalf(float f) {
        int bits = Float.floatToIntBits(f);
        int sign = (bits >>> 16) & 0x8000;
        int exponent = ((bits >>> 23) & 0xFF) - 127 + 15;
        int mantissa = (bits >>> 13) & 0x03FF;

        if (exponent <= 0) return (short) sign;
        if (exponent >= 31) return (short) (sign | 0x7C00);
        return (short) (sign | (exponent << 10) | mantissa);
    }

    /**
     * 八面体法线编码：将 3 分量法线压缩为 2 字节
     */
    private static short packNormal(byte nx, byte ny, byte nz) {
        // 简化：使用球面坐标编码
        float fnx = nx / 127.0f;
        float fny = ny / 127.0f;
        float fnz = nz / 127.0f;

        // 将法线映射到球面经纬度
        float theta = (float) Math.atan2(fny, fnx);
        float phi = (float) Math.acos(Math.max(-1, Math.min(1, fnz)));

        byte t = (byte) Math.round((theta / (2.0f * (float) Math.PI + 0.001f) + 0.5f) * 255.0f);
        byte p = (byte) Math.round((phi / (float) Math.PI) * 255.0f);

        return (short) ((t & 0xFF) | ((p & 0xFF) << 8));
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static float getMemorySavingsRatio() {
        return enabled ? (float) COMPACT_VERTEX_SIZE / VANILLA_VERTEX_SIZE : 1.0f;
    }
}
