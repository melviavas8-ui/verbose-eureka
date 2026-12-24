package uwukozhurok.daamky.config;


import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public final class ConfigManager {
   private final Deque c_recovered1;
   private BiFunction a_recovered1;
   private final Map w;
   private static final int cc = 100;
   private final Map<String, JsonElement> j;
   private final Deque a_recovered2;
   private final Map<Object, Setting> c_recovered2 = new LinkedHashMap();
   private static final Map bd;
   private final Map as;
   private final List<Consumer> at;
   private boolean bk;
   private List t;

   public ConfigManager() {
      this.w = new HashMap();
      this.as = new HashMap();
      this.j = new LinkedHashMap();
      this.c_recovered1 = new ArrayDeque();
      this.a_recovered2 = new ArrayDeque();
      this.at = new ArrayList();
      this.a_recovered1 = (result, result2) -> result2;
   }

   public Setting a_method105(Setting setting2) {
      if (this.c_recovered2.containsKey(setting2.ce)) {
         throw new IllegalArgumentException("duplicate setting " + setting2.ce);
      }

      setting2.a = this;
      this.c_recovered2.put(setting2.ce, setting2);
      JsonElement jsonElement = (JsonElement)this.j.remove(setting2.ce);
      if (jsonElement != null) {
         this.a(setting2, jsonElement);
      }

      return setting2;
   }

   public Setting b(String text) {
      return ((Setting)this.c_recovered2.get(text));
   }

   public Iterable<Setting> a() {
      return this.c_recovered2.values();
   }

   public void a(BiFunction biFunction) {
      this.a_recovered1 = biFunction == null ? (result3, result4) -> result4 : biFunction;
      this.c_recovered2.values().forEach(this::f);
   }

   public void c(Consumer<Setting> consumer) {
      {
         this.at.add(consumer);
      }
   }

   public Object b(Setting setting3) {
      Object result5 = this.as.get(setting3.ce);
      if (result5 != null) {
         return result5;
      } else {
         Object orDefault = this.w.getOrDefault(setting3.ce, setting3.b_recovered1);
         return setting3.a_method81(this.a_recovered1.apply(setting3.ce, orDefault));
      }
   }

   public void b(Setting setting4, Object result6) {
      Object result7 = setting4.a_method81(result6);
      Object result8 = this.w.get(setting4.ce);
      Object result9 = Objects.equals(result7, setting4.b_recovered1) ? null : result7;
      if (!Objects.equals(result8, result9)) {
         if (result9 == null) {
            this.w.remove(setting4.ce);
         } else {
            this.w.put(setting4.ce, result9);
         }

         if (!this.bk) {
            this.a(new ConfigManager.Change(setting4.ce, result8, result9));
         }

         {
            this.f(setting4);
         }
      }
   }

   public boolean dd() {
      return !this.a_recovered2.isEmpty();
   }

   public void dh() {
      if (this.t != null && !this.t.isEmpty()) {
         this.c(this.t);
      }

      this.t = null;
   }

   private void a(ConfigManager.Change change) {
      if (this.t != null) {
         {
            this.t.add(change);
         }
      } else {
         this.c(List.of(change));
      }
   }

   public void hh() {
      List items = (List)this.c_recovered1.poll();
      if (items != null) {
         this.a(items, true);
         this.a_recovered2.push(items);
      }
   }

   private void a(List param1, boolean param2) {
      this.bk = true;

      try {
         for (int index = param2 ? param1.size() - 1 : 0; param2 ? index >= 0 : index < param1.size(); index += param2 ? -1 : 1) {
            ConfigManager.Change change2 = (ConfigManager.Change)param1.get(index);
            Object result10 = param2 ? change2.before : change2.after;
            if (result10 == null) {
               this.w.remove(change2.key);
            } else {
               this.w.put(change2.key, result10);
            }

            Setting setting5 = (Setting)this.c_recovered2.get(change2.key);
            if (setting5 != null) {
               this.f(setting5);
            }
         }
      } finally {
         this.bk = false;
      }
   }

   public boolean au() {
      return !this.c_recovered1.isEmpty();
   }

   private void c(List items2) {
      this.c_recovered1.push(items2);

      while (this.c_recovered1.size() > 100) {
         {
            this.c_recovered1.removeLast();
         }
      }

      {
         this.a_recovered2.clear();
      }
   }

   public void ca() {
      List items3 = (List)this.a_recovered2.poll();
      if (items3 != null) {
         {
            this.a(items3, false);
            this.c_recovered1.push(items3);
         }
      }
   }

   public JsonObject d() {
      JsonObject jsonObject = new JsonObject();

      for (Setting setting6 : this.c_recovered2.values()) {
         this.a(jsonObject, setting6);
      }

      {
         this.j.forEach(jsonObject::add);
         return jsonObject;
      }
   }

   public Object a_method106(Setting setting7) {
      Object orDefault2 = this.w.getOrDefault(setting7.ce, setting7.b_recovered1);
      return setting7.a_method81(this.a_recovered1.apply(setting7.ce, orDefault2));
   }

   public void a(JsonObject jsonObject2) {
      {
         this.w.clear();
         this.j.clear();
         Iterator iterator2 = jsonObject2.entrySet().iterator();
      }

      for (Entry entry : jsonObject2.entrySet()) {
         String text2 = ah((String)entry.getKey());
         if (text2.equals(entry.getKey()) || !jsonObject2.has(text2)) {
            Setting setting8 = (Setting)this.c_recovered2.get(text2);
            if (setting8 == null) {
               {
                  this.j.put(text2, (JsonElement)entry.getValue());
               }
            } else {
               this.a(setting8, (JsonElement)entry.getValue());
            }
         }
      }

      this.c_recovered1.clear();
      this.a_recovered2.clear();
      this.c_recovered2.values().forEach(this::f);
   }

   public void ad() {
      if (this.t == null) {
         this.t = new ArrayList();
      }
   }

   private void a(JsonObject jsonObject3, Setting setting9) {
      Object result11 = this.w.get(setting9.ce);
      if (result11 != null) {
         jsonObject3.add(setting9.ce, setting9.a_method82(result11));
      }
   }

   static {
      {
         bd = Map.of(
            "hud.signature", "hud.watermark", "game_ui.title_screen", "ui.main_menu", "game_ui.loading", "ui.loading", "game_ui.accounts", "ui.accounts"
         );
      }
   }

   public boolean a_method107(Setting setting10) {
      return !this.w.containsKey(setting10.ce);
   }

   private void f(Setting setting11) {
      if (setting11 != null) {
         for (Consumer consumer2 : this.at) {
            consumer2.accept(setting11);
         }
      }
   }

   public void fu() {
      ArrayList items4 = new ArrayList(this.as.keySet());
      this.as.clear();
      items4.forEach(result12 -> this.f((Setting)this.c_recovered2.get(result12)));
   }

   private void a(Setting setting12, JsonElement jsonElement2) {
      Object result13 = setting12.a_method260(jsonElement2);
      if (!Objects.equals(result13, setting12.b_recovered1)) {
         {
            this.w.put(setting12.ce, result13);
         }
      } else {
         this.w.remove(setting12.ce);
      }
   }

   public void a(Setting setting13, Object result14) {
      if (result14 == null) {
         {
            this.as.remove(setting13.ce);
         }
      } else {
         this.as.put(setting13.ce, setting13.a_method81(result14));
      }

      {
         this.f(setting13);
      }
   }

   static String ah(String text3) {
      int value = text3.indexOf(46);
      int value2 = value < 0 ? -1 : text3.indexOf(46, value + 1);
      if (value2 < 0) {
         return text3;
      }

      String text4 = (String)bd.get(text3.substring(0, value2));
      return text4 == null ? text3 : text4 + text3.substring(value2);
   }

   private record Change(String key, Object before, Object after) {
   }
}
