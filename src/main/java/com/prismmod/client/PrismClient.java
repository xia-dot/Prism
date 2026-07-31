package com.prismmod.client;

import com.prismmod.PrismMod;
import com.prismmod.render.chunk.PrismChunkBuilder;
import com.prismmod.render.culling.EntityCuller;
import com.prismmod.render.culling.FrustumCuller;
import com.prismmod.render.pipeline.DrawCallBatcher;
import com.prismmod.render.pipeline.RenderStateManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端事件注册中心
 * 使用 Fabric API 事件替代不必要的 Mixin 注入。
 */
public class PrismClient {

    private static final KeyBinding OPEN_CONFIG_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.prism.open_config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.prism")
    );

    public static void register() {
        PrismMod.LOGGER.info("[Prism] Registering client events...");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_CONFIG_KEY.wasPressed()) {
                client.setScreen(new com.prismmod.client.gui.PrismOptionsScreen(null));
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (PrismMod.getConfig() != null && PrismMod.getConfig().showFpsOverlay) {
                renderFpsOverlay(drawContext);
            }
        });

        DrawCallBatcher.init();
        RenderStateManager.init();
        FrustumCuller.init();
        EntityCuller.init();
        PrismChunkBuilder.init();

        PrismMod.LOGGER.info("[Prism] All subsystems registered.");
    }

    private static void renderFpsOverlay(net.minecraft.client.gui.DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        int fps = client.getCurrentFps();
        String text = String.format("Prism | FPS: %d | Chunks: %s | Entities culled: %d",
                fps,
                PrismChunkBuilder.getStatsString(),
                EntityCuller.getCulledCount());

        ctx.drawText(client.textRenderer, text, 4, 4, 0x00FF00, true);
    }
}
