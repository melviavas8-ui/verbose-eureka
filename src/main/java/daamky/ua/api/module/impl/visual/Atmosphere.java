package daamky.ua.api.module.impl.visual;

import com.mojang.blaze3d.pipeline.RenderTarget;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public class Atmosphere extends Module {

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
        applyResourcePack(resourcePack.getValue());
        applyShader(shader.getValue());
    }

    @Override
    public void onDisable() {
        applyResourcePack(false);
        applyShader(false);
    }

    private void applyResourcePack(boolean enabled) {
        Minecraft mc = Minecraft.getInstance();
        // Пока игра не дошла до загрузки опций, трогать ресурспаки нельзя
        if (mc == null || mc.options == null) return;

        String id = "daamky:atmosphere";
        boolean changed;
        if (enabled) {
            changed = !mc.options.resourcePacks.contains(id);
            if (changed) mc.options.resourcePacks.add(id);
        } else {
            changed = mc.options.resourcePacks.remove(id);
        }
        if (!changed) return;

        mc.options.save();
        mc.reloadResourcePacks();
    }

    private void applyShader(boolean enabled) {
        if (!FabricLoader.getInstance().isModLoaded("iris")) return;
        try {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            Object config = iris.getMethod("getIrisConfig").invoke(null);
            config.getClass().getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, enabled);
        } catch (Throwable t) {
            System.err.println("[Atmosphere] Shader toggle failed: " + t.getMessage());
        }
    }
}
