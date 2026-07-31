package com.prismmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Prism 配置管理
 * 所有优化选项均可通过此配置类开关控制。
 */
public class PrismConfig {

    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("prism.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // ===== 渲染管线 =====
    public boolean enableBatchedRendering = true;
    public int batchSize = 256;

    // ===== 区块系统 =====
    public boolean enableAsyncChunkBuild = true;
    public int chunkBuildThreads = Math.max(1, Runtime.getRuntime().availableProcessors() / 3);
    public boolean enableCompactVertexFormat = true;
    public int chunkUpdateDistance = 12;

    // ===== 剔除系统 =====
    public boolean enableFrustumCulling = true;
    public boolean enableBackfaceCulling = true;
    public boolean useOcclusionCulling = true;
    public double entityCullingDistance = 64.0;
    public boolean enableEntityCulling = true;

    // ===== 方块实体烘焙 =====
    public boolean enableBlockEntityBaking = true;
    public boolean enableEnhancedBlockEntities = true;

    // ===== 视觉增强 =====
    public boolean enableSmoothLighting = false;
    public boolean enableBetterGrass = false;
    public boolean enableConnectedTextures = false;
    public int renderDistanceOverride = -1; // -1 = 使用原版设置

    // ===== 调试 =====
    public boolean showDebugOverlay = false;
    public boolean logChunkBuildTimes = false;
    public boolean showFpsOverlay = false;

    public static PrismConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                PrismConfig cfg = GSON.fromJson(json, PrismConfig.class);
                if (cfg != null) return cfg;
            } catch (Exception e) {
                PrismMod.LOGGER.warn("[Prism] Failed to load config, using defaults.", e);
            }
        }
        return new PrismConfig();
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
            PrismMod.LOGGER.info("[Prism] Config saved to {}", CONFIG_PATH);
        } catch (IOException e) {
            PrismMod.LOGGER.error("[Prism] Failed to save config!", e);
        }
    }

    public void logStatus() {
        PrismMod.LOGGER.info("[Prism] Config: batchedRendering={}, asyncChunkBuild={}, threads={}",
                enableBatchedRendering, enableAsyncChunkBuild, chunkBuildThreads);
        PrismMod.LOGGER.info("[Prism] Config: frustumCulling={}, backfaceCulling={}, entityCulling={}",
                enableFrustumCulling, enableBackfaceCulling, enableEntityCulling);
        PrismMod.LOGGER.info("[Prism] Config: blockEntityBaking={}, compactVertex={}",
                enableBlockEntityBaking, enableCompactVertexFormat);
    }
}
