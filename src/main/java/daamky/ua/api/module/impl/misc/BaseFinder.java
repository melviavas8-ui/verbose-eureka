package daamky.ua.api.module.impl.misc;

import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.PacketEvent;
import daamky.ua.api.events.impl.WorldRenderEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.module.impl.misc.basefinder.BaseFinderCam;
import daamky.ua.api.module.impl.misc.basefinder.BaseFinderChat;
import daamky.ua.api.module.impl.misc.basefinder.BaseFinderConfig;
import daamky.ua.api.module.impl.misc.basefinder.BaseFinderEngine;
import daamky.ua.api.module.impl.misc.basefinder.BaseFinderScan;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.MultiModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

/**
 * Automatic tunnel digger that looks for bases: digs a straight tunnel, eats, drinks potions, leaves on low HP and
 * reports containers it passes. All settings live in the normal module menu.
 */
public final class BaseFinder extends Module {
   private final ModeSetting ore = this.register(new ModeSetting("Ore", "Ore block the bot works with.", "Diamond", "Diamond", "Emerald"));
   private final NumberSetting minDurability = this.register(new NumberSetting("Min durability %", "Stop when the pickaxe durability is at or below this percent.", 5.0, 1.0, 50.0, 1.0));
   private final NumberSetting eatBelow = this.register(new NumberSetting("Eat at saturation", "Eat when saturation is at or below this value.", 5.0, 0.0, 20.0, 1.0));
   private final BooleanSetting drinkSpeed = this.register(new BooleanSetting("Drink speed", "Drink a Speed potion from the offhand when the effect runs out.", true));
   private final BooleanSetting drinkInvis = this.register(new BooleanSetting("Drink invisibility", "Drink an Invisibility potion from the offhand when the effect runs out.", true));
   private final NumberSetting leaveHp = this.register(new NumberSetting("Leave at HP", "Stop and go to /hub when health is at or below this value.", 10.0, 1.0, 20.0, 1.0));
   private final BooleanSetting fixedHeight = this.register(new BooleanSetting("Fixed height", "Dig at a set Y level instead of the level where it was started.", false));
   private final NumberSetting digHeight = this.register(new NumberSetting("Dig height", "Y level of the tunnel.", 0.0, -64.0, 320.0, 1.0));
   private final StringSetting regionPhrase = this.register(new StringSetting("Region phrase", "Chat text that means the region intersects someone else's. Empty = default.", "", 96));
   private final BooleanSetting chat = this.register(new BooleanSetting("Chat messages", "Show status messages in the chat.", true));
   private final BooleanSetting notifyFinds = this.register(new BooleanSetting("Report finds", "Write found containers to the chat.", true));
   private final MultiModeSetting finds = this.register(new MultiModeSetting("Finds", "Containers to report.", BaseFinderScan.KIND_NAMES, BaseFinderScan.KIND_NAMES));
   private boolean pendingStart;
   private boolean started;

   public BaseFinder() {
      super("BaseFinder", "Digs a tunnel and reports bases it finds.", ModuleCategory.MISC);
      this.digHeight.setVisible(() -> this.fixedHeight.getValue());
      this.finds.setVisible(() -> this.notifyFinds.getValue());
   }

   private void syncConfig() {
      BaseFinderConfig.emerald = this.ore.is("Emerald");
      BaseFinderConfig.durabilityPercent = (int)Math.round(this.minDurability.getValue());
      BaseFinderConfig.eatSaturation = (int)Math.round(this.eatBelow.getValue());
      BaseFinderConfig.drinkSpeed = this.drinkSpeed.getValue();
      BaseFinderConfig.drinkInvis = this.drinkInvis.getValue();
      BaseFinderConfig.leaveHp = (int)Math.round(this.leaveHp.getValue());
      BaseFinderConfig.digHeight = this.fixedHeight.getValue() ? Integer.valueOf((int)Math.round(this.digHeight.getValue())) : null;
      BaseFinderConfig.intersectPhrase = this.regionPhrase.getValue();
      BaseFinderConfig.chat = this.chat.getValue();
      BaseFinderConfig.notifyFinds = this.notifyFinds.getValue();
      int mask = 0;
      for (int i = 0; i < BaseFinderScan.KIND_NAMES.length; i++) {
         if (this.finds.isSelected(BaseFinderScan.KIND_NAMES[i])) {
            mask |= 1 << i;
         }
      }

      BaseFinderConfig.findMask = mask;
   }

   @Override
   protected void onEnable() {
      this.syncConfig();
      BaseFinderScan.reset();
      this.pendingStart = true;
      this.started = false;
   }

   @Override
   protected void onDisable() {
      this.pendingStart = false;
      this.started = false;
      if (BaseFinderEngine.isEnabled()) {
         BaseFinderEngine.stop(Minecraft.getInstance(), null);
      }
   }

   @Override
   public void onTick(Minecraft client) {
      if (!this.isEnabled()) {
         return;
      }

      this.syncConfig();
      if (client == null || client.player == null || client.level == null) {
         return;
      }

      if (this.pendingStart) {
         this.pendingStart = false;
         BaseFinderEngine.toggle(client);
         this.started = BaseFinderEngine.isEnabled();
         if (!this.started) {
            this.setEnabled(false);
         }

         return;
      }

      if (!this.started) {
         return;
      }

      BaseFinderEngine.tick(client);
      if (!BaseFinderEngine.isEnabled()) {
         this.started = false;
         this.setEnabled(false);
      }
   }

   @SubscribeEvent
   private void onRender(WorldRenderEvent event) {
      if (this.isEnabled() && this.started) {
         BaseFinderCam.frame();
      }
   }

   @SubscribeEvent
   private void onPacket(PacketEvent event) {
      if (event.isReceive() && event.getPacket() instanceof ClientboundSystemChatPacket packet) {
         BaseFinderChat.push(packet.content().getString());
      }
   }
}
