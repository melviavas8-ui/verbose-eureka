package uwukozhurok.daamky.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.render.geometry.ColorProvider;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public final class SettingTypes {
   private SettingTypes() {
   }

   /** A UI action, not a stored configuration value. */
   public static final class ActionSetting extends Setting<Boolean> {
      private final Runnable action;

      public ActionSetting(String key, Runnable action) {
         super(key, false);
         this.action = action;
      }

      public void press() {
         if (this.bq()) {
            this.action.run();
         }
      }

      @Override
      protected Boolean a_method81(Object value) {
         return false;
      }

      @Override
      protected Boolean a_method260(JsonElement value) {
         return false;
      }

      @Override
      protected JsonElement a_method82(Boolean value) {
         return com.google.gson.JsonNull.INSTANCE;
      }
   }

   public static final class FloatSetting extends Setting<Float> {
      public final float ul;
      public final float r;
      private Function<Float, String> b;
      public final float bl;

      protected JsonElement a_method82(Float result) {
         return (new JsonPrimitive(result));
      }

      public String d(float amount) {
         return this.b == null ? null : (String)this.b.apply(amount);
      }

      protected Float a_method260(JsonElement jsonElement) {
         return jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber() ? this.a_method81(jsonElement.getAsFloat()) : (Float)this.b_recovered1;
      }

      public SettingTypes.FloatSetting a(Function<Float, String> function2) {
         {
            this.b = function2;
            return this;
         }
      }

      protected Float a_method81(Object result2) {
         if (result2 instanceof Number number && !Float.isNaN(number.floatValue())) {
            float amount2 = Math.max(this.ul, Math.min(this.r, number.floatValue()));
            if (this.bl > 0.0F) {
               {
                  amount2 = this.ul + Math.round((amount2 - this.ul) / this.bl) * this.bl;
               }
            }

            return Math.max(this.ul, Math.min(this.r, amount2));
         } else {
            return (Float)this.b_recovered1;
         }
      }

      public FloatSetting(String text, float amount3, float amount4, float amount5, float amount6) {
         super(text, amount5);
         this.ul = amount3;
         this.r = amount4;
         this.bl = amount6;
      }
   }

   public static final class KeybindSetting extends Setting<Integer> {
      public static final int wx = -1;

      protected Integer a_method260(JsonElement jsonElement2) {
         return jsonElement2.isJsonPrimitive() && jsonElement2.getAsJsonPrimitive().isNumber() ? this.a_method81(jsonElement2.getAsInt()) : (Integer)this.b_recovered1;
      }

      public KeybindSetting(String text2) {
         super(text2, -1);
      }

      protected JsonElement a_method82(Integer result3) {
         return (new JsonPrimitive(result3));
      }

      protected Integer a_method81(Object result4) {
         if (!(result4 instanceof Number number2)) {
            return (Integer)this.b_recovered1;
         } else {
            int value = number2.intValue();
            return value >= 32 && value <= 348 ? value : -1;
         }
      }
   }

   public static final class EnumSetting extends Setting<Enum> {
      private final Class b;

      public EnumSetting(String text3, Class class2, Enum result5) {
         super(text3, result5);
         this.b = class2;
      }

      protected JsonElement a_method82(Enum result6) {
         return new JsonPrimitive(result6.name().toLowerCase(Locale.ROOT));
      }

      protected Enum a_method81(Object result7) {
         if (this.b.isInstance(result7)) {
            return ((Enum)this.b.cast(result7));
         }

         if (result7 instanceof String text4) {
            for (Enum result8 : (Enum[])this.b.getEnumConstants()) {
               if (result8.name().equalsIgnoreCase(text4)) {
                  return result8;
               }
            }
         }

         return ((Enum)this.b_recovered1);
      }

      protected Enum a_method260(JsonElement jsonElement3) {
         return jsonElement3.isJsonPrimitive() ? this.a_method81(jsonElement3.getAsString()) : (Enum)this.b_recovered1;
      }

      public Enum[] options() {
         return (Enum[])this.b.getEnumConstants();
      }
   }

   public static final class ColorChoiceSetting extends Setting<Integer> {
      private final Class a;

      protected Integer a_method260(JsonElement jsonElement4) {
         return jsonElement4.isJsonPrimitive() ? this.a_method81(jsonElement4.getAsString()) : (Integer)this.b_recovered1;
      }

      public Enum[] b() {
         return ((Enum[])this.a.getEnumConstants());
      }

      protected JsonElement a_method82(Integer result9) {
         if (result9 >= 0) {
            return new JsonPrimitive(String.format("#%06X", result9 & 16777215));
         } else {
            Enum[] values = (Enum[])this.a.getEnumConstants();
            int value2 = Math.min(values.length - 1, -result9 - 1);
            return new JsonPrimitive(values[value2].name().toLowerCase(Locale.ROOT));
         }
      }

      public int f() {
         int value3 = (Integer)this.a();
         if (value3 >= 0) {
            return value3 & 16777215;
         }

         Enum result10 = this.selectedColor();
         return result10 != null ? ((ColorProvider)result10).aa() : 16777215;
      }

      public @Nullable Enum selectedColor() {
         int value4 = (Integer)this.a();
         if (value4 >= 0) {
            return null;
         }

         Enum[] values2 = this.b();
         int value5 = -value4 - 1;
         return value5 < values2.length ? values2[value5] : null;
      }

      public void a(Enum result11) {
         this.a_method80(-(result11.ordinal() + 1));
      }

      protected Integer a_method81(Object result12) {
         if (this.a.isInstance(result12)) {
            return -(((Enum)this.a.cast(result12)).ordinal() + 1);
         } else if (result12 instanceof Integer result13) {
            return result13 >= 0 ? result13 & 16777215 : -result13 - 1 < ((Enum[])this.a.getEnumConstants()).length ? result13 : (Integer)this.b_recovered1;
         } else {
            if (result12 instanceof String text5) {
               if (text5.startsWith("#")) {
                  Integer result14 = SettingTypes.ColorSetting.a(text5);
                  return result14 == null ? (Integer)this.b_recovered1 : result14 & 16777215;
               }

               for (Enum result15 : (Enum[])this.a.getEnumConstants()) {
                  if (result15.name().equalsIgnoreCase(text5)) {
                     {
                        return -(result15.ordinal() + 1);
                     }


                  }
               }
            }

            return ((Integer)this.b_recovered1);
         }
      }

      public void d(int value6) {
         {
            this.a_method80(value6 & 16777215);
         }
      }

      public ColorChoiceSetting(String text6, Class class3, Enum result16) {
         super(text6, -(result16.ordinal() + 1));
         this.a = class3;
      }

      public boolean dn() {
         return (Integer)this.a() >= 0;
      }
   }

   public static final class BooleanSetting extends Setting<Boolean> {
      protected Boolean a_method260(JsonElement jsonElement5) {
         return jsonElement5.isJsonPrimitive() && jsonElement5.getAsJsonPrimitive().isBoolean() ? jsonElement5.getAsBoolean() : (Boolean)this.b_recovered1;
      }

      protected JsonElement a_method82(Boolean result17) {
         return (new JsonPrimitive(result17));
      }

      protected Boolean a_method81(Object result18) {
         return result18 instanceof Boolean result19 ? result19 : (Boolean)this.b_recovered1;
      }

      public BooleanSetting(String text7, boolean enabled) {
         super(text7, enabled);
      }
   }

   public static final class StringSetting extends Setting<String> {
      public final int mj;

      protected String a_method260(JsonElement jsonElement6) {
         return jsonElement6.isJsonPrimitive() ? this.a_method81(jsonElement6.getAsString()) : (String)this.b_recovered1;
      }

      protected JsonElement a_method82(String text8) {
         return new JsonPrimitive(text8);
      }

      public StringSetting(String text9, String text10, int value7) {
         super(text9, text10);
         this.mj = value7;
      }

      protected String a_method81(Object result20) {
         if (result20 instanceof String text11) {
            return text11.length() > this.mj ? text11.substring(0, this.mj) : text11;
         } else {
            return ((String)this.b_recovered1);
         }
      }
   }

   public static final class ColorSetting extends Setting<Integer> {
      protected JsonElement a_method82(Integer result21) {
         int value8 = result21 >>> 24;
         int value9 = result21 & 16777215;
         return new JsonPrimitive(value8 == 255 ? String.format("#%06X", value9) : String.format("#%06X%02X", value9, value8));
      }

      protected Integer a_method260(JsonElement jsonElement7) {
         return jsonElement7.isJsonPrimitive() ? this.a_method81(jsonElement7.getAsString()) : (Integer)this.b_recovered1;
      }

      public static Integer a(String text12) {
         String text13 = text12.startsWith("#") ? text12.substring(1) : text12;

         try {
            if (text13.length() == 6) {
               return 0xFF000000 | Integer.parseUnsignedInt(text13, 16);
            }

            if (text13.length() == 8) {
               int value10 = (int)Long.parseLong(text13, 16);
               return value10 << 24 | value10 >>> 8;
            }
         } catch (NumberFormatException numberFormatException) {
         }

         return null;
      }

      protected Integer a_method81(Object result22) {
         if (result22 instanceof Integer) {
            return ((Integer)result22);
         } else if (result22 instanceof String text14) {
            Integer result23 = a(text14);
            return result23 == null ? (Integer)this.b_recovered1 : result23;
         } else {
            return ((Integer)this.b_recovered1);
         }
      }

      public ColorSetting(String text15, int value11) {
         super(text15, value11);
      }
   }

   /** Daamky: a choice between runtime strings (used for Daamky mode settings). */
   public static final class ListSetting extends Setting<String> {
      public final java.util.List<String> options;

      public ListSetting(String id, java.util.List<String> options, String value) {
         super(id, value);
         this.options = java.util.List.copyOf(options);
      }

      protected String a_method81(Object value) {
         return value instanceof String text && this.options.contains(text) ? text : (String)this.b_recovered1;
      }

      protected String a_method260(JsonElement json) {
         return json.isJsonPrimitive() ? this.a_method81(json.getAsString()) : (String)this.b_recovered1;
      }

      protected JsonElement a_method82(String value) {
         return new JsonPrimitive(value);
      }
   }
}
