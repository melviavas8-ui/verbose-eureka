package daamky.ua;

import daamky.ua.api.module.ModuleManager;
import daamky.ua.api.module.impl.visual.Atmosphere;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Engine implements ClientModInitializer {

    public static final String MOD_ID = "daamky";
    public static final Identifier ATMOSPHERE_PACK_ID = Identifier.of(MOD_ID, "atmosphere");

    private ModuleManager manager;

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("sodium") || !FabricLoader.getInstance().isModLoaded("iris")) {
            throw new RuntimeException("!!! НЕ УСТАНОВЛЕН Sodium/Iris !!!");
        }

        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container ->
                ResourceManagerHelper.registerBuiltinResourcePack(
                        ATMOSPHERE_PACK_ID,
                        container,
                        ResourcePackActivationType.NORMAL
                )
        );

        this.manager = new ModuleManager();
        this.manager.initClient();

        MinecraftClient.getInstance().execute(this::copyBundledShader);

        MinecraftClient.getInstance().execute(() -> {
            Atmosphere atmosphere = ModuleManager.getModule(Atmosphere.class);
            if (atmosphere != null && atmosphere.isEnabled()) {
                atmosphere.onEnable();
            }
        });
    }

    private void copyBundledShader() {
        try {
            Path shaderDir = MinecraftClient.getInstance().runDirectory.toPath().resolve("shaderpacks");
            Path target = shaderDir.resolve("atmosphere.zip");
            if (Files.exists(target)) return;

            try (InputStream in = getClass().getResourceAsStream("/shaderpacks/atmosphere.zip")) {
                if (in == null) return;
                Files.createDirectories(shaderDir);
                Files.copy(in, target);
            }
        } catch (Exception e) {
            System.err.println("[Atmosphere] Не удалось скопировать шейдер: " + e.getMessage());
        }
    }

    public ModuleManager getManager() {
        return manager;
    }
}