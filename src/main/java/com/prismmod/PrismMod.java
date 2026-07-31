package com.prismmod;

import com.prismmod.client.PrismClient;
import com.prismmod.compat.ModCompatibility;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Prism - 高性能渲染优化模组
 * 对标 Sodium，通过重写渲染管线、区块构建器和智能剔除来大幅提升帧率。
 */
public class PrismMod implements ClientModInitializer {

    public static final String MOD_ID = "prism";
    public static final String MOD_NAME = "Prism";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static PrismConfig config;
    private static boolean initialized = false;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[Prism] Initializing rendering optimization engine...");

        // 检测冲突模组
        ModCompatibility.checkConflicts();

        // 加载配置
        config = PrismConfig.load();
        config.logStatus();

        // 注册客户端事件
        PrismClient.register();

        // 生命周期钩子
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (config != null) {
                config.save();
            }
        });

        initialized = true;
        LOGGER.info("[Prism] Rendering engine initialized successfully.");
    }

    public static PrismConfig getConfig() {
        return config;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
