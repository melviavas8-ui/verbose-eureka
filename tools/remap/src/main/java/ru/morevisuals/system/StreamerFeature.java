package ru.morevisuals.system;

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
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.message.MessageType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.internal.LoaderConstantBootstrap;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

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
         MvHooks.streamer = false;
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

   public static Text a(Text text2) {
      String string = text2.getString();
      Matcher matcher2 = h.matcher(string);
      ArrayList<int[]> items = new ArrayList();

      while (matcher2.find()) {
         items.add(new int[]{matcher2.start(), matcher2.end()});
      }

      if (items.isEmpty()) {
         return text2;
      }

      MutableText mutableText = Text.empty();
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
            mutableText.append(Text.literal(stringBuilder.toString()).fillStyle(style));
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
      MvHooks.streamer = true;
      if (!j) {
         j = true;
         ClientReceiveMessageEvents.MODIFY_GAME.register((ModifyGame)(text4, enabled) -> {
            StreamerFeature streamerFeature3 = a();
            if (streamerFeature3 != null && (((Boolean)streamerFeature3.bd.a()))) {
               Text text5 = a(text4);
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
               boolean enabled2 = (Boolean)streamerFeature4.m.a() && parameters.type().matchesKey(MessageType.MSG_COMMAND_INCOMING);
               Text text7 = enabled2 ? Text.literal(Translations.a("morevisuals.streamer.private", parameters.name().getString())) : (streamerFeature4.bd.a() ? a(text6) : text6);
               if (text7 == text6) {
                  return true;
               } else {
                  wy++;
                  MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(text7);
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
         MinecraftClient instance = MinecraftClient.getInstance();
         if (instance.player != null && uUID.equals(instance.player.getUuid())) {
            return (Translations.y("morevisuals.streamer.me"));
         }

         int value2 = streamerFeature6.ad.computeIfAbsent(uUID, uUID2 -> streamerFeature6.ad.size() + 2);
         return Translations.a("morevisuals.streamer.player", value2);
      } else {
         return text9;
      }
   }
}
