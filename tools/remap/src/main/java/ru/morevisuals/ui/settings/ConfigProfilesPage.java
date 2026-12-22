package ru.morevisuals.ui.settings;

import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import ru.morevisuals.MoreVisualsClient;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.ui.controls.ButtonControl;
import ru.morevisuals.ui.controls.SpacerControl;
import ru.morevisuals.text.Translations;
import ru.morevisuals.ui.layout.Element;
import ru.morevisuals.ui.layout.FlexLayout;
import ru.morevisuals.ui.layout.ElementStyle;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.ui.layout.UiFeedback;
import ru.morevisuals.system.ProfileManager;

public final class ConfigProfilesPage {
   private static boolean bq;
   private static final FontStyle bs = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   private static final FontStyle dg = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private static String u = "";

   private ConfigProfilesPage() {
   }

   public static void a(Element element, Runnable runnable) {
      Path path = ClientRuntime.a_method247().c();
      String text2 = MoreVisualsClient.cq();
      Element element2 = element.c(new Element().a(FlexLayout.b(8.0F).a(ElementStyle.Alignment.CENTER)));
      SpacerControl spacerControl = (SpacerControl)element2.c(new SpacerControl(() -> Translations.y("morevisuals.configs.ready"), bs, ThemeColors.ua));
      spacerControl.b(1.0F);

      for (String text3 : ProfileManager.aj) {
         boolean enabled = text3.equals(text2);
         ((ButtonControl)element2.c(new ButtonControl(() -> a(text3), enabled ? ButtonControl.Mode.PRIMARY : ButtonControl.Mode.SECONDARY, () -> {
            n(text3);
            runnable.run();
         }))).a(30.0F);
      }

      for (String text4 : ProfileManager.a(path)) {
         if (!ProfileManager.aj.contains(text4)) {
            boolean enabled2 = text4.equals(text2);
            Element element3 = element.c(new Element().a(FlexLayout.b(8.0F).a(ElementStyle.Alignment.CENTER)));
            SpacerControl spacerControl2 = (SpacerControl)element3.c(
               new SpacerControl(() -> a(text4) + (enabled2 ? "  ·  " + Translations.y("morevisuals.configs.in_use") : ""), bs, enabled2 ? ThemeColors.nh : ThemeColors.ua)
            );
            spacerControl2.b(1.0F);
            if (!enabled2) {
               ((ButtonControl)element3.c(new ButtonControl(() -> Translations.y("morevisuals.configs.use"), ButtonControl.Mode.SECONDARY, () -> {
                  aa(text4);
                  runnable.run();
               }))).a(30.0F);
               ((ButtonControl)element3.c(new ButtonControl(() -> Translations.y("morevisuals.configs.delete"), ButtonControl.Mode.GHOST, () -> {
                  aq(text4);
                  runnable.run();
               }))).a(30.0F);
            }
         }
      }

      Element element4 = element.c(new Element().a(FlexLayout.b(8.0F).a(ElementStyle.Alignment.CENTER)));
      ((ButtonControl)element4.c(new ButtonControl(() -> Translations.y("morevisuals.configs.save_copy"), ButtonControl.Mode.SECONDARY, () -> {
         du();
         runnable.run();
      }))).a(30.0F);
      ((ButtonControl)element4.c(new ButtonControl(() -> Translations.y("morevisuals.configs.copy_code"), ButtonControl.Mode.SECONDARY, ConfigProfilesPage::gk))).a(30.0F);
      ((ButtonControl)element4.c(new ButtonControl(() -> Translations.y("morevisuals.configs.paste_code"), ButtonControl.Mode.SECONDARY, () -> {
         u_method93();
         runnable.run();
      }))).a(30.0F);
      element.c(new SpacerControl(() -> u, dg, bq ? ThemeColors.kn : ThemeColors.na));
   }

   public static void n(String text5) {
      if (!text5.equals(MoreVisualsClient.cq())) {
         Path path2 = ClientRuntime.a_method247().c();
         boolean enabled3 = Files.exists(path2.resolve("profiles").resolve(text5 + ".json"));
         MoreVisualsClient.a(text5, enabled3 ? null : ProfileManager.a(text5, ClientRuntime.a_method244().d()));
         d(Translations.a("morevisuals.configs.switched", a(text5)), false);
      }
   }

   public static void aa(String text6) {
      MoreVisualsClient.a(text6, null);
      d(Translations.a("morevisuals.configs.switched", a(text6)), false);
   }

   public static void aq(String text7) {
      if (MoreVisualsClient.o(text7)) {
         d(Translations.a("morevisuals.configs.deleted", a(text7)), false);
      }
   }

   public static String cy() {
      return u;
   }

   private static void d(String text8, boolean enabled4) {
      u = text8;
      bq = enabled4;
   }

   public static void u_method93() {
      a(ClientRuntime.a_method247().c(), MinecraftClient.getInstance().keyboard.getClipboard());
   }

   public static void du() {
      String text9 = ProfileManager.a(ClientRuntime.a_method247().c(), "my");
      MoreVisualsClient.a(text9, ClientRuntime.a_method244().d());
      d(Translations.a("morevisuals.configs.saved", a(text9)), false);
   }

   public static boolean a(Path path3, String text10) {
      try {
         JsonObject jsonObject = ProfileManager.b(text10);
         String text11 = ProfileManager.a(path3, "code");
         MoreVisualsClient.a(text11, jsonObject);
         d(Translations.a("morevisuals.configs.applied", a(text11), jsonObject.size()), false);
         UiFeedback.a(UiFeedback.State.SUCCESS);
         return true;
      } catch (IllegalArgumentException illegalArgumentException) {
         d(Translations.y("morevisuals.configs.bad_code"), true);
         UiFeedback.a(UiFeedback.State.ERROR);
         return false;
      }
   }

   public static void gk() {
      MinecraftClient.getInstance().keyboard.setClipboard(ProfileManager.c(ClientRuntime.a_method244().d()));
      d(Translations.y("morevisuals.configs.copied"), false);
   }

   public static String a(String text12) {
      if (ProfileManager.aj.contains(text12)) {
         return Translations.y("morevisuals.configs.profile." + text12);
      }

      int value = text12.lastIndexOf(45);
      if (value > 0) {
         String text13 = text12.substring(0, value);
         String text14 = text12.substring(value + 1);
         if (text13.equals("my")) {
            return Translations.a("morevisuals.configs.mine", text14);
         }

         if (text13.equals("code")) {
            return Translations.a("morevisuals.configs.from_code", text14);
         }
      }

      return text12;
   }

   public static boolean al() {
      return bq;
   }

   public static List f() {
      ArrayList items = new ArrayList();

      for (String text15 : ProfileManager.a(ClientRuntime.a_method247().c())) {
         if (!ProfileManager.aj.contains(text15)) {
            items.add(text15);
         }
      }

      return items;
   }
}
