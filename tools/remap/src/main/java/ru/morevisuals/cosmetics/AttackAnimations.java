package ru.morevisuals.cosmetics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AttackAnimations {
   public static final int ic = 2;
   public static final int px = 3;
   private final Map q;
   private static @Nullable AttackAnimations a;
   private static final Logger j = LoggerFactory.getLogger("MoreVisuals/attacks");
   public static final int tq = 0;
   public static final int nq = 6;
   public static final int pv = 8;
   public final float[] k;
   public static final int no = 4;
   public static final int gz = 1;
   public static final int qi = 9;
   public final List aw;
   public static final int dc = 7;
   public static final int au = 5;

   private static AttackAnimations b() {
      float[] values = new float[]{0.3F, -0.39999998F, -0.61999995F, -14.0F, 8.0F, 0.0F, 15.0F, 0.0F, 1.0F};

      try (InputStream resourceAsStream = AttackAnimations.class.getResourceAsStream("/assets/morevisuals/cosmetics/attacks.json")) {
         if (resourceAsStream == null) {
            throw new IllegalStateException("attacks.json is missing");
         }

         JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8)).getAsJsonObject();
         float[] values2 = a(asJsonObject.getAsJsonArray("rest"), 0);
         ArrayList items = new ArrayList();

         for (JsonElement jsonElement : asJsonObject.getAsJsonArray("order")) {
            items.add(jsonElement.getAsString());
         }

         HashMap entries = new HashMap();

         for (Entry entry : asJsonObject.getAsJsonObject("attacks").entrySet()) {
            JsonObject asJsonObject2 = ((JsonElement)entry.getValue()).getAsJsonObject();
            String text = asJsonObject2.has("alt") ? asJsonObject2.get("alt").getAsString() : null;
            AttackAnimations.Data data = asJsonObject2.has("fly") ? a(asJsonObject2.getAsJsonArray("fly")) : null;
            float[][] values3 = new float[0][];
            if (asJsonObject2.has("out")) {
               JsonArray asJsonArray = asJsonObject2.getAsJsonArray("out");
               values3 = new float[asJsonArray.size()][];

               for (int index = 0; index < asJsonArray.size(); index++) {
                  values3[index] = a(asJsonArray.get(index).getAsJsonArray(), 0);
               }
            }

            entries.put((String)entry.getKey(), new AttackAnimations.Data2((String)entry.getKey(), text, a(asJsonObject2.getAsJsonArray("hand")), data, values3));
         }

         return new AttackAnimations(values2, items, entries);
      } catch (RuntimeException | IOException exception) {
         j.warn("attacks unreadable ({}), the weapon is only held", exception.toString());
         return new AttackAnimations(values, List.of(), Map.of());
      }
   }

   private static float[] a(JsonArray jsonArray, int value) {
      float[] values4 = new float[jsonArray.size() - value];

      for (int index2 = value; index2 < jsonArray.size(); index2++) {
         values4[index2 - value] = jsonArray.get(index2).getAsFloat();
      }

      return values4;
   }

   public @Nullable String b(String text2) {
      AttackAnimations.Data2 data2 = (AttackAnimations.Data2)this.q.get(text2);
      return data2 == null ? null : data2.alt();
   }

   static float y(float amount) {
      float amount2 = (amount + 180.0F) % 360.0F;
      if (amount2 < 0.0F) {
         amount2 += 360.0F;
      }

      return amount2 - 180.0F;
   }

   private static AttackAnimations.Data a(JsonArray jsonArray2) {
      float[] values5 = new float[jsonArray2.size()];
      float[][] values6 = new float[jsonArray2.size()][];

      for (int index3 = 0; index3 < jsonArray2.size(); index3++) {
         JsonArray asJsonArray2 = jsonArray2.get(index3).getAsJsonArray();
         values5[index3] = asJsonArray2.get(0).getAsFloat();
         values6[index3] = a(asJsonArray2, 1);
      }

      return new AttackAnimations.Data(values5, values6);
   }

   static void a(AttackAnimations.Data data3, float amount3, float[] values7) {
      float[] values8 = data3.t();
      int length2 = values8.length;
      if (amount3 <= values8[0]) {
         System.arraycopy(data3.v()[0], 0, values7, 0, 9);
      } else if (amount3 >= values8[length2 - 1]) {
         System.arraycopy(data3.v()[length2 - 1], 0, values7, 0, 9);
      } else {
         int value2 = 0;

         while (values8[value2 + 1] <= amount3) {
            value2++;
         }

         float amount4 = values8[value2 + 1] - values8[value2];
         float amount5 = (amount3 - values8[value2]) / amount4;
         float amount6 = amount5 * amount5;
         float amount7 = amount6 * amount5;
         float amount8 = 2.0F * amount7 - 3.0F * amount6 + 1.0F;
         float amount9 = amount7 - 2.0F * amount6 + amount5;
         float amount10 = -2.0F * amount7 + 3.0F * amount6;
         float amount11 = amount7 - amount6;
         float[] values9 = data3.v()[value2];
         float[] values10 = data3.v()[value2 + 1];

         for (int index4 = 0; index4 < 9; index4++) {
            values7[index4] = amount8 * values9[index4] + amount9 * amount4 * a(data3, value2, index4) + amount10 * values10[index4] + amount11 * amount4 * a(data3, value2 + 1, index4);
         }
      }
   }

   public boolean a(String text3, float amount12, float[] values11, float[] values12) {
      AttackAnimations.Data2 data22 = (AttackAnimations.Data2)this.q.get(text3);
      if (data22 == null) {
         System.arraycopy(this.k, 0, values11, 0, 9);
         System.arraycopy(this.k, 0, values12, 0, 9);
         return false;
      }

      a(data22.hand(), amount12, values11);
      if (data22.fly() == null) {
         System.arraycopy(values11, 0, values12, 0, 9);
         return true;
      }

      float amount13 = Math.max(0.0F, Math.min(1.0F, a(data22.out(), amount12)));
      a(data22.fly(), amount12, values12);

      for (int index5 = 0; index5 < 9; index5++) {
         float amount14 = values12[index5] - values11[index5];
         if (index5 >= 3 && index5 <= 7) {
            amount14 = y(amount14);
         }

         values12[index5] = values11[index5] + amount14 * amount13;
      }

      return true;
   }

   static float a(float[][] values13, float amount15) {
      if (values13.length == 0) {
         return 0.0F;
      }

      if (amount15 <= values13[0][0]) {
         return values13[0][1];
      }

      if (amount15 >= values13[values13.length - 1][0]) {
         return values13[values13.length - 1][1];
      }

      int value3 = 0;

      while (values13[value3 + 1][0] <= amount15) {
         value3++;
      }

      float amount16 = (amount15 - values13[value3][0]) / (values13[value3 + 1][0] - values13[value3][0]);
      return values13[value3][1] + (values13[value3 + 1][1] - values13[value3][1]) * amount16;
   }

   public float a(String text4, float amount17) {
      AttackAnimations.Data2 data23 = (AttackAnimations.Data2)this.q.get(text4);
      return data23 != null && data23.fly() != null ? Math.max(0.0F, Math.min(1.0F, a(data23.out(), amount17))) : 0.0F;
   }

   private AttackAnimations(float[] values14, List items2, Map entries2) {
      this.k = values14;
      this.aw = items2;
      this.q = entries2;
   }

   public boolean t(String text5) {
      return this.q.containsKey(text5);
   }

   public static AttackAnimations a() {
      AttackAnimations attackAnimations = a;
      if (attackAnimations == null) {
         attackAnimations = b();
         a = attackAnimations;
      }

      return attackAnimations;
   }

   private static float a(AttackAnimations.Data data4, int value4, int value5) {
      int length3 = data4.t().length;
      if (value4 != 0 && value4 != length3 - 1) {
         float amount18 = data4.v()[value4 - 1][value5];
         float amount19 = data4.v()[value4][value5];
         float amount20 = data4.v()[value4 + 1][value5];
         return (amount19 - amount18) * (amount20 - amount19) <= 0.0F ? 0.0F : (amount20 - amount18) / (data4.t()[value4 + 1] - data4.t()[value4 - 1]);
      } else {
         return 0.0F;
      }
   }

   record Data(float[] t, float[][] v) {
   }

   record Data2(String name, @Nullable String alt, AttackAnimations.Data hand, AttackAnimations.@Nullable Data fly, float[][] out) {
   }
}
