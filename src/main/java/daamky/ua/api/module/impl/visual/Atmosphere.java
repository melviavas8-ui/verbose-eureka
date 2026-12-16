package daamky.ua.api.module.impl.visual;

import com.mojang.blaze3d.pipeline.RenderTarget;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.util.concurrent.CompletableFuture;

public class Atmosphere extends Module {

    private static final String SHADER_PACK_NAME = "atmosphere.zip";

    private static Atmosphere instance;

    private final BooleanSetting resourcePack = this.register(new BooleanSetting("ResourcePack", "Toggle built-in resource pack", false));
    private final BooleanSetting shader = this.register(new BooleanSetting("Shader", "Toggle Iris shaders", false));

    public Atmosphere() {
        super("Atmosphere", "Встроенный ресурспак и шейдер", ModuleCategory.VISUAL);
        this.resourcePack.addListener((setting, oldValue, newValue) -> {
            if (this.isEnabled()) applyResourcePack(newValue);
        });
        this.shader.addListener((setting, oldValue, newValue) -> {
            if (this.isEnabled()) applyShader(newValue);
        });
        instance = this;
    }

    public static Atmosphere getInstance() {
        return instance;
    }

    /** Вызывается из WorldRendererMixin. Модуль ничего не рисует сам, метод оставлен как пустая заглушка. */
    public void render(RenderTarget target) {
    }

    @Override
    public void onEnable() {
        boolean wantShader = shader.getValue();
        CompletableFuture<Void> reload = applyResourcePack(resourcePack.getValue());
        runAfter(reload, () -> applyShader(wantShader));
    }

    @Override
    public void onDisable() {
        CompletableFuture<Void> reload = applyResourcePack(false);
        runAfter(reload, () -> applyShader(false));
    }

    /** Шейдер применяем только после того, как закончилась перезагрузка ресурспаков, чтобы они не мешали друг другу. */
    private void runAfter(CompletableFuture<Void> reload, Runnable action) {
        if (reload == null) {
            action.run();
            return;
        }
        reload.whenComplete((r, t) -> Minecraft.getInstance().execute(action));
    }

    private CompletableFuture<Void> applyResourcePack(boolean enabled) {
        Minecraft mc = Minecraft.getInstance();
        // Пока игра не дошла до загрузки опций, трогать ресурспаки нельзя
        if (mc == null || mc.options == null) return null;

        String id = "daamky:atmosphere";
        boolean listed = mc.options.resourcePacks.contains(id);
        if (enabled) {
            if (!listed) mc.options.resourcePacks.add(id);
        } else {
            if (!listed) return null;
            mc.options.resourcePacks.remove(id);
        }
        mc.options.save();
        // При включении перезагружаем всегда: id мог уже лежать в options.txt, а сам пак при этом быть неактивным
        return mc.reloadResourcePacks();
    }

    private void applyShader(boolean enabled) {
        if (!FabricLoader.getInstance().isModLoaded("iris")) return;
        try {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            Object config = iris.getMethod("getIrisConfig").invoke(null);
            Class<?> cfg = config.getClass();
            if (enabled) {
                // Выбираем именно встроенный шейдерпак, а не тот, что был выбран раньше
                cfg.getMethod("setShaderPackName", String.class).invoke(config, SHADER_PACK_NAME);
            }
            cfg.getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, enabled);
        } catch (Throwable t) {
            System.err.println("[Atmosphere] Shader toggle failed: " + t);
        }
    }
}
