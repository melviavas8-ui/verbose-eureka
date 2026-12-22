package ru.morevisuals.loader;

import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.SpecialGuiElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterTick;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.morevisuals.loader.gui.PictureRenderer;
import ru.morevisuals.loader.gui.BackdropRenderer;

public final class LoaderEntrypoint implements ClientModInitializer {
   public static final String dx = "morevisuals";

   public void onInitializeClient() {
      Category category = Category.create(Identifier.of("morevisuals", "main"));
      KeyBinding keyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.morevisuals.atelier", Type.KEYSYM, 344, category));
      KeyBinding keyBinding2 = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.morevisuals.shade", Type.KEYSYM, 74, category));
      MvHooks.shadeKey = keyBinding2::matchesKey;
      KeyBinding keyBinding3 = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.morevisuals.emotes", Type.KEYSYM, 66, category));
      MvHooks.emoteKey = keyBinding3::matchesKey;
      KeyBinding keyBinding4 = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.morevisuals.zoom", Type.KEYSYM, 67, category));
      MvHooks.zoomHeld = keyBinding4::isPressed;
      HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.of("morevisuals", "hud"), (context, tickCounter) -> MvHooks.hud.render(context, tickCounter));
      LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(entityType, livingEntityRenderer, registrationHelper, context2) -> {
         if (livingEntityRenderer instanceof PlayerEntityRenderer playerEntityRenderer) {
            registrationHelper.register(new CosmeticFeatureRenderer(playerEntityRenderer));
         }
      });
      SpecialGuiElementRegistry.register(context3 -> new PictureRenderer(context3.vertexConsumers()));
      SpecialGuiElementRegistry.register(context4 -> new BackdropRenderer(context4.vertexConsumers()));

      ClientTickEvents.START_CLIENT_TICK.register((StartTick)client2 -> ZakoBridge.fe());
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client3 -> {
         while (keyBinding.wasPressed()) {
            MvHooks.key.pressed("atelier");
         }

         while (keyBinding2.wasPressed()) {
            MvHooks.key.pressed("shade");
         }

         while (keyBinding3.wasPressed()) {
            MvHooks.key.pressed("emotes");
         }

         MvHooks.tick.tick(client3);
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client4 -> {
         MvHooks.stop.stopping();

      });
      MvHooks.a_recovered1 = ShaderSources::c;
      ru.morevisuals.MoreVisualsClient.bootstrap();

   }


}
