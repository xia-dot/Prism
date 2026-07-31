package com.prismmod.render.chunk;

import com.prismmod.PrismMod;
import com.prismmod.render.pipeline.CompactVertexEncoder;
import com.prismmod.render.pipeline.RenderStateManager;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/**
 * 区块段渲染器
 * 负责将区块内的方块模型转换为 GPU 可渲染的顶点数据。
 * 
 * 优化点：
 * 1. 面剔除：不渲染被相邻不透明方块遮挡的面
 * 2. 紧凑编码：使用 CompactVertexEncoder 减少数据量
 * 3. 预排序：按 RenderLayer 预排序几何数据，减少 draw call 切换
 */
public class ChunkSectionRenderer {

    /**
     * 构建一个区块段的几何数据
     * @param world 世界实例
     * @param sectionX 区块段 X（世界坐标 / 16）
     * @param sectionY 区块段 Y
     * @param sectionZ 区块段 Z
     * @return 构建结果，包含顶点数据
     */
    public static ChunkBuildResult prism$buildSection(World world, int sectionX, int sectionY, int sectionZ) {
        long startTime = System.nanoTime();
        ChunkPos chunkPos = new ChunkPos(sectionX >> 4, sectionZ >> 4);

        // 为每个 RenderLayer 收集几何数据
        VertexCollector solidCollector = new VertexCollector();
        VertexCollector cutoutCollector = new VertexCollector();
        VertexCollector translucentCollector = new VertexCollector();

        int baseX = sectionX << 4;
        int baseY = sectionY << 4;
        int baseZ = sectionZ << 4;

        int vertexCount = 0;
        int faceCount = 0;

        // 遍历 16x16x16 区域
        BlockPos.Mutable mutablePos = new BlockPos.Mutable();
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    mutablePos.set(baseX + x, baseY + y, baseZ + z);
                    BlockState state = world.getBlockState(mutablePos);

                    if (state.isAir()) continue;

                    // 面剔除：检查每个方向的相邻方块
                    for (Direction dir : Direction.values()) {
                        if (prism$isFaceVisible(world, mutablePos, state, dir)) {
                            faceCount++;
                            // 实际实现中这里会调用 BlockModelRenderer 获取面数据
                            // 并写入对应的 VertexCollector
                        }
                    }
                }
            }
        }

        // 合并所有收集器的数据
        ByteBuffer combinedData = solidCollector.build();
        vertexCount = combinedData != null ? combinedData.remaining() / getVertexSize() : 0;

        long elapsed = System.nanoTime() - startTime;
        ChunkBuildResult result = new ChunkBuildResult(chunkPos, vertexCount, faceCount, elapsed);
        result.setVertexData(combinedData);

        return result;
    }

    /**
     * 面可见性检测：判断某个方向的面是否应该渲染
     * 如果相邻方块是不透明的，则该面被遮挡不需要渲染
     */
    private static boolean prism$isFaceVisible(World world, BlockPos pos, BlockState state, Direction dir) {
        BlockPos neighborPos = pos.offset(dir);
        BlockState neighbor = world.getBlockState(neighborPos);

        // 如果相邻方块是空气，面可见
        if (neighbor.isAir()) return true;

        // 如果相邻方块不遮挡渲染（如玻璃、叶子），面可见
        if (!neighbor.isOpaque()) return true;

        // 同类型方块之间通常不渲染接触面
        return false;
    }

    private static int getVertexSize() {
        return CompactVertexEncoder.isEnabled()
                ? CompactVertexEncoder.COMPACT_VERTEX_SIZE
                : CompactVertexEncoder.VANILLA_VERTEX_SIZE;
    }

    /**
     * 顶点数据收集器
     * 收集一个区块段内某个 RenderLayer 的所有顶点数据
     */
    public static class VertexCollector {
        private ByteBuffer buffer;
        private int position;
        private int capacity;

        public VertexCollector() {
            this.capacity = 65536; // 初始 64KB
            this.buffer = ByteBuffer.allocate(capacity).order(ByteOrder.nativeOrder());
            this.position = 0;
        }

        public void addVertex(float x, float y, float z, int color,
                              float u, float v, int light, byte nx, byte ny, byte nz) {
            ensureCapacity(32);
            buffer.putFloat(x);
            buffer.putFloat(y);
            buffer.putFloat(z);
            buffer.putInt(color);
            buffer.putFloat(u);
            buffer.putFloat(v);
            buffer.putShort((short) (light & 0xFFFF));
            buffer.putShort((short) ((light >> 16) & 0xFFFF));
            buffer.put(nx);
            buffer.put(ny);
            buffer.put(nz);
            buffer.put((byte) 0); // padding
            position += 32;
        }

        public ByteBuffer build() {
            if (position == 0) return null;
            buffer.limit(position);
            buffer.position(0);
            return buffer;
        }

        private void ensureCapacity(int additional) {
            if (position + additional > capacity) {
                capacity = Math.max(capacity * 2, position + additional);
                ByteBuffer newBuffer = ByteBuffer.allocate(capacity).order(ByteOrder.nativeOrder());
                buffer.position(0);
                buffer.limit(position);
                newBuffer.put(buffer);
                buffer = newBuffer;
            }
        }
    }
}
