package daamky.ua.api.module.impl.visual;

import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

public class Atmosphere extends Module {

    private final BooleanSetting resourcePack = new BooleanSetting("ResourcePack", false);
    private final BooleanSetting shader = new BooleanSetting("Shader", false);

    public Atmosphere() {
        super("Atmosphere", "Встроенный ресурспак и шейдер", ModuleCategory.VISUAL);
        this.register(resourcePack);
        this.register(shader);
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
        MinecraftClient mc = MinecraftClient.getInstance();
        String id = "daamky:atmosphere";
        if (enabled) {
            if (!mc.options.resourcePacks.contains(id)) {
                mc.options.resourcePacks.add(id);
            }
        } else {
            mc.options.resourcePacks.remove(id);
        }
        mc.options.write();
        mc.reloadResources();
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