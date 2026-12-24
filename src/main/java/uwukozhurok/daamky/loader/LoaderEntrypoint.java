package uwukozhurok.daamky.loader;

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
import uwukozhurok.daamky.loader.gui.PictureRenderer;
import uwukozhurok.daamky.loader.gui.BackdropRenderer;

public final class LoaderEntrypoint implements ClientModInitializer {
   public static final String dx = "qjangle";

   public void onInitializeClient() {
      Category category = Category.register(Identifier.fromNamespaceAndPath("qjangle", "main"));
      KeyMapping keyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.qjangle.atelier", Type.KEYSYM, 344, category));
      KeyMapping keyBinding2 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.qjangle.shade", Type.KEYSYM, 74, category));
      QjangleHooks.shadeKey = keyBinding2::matches;
      KeyMapping keyBinding3 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.qjangle.emotes", Type.KEYSYM, 66, category));
      QjangleHooks.emoteKey = keyBinding3::matches;
      KeyMapping keyBinding4 = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.qjangle.zoom", Type.KEYSYM, 67, category));
      QjangleHooks.zoomHeld = keyBinding4::isDown;
      HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("qjangle", "hud"), (context, tickCounter) -> {
         if (daamky.gui.GuiStyle.exiled()) {
            QjangleHooks.hud.render(context, tickCounter);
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
            // Daamky: the screen opens from the "Qjangle Settings" module (Right Shift is Daamky's ClickGUI).
         }

         while (keyBinding2.consumeClick()) {
            QjangleHooks.key.pressed("shade");
         }

         while (keyBinding3.consumeClick()) {
            QjangleHooks.key.pressed("emotes");
         }

         QjangleHooks.tick.tick(client3);
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client4 -> {
         QjangleHooks.stop.stopping();

      });
      QjangleHooks.a_recovered1 = ShaderSources::c;
      uwukozhurok.daamky.DaamkyClient.bootstrap();

   }


}
