package com.prismmod.client.gui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * ModMenu 集成
 * 在模组列表中为 Prism 添加配置按钮入口。
 * 注意：ModMenu 是可选依赖，此接口仅在 ModMenu 存在时生效。
 */
public class PrismModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return PrismOptionsScreen::new;
    }
}
