package daamky.ua;

import daamky.ua.api.module.impl.visual.Atmosphere;
import daamky.ua.manager.Manager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Engine implements ModInitializer, ClientModInitializer {

    public static final String MOD_ID = "daamky";
    public static final Identifier ATMOSPHERE_PACK_ID = Identifier.fromNamespaceAndPath(MOD_ID, "atmosphere");

    private Manager manager;
    private boolean initialized;

    // fabric.mod.json объявляет Engine в entrypoint "main", поэтому нужен ModInitializer.
    // ClientModInitializer оставлен на случай, если Engine указан и в "client"; флаг не даёт инициализироваться дважды.
    @Override
    public void onInitialize() {
        init();
    }

    @Override
    public void onInitializeClient() {
        init();
    }

    private void init() {
        if (initialized) return;
        initialized = true;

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

        this.manager = new Manager();
        this.manager.initClient();

        Minecraft.getInstance().execute(this::copyBundledShader);

        Minecraft.getInstance().execute(() -> {
            Atmosphere atmosphere = Atmosphere.getInstance();
            if (atmosphere != null && atmosphere.isEnabled()) {
                atmosphere.onEnable();
            }
        });
    }

    private void copyBundledShader() {
        try {
            Path shaderDir = Minecraft.getInstance().gameDirectory.toPath().resolve("shaderpacks");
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

    public Manager getManager() {
        return manager;
    }
}
