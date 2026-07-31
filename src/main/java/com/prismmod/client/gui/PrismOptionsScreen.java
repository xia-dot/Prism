package com.prismmod.client.gui;

import com.prismmod.PrismConfig;
import com.prismmod.PrismMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Prism 配置界面
 * 游戏内可视化配置面板，所有优化选项均可实时切换。
 * 使用 ButtonWidget 实现开关切换（兼容 1.21 API）。
 */
public class PrismOptionsScreen extends Screen {

    private final Screen parent;
    private PrismConfig config;

    public PrismOptionsScreen(Screen parent) {
        super(Text.literal("Prism Rendering Options"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        config = PrismMod.getConfig();
        if (config == null) return;

        int centerX = this.width / 2;
        int startY = 30;
        int rowHeight = 24;
        int buttonWidth = 200;
        int row = 0;

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Batched Rendering",
                () -> config.enableBatchedRendering,
                v -> config.enableBatchedRendering = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Async Chunk Build",
                () -> config.enableAsyncChunkBuild,
                v -> config.enableAsyncChunkBuild = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Compact Vertex Format",
                () -> config.enableCompactVertexFormat,
                v -> config.enableCompactVertexFormat = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Frustum Culling",
                () -> config.enableFrustumCulling,
                v -> config.enableFrustumCulling = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Backface Culling",
                () -> config.enableBackfaceCulling,
                v -> config.enableBackfaceCulling = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Entity Culling",
                () -> config.enableEntityCulling,
                v -> config.enableEntityCulling = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "Block Entity Baking",
                () -> config.enableBlockEntityBaking,
                v -> config.enableBlockEntityBaking = v);

        addToggleRow(centerX, startY, rowHeight, buttonWidth, row++, "FPS Overlay",
                () -> config.showFpsOverlay,
                v -> config.showFpsOverlay = v);

        // Done button
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> {
            config.save();
            MinecraftClient.getInstance().setScreen(parent);
        }).dimensions(centerX - buttonWidth / 2, startY + (row + 1) * rowHeight, buttonWidth, 20).build());
    }

    private void addToggleRow(int cx, int sy, int rh, int bw, int row,
                               String label, java.util.function.BooleanSupplier getter,
                               java.util.function.Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(
                Text.literal(label + ": " + (getter.getAsBoolean() ? "ON" : "OFF")),
                button -> {
                    boolean newVal = !getter.getAsBoolean();
                    setter.accept(newVal);
                    button.setMessage(Text.literal(label + ": " + (newVal ? "ON" : "OFF")));
                }
        ).dimensions(cx - bw / 2, sy + row * rh, bw, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Prism v0.1.0"),
                this.width / 2, 10, 0xFFFFFF);
    }

    @Override
    public void close() {
        if (config != null) config.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}