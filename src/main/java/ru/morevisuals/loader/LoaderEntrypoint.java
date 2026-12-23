package ru.morevisuals.loader;

import com.mojang.blaze3d.platform.InputConstants.Type;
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
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterTick;
import ru.morevisuals.loader.gui.PictureRenderer;
import ru.morevisuals.loader.gui.BackdropRenderer;

public final class LoaderEntrypoint implements ClientModInitializer {
   public static final String dx = "morevisuals";

   public void onInitializeClient() {
      Category category = Category.register(Identifier.fromNamespaceAndPath("morevisuals", "main"));
      KeyMapping keyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.morevisuals.atelier", Type.KEYSYM, 344, category));
      KeyMapping keyBinding2 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.morevisuals.shade", Type.KEYSYM, 74, category));
      MvHooks.shadeKey = keyBinding2::matches;
      KeyMapping keyBinding3 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.morevisuals.emotes", Type.KEYSYM, 66, category));
      MvHooks.emoteKey = keyBinding3::matches;
      KeyMapping keyBinding4 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.morevisuals.zoom", Type.KEYSYM, 67, category));
      MvHooks.zoomHeld = keyBinding4::isDown;
      HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("morevisuals", "hud"), (context, tickCounter) -> {
         if (daamky.gui.GuiStyle.exiled()) {
            MvHooks.hud.render(context, tickCounter);
         }
      });
      LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(entityType, livingEntityRenderer, registrationHelper, context2) -> {
         if (livingEntityRenderer instanceof AvatarRenderer playerEntityRenderer) {
            registrationHelper.register(new CosmeticFeatureRenderer(playerEntityRenderer));
         }
      });
      SpecialGuiElementRegistry.register(context3 -> new PictureRenderer(context3.vertexConsumers()));
      SpecialGuiElementRegistry.register(context4 -> new BackdropRenderer(context4.vertexConsumers()));

      ClientTickEvents.START_CLIENT_TICK.register((StartTick)client2 -> ZakoBridge.fe());
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client3 -> {
         while (keyBinding.consumeClick()) {
            // Daamky: the screen opens from the "MV Settings" module (Right Shift is Daamky's ClickGUI).
         }

         while (keyBinding2.consumeClick()) {
            MvHooks.key.pressed("shade");
         }

         while (keyBinding3.consumeClick()) {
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
