package uwukozhurok.daamky.system;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.AllowChat;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.ModifyGame;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class StreamerFeature extends Feature {
   private SettingTypes.BooleanSetting bp;
   private SettingTypes.BooleanSetting aq;
   public static final String df = "system.streamer";
   private SettingTypes.BooleanSetting m;
   private static boolean j;
   static final Pattern h = Pattern.compile(
      "(?i)(?:x\\s*[:=]?\\s*)?-?\\d{1,8}(?:[.,]\\d+)?[\\s,;/]+(?:y\\s*[:=]?\\s*)?-?\\d{1,8}(?:[.,]\\d+)?[\\s,;/]+(?:z\\s*[:=]?\\s*)?-?\\d{1,8}(?:[.,]\\d+)?"
   );
   private SettingTypes.BooleanSetting bd;
   public static int wy;
   private final Map<UUID, Integer> ad = new HashMap();

   public static boolean dl() {
      StreamerFeature streamerFeature = a();
      return streamerFeature != null && (Boolean)streamerFeature.aq.a();
   }

   private static @Nullable StreamerFeature a() {
      return ClientRuntime.a_method249().b("system.streamer") instanceof StreamerFeature streamerFeature2 && ClientRuntime.a_method249().c("system.streamer") ? streamerFeature2 : null;
   }

   @Override
   protected void ah() {
      {
         QjangleHooks.streamer = false;
      }
   }

   public static boolean ab() {
      return a() != null;
   }

   public StreamerFeature() {
      super(
         FeatureDescriptor.b("system.streamer")
            .a(FeatureCategory.SETTINGS)
            .a("user")
            .a(0, 0)
            .c("streamer", "streamer mode", "стрим", "стример", "стример-режим", "скрыть координаты")
            .a()
      );
   }

   public static Component a(Component text2) {
      String string = text2.getString();
      Matcher matcher2 = h.matcher(string);
      ArrayList<int[]> items = new ArrayList();

      while (matcher2.find()) {
         items.add(new int[]{matcher2.start(), matcher2.end()});
      }

      if (items.isEmpty()) {
         return text2;
      }

      MutableComponent mutableText = Component.empty();
      int[] values = new int[]{0};
      text2.visit((style, text3) -> {
         StringBuilder stringBuilder = new StringBuilder();

         for (int index = 0; index < text3.length(); index++) {
            int value;
            int[] values2;
            {
               value = values[0] + index;
               values2 = null;
               Iterator iterator2 = items.iterator();
            }

            for (int[] values3 : items) {
               if (value >= values3[0] && value < values3[1]) {
                  values2 = values3;
               }
            }

            if (values2 == null) {
               stringBuilder.append(text3.charAt(index));
            } else if (value == values2[0]) {
               {
                  stringBuilder.append("•••");
               }
            }
         }

         values[0] += text3.length();
         if (!stringBuilder.isEmpty()) {
            mutableText.append(Component.literal(stringBuilder.toString()).withStyle(style));
         }

         return Optional.empty();
      }, Style.EMPTY);
      return mutableText;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bd = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".chat_coords", true));
      this.m = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".messages", true));
      this.aq = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".nicks", false));
      this.bp = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".track", false));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.streamer = true;
      if (!j) {
         j = true;
         ClientReceiveMessageEvents.MODIFY_GAME.register((ModifyGame)(text4, enabled) -> {
            StreamerFeature streamerFeature3 = a();
            if (streamerFeature3 != null && (((Boolean)streamerFeature3.bd.a()))) {
               Component text5 = a(text4);
               if (text5 != text4) {
                  wy++;
               }

               return text5;
            } else {
               return text4;
            }
         });
         ClientReceiveMessageEvents.ALLOW_CHAT.register((AllowChat)(text6, signedMessage, gameProfile, parameters, instant) -> {
            StreamerFeature streamerFeature4 = a();
            if (streamerFeature4 == null) {
               return true;
            } else {
               boolean enabled2 = (Boolean)streamerFeature4.m.a() && parameters.chatType().is(ChatType.MSG_COMMAND_INCOMING);
               Component text7 = enabled2 ? Component.literal(Translations.a("qjangle.streamer.private", parameters.name().getString())) : (streamerFeature4.bd.a() ? a(text6) : text6);
               if (text7 == text6) {
                  return true;
               } else {
                  wy++;
                  Minecraft.getInstance().gui.getChat().addMessage(text7);
                  return false;
               }
            }
         });
      }
   }

   public static String ap(String text8) {
      return h.matcher(text8).replaceAll("•••");
   }

   public static boolean ba() {
      StreamerFeature streamerFeature5 = a();
      return streamerFeature5 != null && (Boolean)streamerFeature5.bp.a();
   }

   public static String a(@Nullable UUID uUID, String text9) {
      StreamerFeature streamerFeature6 = a();
      if (streamerFeature6 != null && (Boolean)streamerFeature6.aq.a() && uUID != null) {
         Minecraft instance = Minecraft.getInstance();
         if (instance.player != null && uUID.equals(instance.player.getUUID())) {
            return (Translations.y("qjangle.streamer.me"));
         }

         int value2 = streamerFeature6.ad.computeIfAbsent(uUID, uUID2 -> streamerFeature6.ad.size() + 2);
         return Translations.a("qjangle.streamer.player", value2);
      } else {
         return text9;
      }
   }
}
