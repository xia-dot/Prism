package com.prismmod.render.pipeline;

import com.prismmod.PrismMod;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/**
 * 渲染状态管理器
 * 追踪并最小化 OpenGL 状态切换，避免冗余的 gl 调用。
 * 
 * 原理：维护一份当前 GL 状态的"影子缓存"，每次设置状态前先检查是否已为目标值，
 * 如果相同则跳过该 gl 调用。
 */
public class RenderStateManager {

    // 影子状态缓存
    private static int currentBoundTexture = 0;
    private static int currentBoundVBO = 0;
    private static int currentBoundVAO = 0;
    private static int currentShaderProgram = 0;
    private static boolean blendEnabled = false;
    private static boolean depthTestEnabled = true;
    private static boolean cullFaceEnabled = true;
    private static int cullFaceMode = GL11.GL_BACK;
    private static int activeTextureUnit = GL13.GL_TEXTURE0;
    private static int blendSrcFactor = GL11.GL_ONE;
    private static int blendDstFactor = GL11.GL_ZERO;

    public static void init() {
        PrismMod.LOGGER.info("[Prism] RenderStateManager initialized.");
    }

    /**
     * 智能绑定纹理 - 仅在纹理 ID 变化时调用 glBindTexture
     */
    public static void prism$bindTexture(int textureId) {
        if (textureId != currentBoundTexture) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
            currentBoundTexture = textureId;
        }
    }

    /**
     * 智能绑定 VBO
     */
    public static void prism$bindVBO(int vboId) {
        if (vboId != currentBoundVBO) {
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboId);
            currentBoundVBO = vboId;
        }
    }

    /**
     * 智能绑定 VAO
     */
    public static void prism$bindVAO(int vaoId) {
        if (vaoId != currentBoundVAO) {
            GL30.glBindVertexArray(vaoId);
            currentBoundVAO = vaoId;
        }
    }

    /**
     * 智能切换着色器程序
     */
    public static void prism$useProgram(int programId) {
        if (programId != currentShaderProgram) {
            GL20.glUseProgram(programId);
            currentShaderProgram = programId;
        }
    }

    /**
     * 智能启用/禁用混合
     */
    public static void prism$setBlend(boolean enabled) {
        if (enabled != blendEnabled) {
            if (enabled) GL11.glEnable(GL11.GL_BLEND);
            else GL11.glDisable(GL11.GL_BLEND);
            blendEnabled = enabled;
        }
    }

    /**
     * 智能设置混合因子
     */
    public static void prism$blendFunc(int src, int dst) {
        if (src != blendSrcFactor || dst != blendDstFactor) {
            GL11.glBlendFunc(src, dst);
            blendSrcFactor = src;
            blendDstFactor = dst;
        }
    }

    /**
     * 智能切换活动纹理单元
     */
    public static void prism$activeTexture(int textureUnit) {
        if (textureUnit != activeTextureUnit) {
            GL13.glActiveTexture(textureUnit);
            activeTextureUnit = textureUnit;
        }
    }

    /**
     * 帧开始时重置影子状态（防止跨帧状态污染）
     */
    public static void resetFrameState() {
        currentBoundTexture = -1;
        currentBoundVBO = -1;
        currentBoundVAO = -1;
        currentShaderProgram = -1;
    }
}
