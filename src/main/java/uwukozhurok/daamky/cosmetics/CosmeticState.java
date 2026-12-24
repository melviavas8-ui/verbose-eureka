package uwukozhurok.daamky.cosmetics;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.geometry.EffectColor;
import uwukozhurok.daamky.ui.layout.ThemeColors;

public record CosmeticState(
   HatFeature.@Nullable Mode hat,
   CosmeticState.Data hatTint,
   float hatSize,
   AccessoriesFeature.Mode3 face,
   AccessoriesFeature.Mode2 back,
   AccessoriesFeature.Mode hands,
   AccessoriesFeature.Mode4 feet,
   CosmeticState.Data accTint,
   boolean accHelmet,
   WingsFeature.@Nullable Mode wings,
   CosmeticState.Data wingsTint,
   float wingsSize,
   PetsFeature.@Nullable Mode2 pet,
   CosmeticState.Data petTint,
   SwordsFeature.@Nullable Mode sword,
   CosmeticState.Data swordTint,
   float swordSize,
   ModelsFeature.@Nullable Mode model,
   CosmeticState.Data modelTint
) {
   public static final int hd = 1024;
   public static final CosmeticState a = new CosmeticState(
      null,
      CosmeticState.Data.a,
      1.0F,
      AccessoriesFeature.Mode3.NONE,
      AccessoriesFeature.Mode2.NONE,
      AccessoriesFeature.Mode.NONE,
      AccessoriesFeature.Mode4.NONE,
      CosmeticState.Data.a,
      true,
      null,
      CosmeticState.Data.a,
      1.0F,
      null,
      CosmeticState.Data.a,
      null,
      CosmeticState.Data.a,
      1.0F,
      null,
      CosmeticState.Data.a
   );

   public boolean bf() {
      return this.face != AccessoriesFeature.Mode3.NONE
         || this.back != AccessoriesFeature.Mode2.NONE
         || this.hands != AccessoriesFeature.Mode.NONE
         || this.feet != AccessoriesFeature.Mode4.NONE;
   }

   public boolean ct() {
      return this.hat == null && !this.bf() && this.wings == null && this.pet == null && this.sword == null && this.model == null;
   }

   public boolean bx() {
      return this.hat != null || this.bf() || this.wings != null;
   }

   public static CosmeticState b() {
      if (!ClientRuntime.u()) {
         return a;
      }

      FeatureRegistry featureRegistry = ClientRuntime.a_method249();
      HatFeature hatFeature = featureRegistry.c("cosmetic.hat") && featureRegistry.b("cosmetic.hat") instanceof HatFeature hatFeature2 ? hatFeature2 : null;
      AccessoriesFeature accessoriesFeature = featureRegistry.c("cosmetic.accessories") && featureRegistry.b("cosmetic.accessories") instanceof AccessoriesFeature accessoriesFeature2 ? accessoriesFeature2 : null;
      WingsFeature wingsFeature = featureRegistry.c("cosmetic.wings") && featureRegistry.b("cosmetic.wings") instanceof WingsFeature wingsFeature2 ? wingsFeature2 : null;
      PetsFeature petsFeature = featureRegistry.c("cosmetic.pets") && featureRegistry.b("cosmetic.pets") instanceof PetsFeature petsFeature2 ? petsFeature2 : null;
      SwordsFeature swordsFeature = featureRegistry.c("cosmetic.swords") && featureRegistry.b("cosmetic.swords") instanceof SwordsFeature swordsFeature2 ? swordsFeature2 : null;
      ModelsFeature modelsFeature = featureRegistry.c("cosmetic.models") && featureRegistry.b("cosmetic.models") instanceof ModelsFeature modelsFeature2 ? modelsFeature2 : null;
      return new CosmeticState(
         hatFeature == null ? null : (HatFeature.Mode)hatFeature.y.a(),
         hatFeature == null ? CosmeticState.Data.a : CosmeticState.Data.a(hatFeature.a),
         hatFeature == null ? 1.0F : (Float)hatFeature.j.a(),
         accessoriesFeature == null ? AccessoriesFeature.Mode3.NONE : (AccessoriesFeature.Mode3)accessoriesFeature.e.a(),
         accessoriesFeature == null ? AccessoriesFeature.Mode2.NONE : (AccessoriesFeature.Mode2)accessoriesFeature.j.a(),
         accessoriesFeature == null ? AccessoriesFeature.Mode.NONE : (AccessoriesFeature.Mode)accessoriesFeature.ai.a(),
         accessoriesFeature == null ? AccessoriesFeature.Mode4.NONE : (AccessoriesFeature.Mode4)accessoriesFeature.ar.a(),
         accessoriesFeature == null ? CosmeticState.Data.a : CosmeticState.Data.a(accessoriesFeature.b),
         accessoriesFeature == null || (Boolean)accessoriesFeature.bf.a(),
         wingsFeature == null ? null : (WingsFeature.Mode)wingsFeature.z.a(),
         wingsFeature == null ? CosmeticState.Data.a : CosmeticState.Data.a(wingsFeature.d),
         wingsFeature == null ? 1.0F : (Float)wingsFeature.w.a(),
         petsFeature == null ? null : (PetsFeature.Mode2)petsFeature.ak.a(),
         petsFeature == null ? CosmeticState.Data.a : CosmeticState.Data.a(petsFeature.k),
         swordsFeature == null ? null : (SwordsFeature.Mode)swordsFeature.ag.a(),
         swordsFeature == null ? CosmeticState.Data.a : CosmeticState.Data.a(swordsFeature.h),
         swordsFeature == null ? 1.0F : (Float)swordsFeature.bi.a(),
         modelsFeature == null ? null : (ModelsFeature.Mode)modelsFeature.l.a(),
         modelsFeature == null ? CosmeticState.Data.a : CosmeticState.Data.a(modelsFeature.e)
      );
   }

   public String ab() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("v", 1);
      if (this.hat != null) {
         jsonObject.add("hat", a(this.hat, this.hatTint, this.hatSize));
      }

      if (this.bf()) {
         JsonObject jsonObject2 = new JsonObject();
         jsonObject2.addProperty("face", b(this.face));
         jsonObject2.addProperty("back", b(this.back));
         jsonObject2.addProperty("hands", b(this.hands));
         jsonObject2.addProperty("feet", b(this.feet));
         jsonObject2.addProperty("c", this.accTint.cr());
         jsonObject2.addProperty("helm", this.accHelmet);
         jsonObject.add("acc", jsonObject2);
      }

      if (this.wings != null) {
         jsonObject.add("wings", a(this.wings, this.wingsTint, this.wingsSize));
      }

      if (this.pet != null) {
         jsonObject.add("pet", a(this.pet, this.petTint, Float.NaN));
      }

      if (this.sword != null) {
         jsonObject.add("sword", a(this.sword, this.swordTint, this.swordSize));
      }

      if (this.model != null) {
         jsonObject.add("model", a(this.model, this.modelTint, Float.NaN));
      }

      return jsonObject.toString();
   }

   private static JsonObject a(Enum result, CosmeticState.Data data, float amount) {
      JsonObject jsonObject3 = new JsonObject();
      jsonObject3.addProperty("s", b(result));
      jsonObject3.addProperty("c", data.cr());
      if (!Float.isNaN(amount)) {
         jsonObject3.addProperty("k", Math.round(amount * 100.0F) / 100.0F);
      }

      return jsonObject3;
   }

   private static String b(Enum result2) {
      return result2.name().toLowerCase(Locale.ROOT);
   }

   public static @Nullable CosmeticState a(@Nullable String text) {
      if (text != null && !text.isEmpty() && text.length() <= 1024) {
         try {
            JsonElement jsonElement = JsonParser.parseString(text);
            if (!jsonElement.isJsonObject()) {
               return null;
            } else {
               JsonObject asJsonObject = jsonElement.getAsJsonObject();
               if (asJsonObject.has("v") && asJsonObject.get("v").getAsInt() == 1) {
                  JsonObject jsonObject4 = a(asJsonObject, "hat");
                  JsonObject jsonObject5 = a(asJsonObject, "acc");
                  JsonObject jsonObject6 = a(asJsonObject, "wings");
                  JsonObject jsonObject7 = a(asJsonObject, "pet");
                  JsonObject jsonObject8 = a(asJsonObject, "sword");
                  JsonObject jsonObject9 = a(asJsonObject, "model");
                  return new CosmeticState(
                     (HatFeature.Mode)a(jsonObject4, HatFeature.Mode.class),
                     a(jsonObject4),
                     a(jsonObject4, 0.8F, 1.2F),
                     jsonObject5 == null ? AccessoriesFeature.Mode3.NONE : (AccessoriesFeature.Mode3)a(jsonObject5, "face", AccessoriesFeature.Mode3.class, AccessoriesFeature.Mode3.NONE),
                     jsonObject5 == null ? AccessoriesFeature.Mode2.NONE : (AccessoriesFeature.Mode2)a(jsonObject5, "back", AccessoriesFeature.Mode2.class, AccessoriesFeature.Mode2.NONE),
                     jsonObject5 == null ? AccessoriesFeature.Mode.NONE : (AccessoriesFeature.Mode)a(jsonObject5, "hands", AccessoriesFeature.Mode.class, AccessoriesFeature.Mode.NONE),
                     jsonObject5 == null ? AccessoriesFeature.Mode4.NONE : (AccessoriesFeature.Mode4)a(jsonObject5, "feet", AccessoriesFeature.Mode4.class, AccessoriesFeature.Mode4.NONE),
                     jsonObject5 == null ? CosmeticState.Data.a : CosmeticState.Data.a(jsonObject5.get("c")),
                     jsonObject5 == null || !jsonObject5.has("helm") || !jsonObject5.get("helm").isJsonPrimitive() || jsonObject5.get("helm").getAsBoolean(),
                     (WingsFeature.Mode)a(jsonObject6, WingsFeature.Mode.class),
                     a(jsonObject6),
                     a(jsonObject6, 0.8F, 1.2F),
                     (PetsFeature.Mode2)a(jsonObject7, PetsFeature.Mode2.class),
                     a(jsonObject7),
                     (SwordsFeature.Mode)a(jsonObject8, SwordsFeature.Mode.class),
                     a(jsonObject8),
                     a(jsonObject8, 0.7F, 1.5F),
                     (ModelsFeature.Mode)a(jsonObject9, ModelsFeature.Mode.class),
                     a(jsonObject9)
                  );
               } else {
                  return null;
               }
            }
         } catch (RuntimeException exception) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static @Nullable JsonObject a(JsonObject jsonObject10, String text2) {
      JsonElement jsonElement2 = jsonObject10.get(text2);
      return jsonElement2 != null && jsonElement2.isJsonObject() ? jsonElement2.getAsJsonObject() : null;
   }

   private static @Nullable Enum a(@Nullable JsonObject jsonObject11, Class class2) {
      return jsonObject11 == null ? null : a(jsonObject11.get("s"), class2);
   }

   private static Enum a(JsonObject jsonObject12, String text3, Class class3, Enum result3) {
      Enum result4 = a(jsonObject12.get(text3), class3);
      return result4 == null ? result3 : result4;
   }

   private static @Nullable Enum a(@Nullable JsonElement jsonElement3, Class class4) {
      if (jsonElement3 != null && jsonElement3.isJsonPrimitive()) {
         String asString = jsonElement3.getAsString();
         if (asString.length() > 32) {
            return null;
         }

         for (Enum result5 : (Enum[])class4.getEnumConstants()) {
            if (result5.name().equalsIgnoreCase(asString)) {
               return result5;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static CosmeticState.Data a(@Nullable JsonObject jsonObject13) {
      return jsonObject13 == null ? CosmeticState.Data.a : CosmeticState.Data.a(jsonObject13.get("c"));
   }

   private static float a(@Nullable JsonObject jsonObject14, float amount2, float amount3) {
      if (jsonObject14 != null && jsonObject14.has("k") && jsonObject14.get("k").isJsonPrimitive()) {
         float asFloat = jsonObject14.get("k").getAsFloat();
         return Float.isFinite(asFloat) ? Math.max(amount2, Math.min(amount3, asFloat)) : 1.0F;
      } else {
         return 1.0F;
      }
   }

   public record Data(int rgb, boolean rainbow) {
      public static final CosmeticState.Data a = new CosmeticState.Data(8381439, false);

      String cr() {
         return this.rainbow ? "rainbow" : String.format(Locale.ROOT, "#%06x", this.rgb & 16777215);
      }

      public int by() {
         return this.rainbow ? EffectColor.RAINBOW.aa() : this.rgb & 16777215;
      }

      static CosmeticState.Data a(@Nullable JsonElement jsonElement4) {
         if (jsonElement4 != null && jsonElement4.isJsonPrimitive()) {
            String text4 = jsonElement4.getAsString().trim().toLowerCase(Locale.ROOT);
            if (text4.equals("rainbow")) {
               return new CosmeticState.Data(0, true);
            }

            if (text4.length() == 7 && text4.charAt(0) == '#') {
               try {
                  return new CosmeticState.Data(Integer.parseInt(text4.substring(1), 16), false);
               } catch (NumberFormatException numberFormatException) {
                  return a;
               }
            } else {
               return a;
            }
         } else {
            return a;
         }
      }

      static CosmeticState.Data a(SettingTypes.ColorChoiceSetting colorChoiceSetting) {
         EffectColor effectColor = (EffectColor)colorChoiceSetting.selectedColor();
         if (effectColor == EffectColor.RAINBOW) {
            return new CosmeticState.Data(0, true);
         } else {
            return effectColor == EffectColor.THEME ? new CosmeticState.Data(ThemeColors.nh & 16777215, false) : new CosmeticState.Data(colorChoiceSetting.f() & 16777215, false);
         }
      }
   }
}
