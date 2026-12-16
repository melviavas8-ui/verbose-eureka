package daamky.ua;

import daamky.ua.api.module.ModuleManager;
import daamky.ua.api.module.impl.visual.Atmosphere;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Engine implements ClientModInitializer {

    public static final String MOD_ID = "daamky";
    public static final ResourceLocation ATMOSPHERE_PACK_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "atmosphere");

    private ModuleManager manager;

    @Override
    public void onInitializeClient() {
        // 1. Жёсткая проверка Sodium + Iris
        if (!FabricLoader.getInstance().isModLoaded("sodium")
                || !FabricLoader.getInstance().isModLoaded("iris")) {
            throw new RuntimeException("!!! НЕ УСТАНОВЛЕН Sodium/Iris !!!");
        }

        // 2. Регистрация встроенного ресурспака (папка src/main/resources/resourcepacks/atmosphere)
        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container ->
                ResourceManagerHelper.registerBuiltinResourcePack(
                        ATMOSPHERE_PACK_ID,
                        container,
                        ResourcePackActivationType.NORMAL
                )
        );

        // 3. Инициализация менеджера модулей (как было у тебя)
        this.manager = new ModuleManager();
        this.manager.initClient();

        // 4. Копирование шейдера из ресурсов мода в папку shaderpacks (если есть)
        Minecraft.getInstance().execute(this::copyBundledShader);

        // 5. Синхронизация состояния модуля Atmosphere после старта
        Minecraft.getInstance().execute(() -> {
            Atmosphere atmosphere = ModuleManager.getModule(Atmosphere.class);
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

    public ModuleManager getManager() {
        return manager;
    }
}