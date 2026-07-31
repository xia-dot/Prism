package com.prismmod.compat;

import com.prismmod.PrismMod;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * 模组兼容性检测层
 * 在模组初始化时检测已知冲突模组，并给出警告或自动禁用冲突功能。
 * 
 * 已知冲突：
 * - Sodium：与 Prism 渲染引擎完全冲突（fabric.mod.json breaks 已声明）
 * - OptiFine：与 Prism Mixin 注入冲突
 * - Iris：部分兼容，需要特殊处理着色器管线
 * - Entity Culling：功能重复，自动禁用 Prism 内置实体剔除
 * - Enhanced Block Entities：功能重复，自动禁用 Prism 内置方块实体烘焙
 */
public class ModCompatibility {

    private static boolean sodiumPresent = false;
    private static boolean optifinePresent = false;
    private static boolean irisPresent = false;
    private static boolean entityCullingPresent = false;
    private static boolean ebePresent = false;

    /**
     * 检测已知冲突模组并输出警告
     */
    public static void checkConflicts() {
        FabricLoader loader = FabricLoader.getInstance();

        sodiumPresent = loader.isModLoaded("sodium");
        optifinePresent = loader.isModLoaded("optifine");
        irisPresent = loader.isModLoaded("iris");
        entityCullingPresent = loader.isModLoaded("entityculling");
        ebePresent = loader.isModLoaded("enhancedblockentities");

        List<String> warnings = new ArrayList<>();

        if (sodiumPresent) {
            warnings.add("Sodium detected! Prism and Sodium cannot coexist - Prism will disable itself.");
        }

        if (optifinePresent) {
            warnings.add("OptiFine detected! Prism is incompatible with OptiFine - Prism will disable itself.");
        }

        if (irisPresent) {
            PrismMod.LOGGER.info("[Prism] Iris Shaders detected - shader compatibility mode enabled.");
        }

        if (entityCullingPresent) {
            PrismMod.LOGGER.info("[Prism] Entity Culling mod detected - disabling Prism built-in entity culling.");
            // 自动禁用 Prism 的实体剔除，让 Entity Culling 模组接管
            if (PrismMod.getConfig() != null) {
                PrismMod.getConfig().enableEntityCulling = false;
            }
        }

        if (ebePresent) {
            PrismMod.LOGGER.info("[Prism] Enhanced Block Entities detected - disabling Prism block entity baking.");
            if (PrismMod.getConfig() != null) {
                PrismMod.getConfig().enableBlockEntityBaking = false;
            }
        }

        // 输出所有警告
        for (String warning : warnings) {
            PrismMod.LOGGER.warn("[Prism] COMPATIBILITY WARNING: {}", warning);
        }

        // 如果存在致命冲突，记录但不在此处禁用（由主入口判断）
        if (sodiumPresent || optifinePresent) {
            PrismMod.LOGGER.error("[Prism] FATAL CONFLICT detected. Prism rendering engine will be DISABLED.");
        }
    }

    /**
     * 是否存在致命冲突（需要完全禁用 Prism）
     */
    public static boolean hasFatalConflict() {
        return sodiumPresent || optifinePresent;
    }

    public static boolean isSodiumPresent() { return sodiumPresent; }
    public static boolean isOptifinePresent() { return optifinePresent; }
    public static boolean isIrisPresent() { return irisPresent; }
    public static boolean isEntityCullingPresent() { return entityCullingPresent; }
    public static boolean isEbePresent() { return ebePresent; }
}
