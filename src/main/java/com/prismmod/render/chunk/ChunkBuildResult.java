package com.prismmod.render.chunk;

import net.minecraft.util.math.ChunkPos;

import java.nio.ByteBuffer;

/**
 * 区块构建结果
 * 存储一个区块段（16x16x16）的构建产物，包含顶点数据和统计信息。
 */
public class ChunkBuildResult {

    public final ChunkPos chunkPos;
    public final int vertexCount;
    public final int faceCount;
    public final long buildTimeNanos;

    // 顶点数据缓冲区（紧凑格式或原版格式）
    private ByteBuffer vertexData;
    private int glVboId = -1;
    private boolean needsUpload = true;

    public ChunkBuildResult(ChunkPos chunkPos, int vertexCount, int faceCount, long buildTimeNanos) {
        this.chunkPos = chunkPos;
        this.vertexCount = vertexCount;
        this.faceCount = faceCount;
        this.buildTimeNanos = buildTimeNanos;
    }

    public void setVertexData(ByteBuffer data) {
        this.vertexData = data;
        this.needsUpload = true;
    }

    public ByteBuffer getVertexData() {
        return vertexData;
    }

    public boolean needsUpload() {
        return needsUpload;
    }

    public void markUploaded() {
        this.needsUpload = false;
    }

    public void setGlVboId(int vboId) {
        this.glVboId = vboId;
    }

    public int getGlVboId() {
        return glVboId;
    }

    /**
     * 释放 GPU 资源
     */
    public void dispose() {
        if (glVboId >= 0) {
            org.lwjgl.opengl.GL15.glDeleteBuffers(glVboId);
            glVboId = -1;
        }
        vertexData = null;
    }
}
