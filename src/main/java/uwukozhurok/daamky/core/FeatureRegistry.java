package uwukozhurok.daamky.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.events.EventBus;
import uwukozhurok.daamky.policy.PolicyManager;

public final class FeatureRegistry {
   private final Map<Object, FeatureRegistry.Entry> p = new LinkedHashMap();
   private boolean cd;
   private final EventBus b_recovered1;
   private final PolicyManager a_recovered1;
   private final Predicate<String> a_recovered2;
   private final List<Consumer<Feature>> au;
   private BiConsumer<Feature, Throwable> c;
   private final ConfigManager b_recovered2;
   private boolean cx;
   private final Set j;
   private final Set v = new HashSet();
   private final Set r;

   public FeatureRegistry(ConfigManager configManager, EventBus eventBus, PolicyManager policyManager, Predicate<String> predicate) {
      this.j = new HashSet();
      this.r = new HashSet();
      this.au = new ArrayList();
      this.c = (feature2, exception) -> {};
      this.b_recovered2 = configManager;
      this.b_recovered1 = eventBus;
      this.a_recovered1 = policyManager;
      this.a_recovered2 = predicate;
      configManager.c(setting -> {
         if (setting.ce.endsWith(".enabled")) {
            this.dt();
         }
      });
      policyManager.e(result -> this.dt());
   }

   public Feature a(Feature feature3) {
      String text = feature3.featureId();
      if (this.p.containsKey(text)) {
         throw new IllegalArgumentException("duplicate feature " + text);
      }

      SettingTypes.BooleanSetting booleanSetting = (SettingTypes.BooleanSetting)this.b_recovered2.a_method105(new SettingTypes.BooleanSetting(text + ".enabled", feature3.descriptor().cy));
      feature3.a(this.b_recovered2);
      SettingTypes.KeybindSetting keybindSetting = feature3.descriptor().q_recovered2 ? (SettingTypes.KeybindSetting)this.b_recovered2.a_method105(new SettingTypes.KeybindSetting(text + ".key")) : null;
      this.p.put(text, new FeatureRegistry.Entry(feature3, booleanSetting, keybindSetting));
      return feature3;
   }

   public Collection<Feature> b() {
      ArrayList<Feature> items = new ArrayList();
      this.p.values().forEach(entry -> items.add(entry.a_recovered2));
      return Collections.unmodifiableList(items);
   }

   public Feature b(String text2) {
      FeatureRegistry.Entry entry2 = (FeatureRegistry.Entry)this.p.get(text2);
      return entry2 == null ? null : entry2.a_recovered2;
   }

   public SettingTypes.KeybindSetting a_method253(String text3) {
      return this.a_method254(text3).b;
   }

   public void ac() {
      this.cd = false;

      for (FeatureRegistry.Entry entry3 : this.p.values()) {
         if (entry3.a_recovered3 == FeatureRegistry.Mode.ACTIVE) {
            this.a_method256(entry3);
         }

         entry3.a_recovered3 = FeatureRegistry.Mode.OFF;
      }
   }

   public void onToggle(Consumer<Feature> consumer) {
      this.au.add(consumer);
   }

   private FeatureRegistry.Entry a_method254(String text4) {
      FeatureRegistry.Entry entry4 = (FeatureRegistry.Entry)this.p.get(text4);
      if (entry4 == null) {
         throw new IllegalArgumentException("unknown feature " + text4);
      } else {
         return entry4;
      }
   }

   private void a_method256(FeatureRegistry.Entry entry5) {
      try {
         entry5.a_recovered2.ah();
      } catch (RuntimeException exception2) {
         this.c.accept(entry5.a_recovered2, exception2);
      } finally {
         if (entry5.a_recovered1 != null) {
            entry5.a_recovered1.close();
         }

         entry5.a_recovered1 = null;
      }
   }

   public void dt() {
      if (this.cd) {
         for (FeatureRegistry.Entry entry6 : this.p.values()) {
            FeatureRegistry.Mode mode = this.a_method257(entry6);
            if (mode != entry6.a_recovered3) {
               boolean enabled2 = entry6.a_recovered3 == FeatureRegistry.Mode.ACTIVE;
               entry6.a_recovered3 = mode;
               if (enabled2) {
                  this.a_method256(entry6);
               }

               if (mode == FeatureRegistry.Mode.ACTIVE) {
                  this.b(entry6);
               }

               for (Consumer<Feature> consumer2 : this.au) {
                  consumer2.accept(entry6.a_recovered2);
               }
            }
         }
      }
   }

   public boolean c(String text5) {
      FeatureRegistry.Entry entry7 = (FeatureRegistry.Entry)this.p.get(text5);
      return entry7 != null && entry7.a_recovered3 == FeatureRegistry.Mode.ACTIVE;
   }

   private FeatureRegistry.Mode a_method257(FeatureRegistry.Entry entry8) {
      FeatureDescriptor featureDescriptor = entry8.a_recovered2.descriptor();
      if (this.j.contains(featureDescriptor.e)) {
         return FeatureRegistry.Mode.UNAVAILABLE;
      }

      if ((Boolean)entry8.bh.a() && (!this.cx || this.r.contains(featureDescriptor.e))) {
         for (String text6 : featureDescriptor.q_recovered1) {
            if (this.a_recovered2.test(text6)) {
               return FeatureRegistry.Mode.CONFLICT;
            }
         }

         for (String text7 : featureDescriptor.f_recovered1) {
            if (!this.a(text7, entry8)) {
               return FeatureRegistry.Mode.REQUIRES;
            }
         }

         if (!this.a_recovered1.a(featureDescriptor.e, featureDescriptor.b_recovered1)) {
            return FeatureRegistry.Mode.POLICY;
         } else {
            return this.v.contains(featureDescriptor.e) ? FeatureRegistry.Mode.AUTO_QUALITY : FeatureRegistry.Mode.ACTIVE;
         }
      } else {
         return FeatureRegistry.Mode.OFF;
      }
   }

   public void m(String text8) {
      if (this.j.add(text8)) {
         this.dt();
      }
   }

   public void c(boolean enabled3) {
      this.cx = enabled3;
      this.r.clear();
      this.dt();
   }

   private boolean a(String text9, FeatureRegistry.Entry entry9) {
      FeatureRegistry.Entry entry10 = (FeatureRegistry.Entry)this.p.get(text9);
      return entry10 != null && entry10 != entry9 && (Boolean)entry10.bh.a() && this.a_method257(entry10) == FeatureRegistry.Mode.ACTIVE;
   }

   public FeatureRegistry.Mode a_method255(String text10) {
      return this.a_method254(text10).a_recovered3;
   }

   /** Daamky: one-time reset, only the main menu and the system helpers stay enabled. */
   public void daamkyDefaults() {
      for (FeatureRegistry.Entry e : this.p.values()) {
         String id = e.a_recovered2.featureId();
         if (!id.equals("ui.main_menu") && !id.startsWith("system.")) {
            e.bh.a_method80(false);
         }
      }

      this.dt();
   }

   public void fr() {
      this.cd = true;
      this.dt();
   }

   public boolean ck() {
      return this.cx;
   }

   public void a(BiConsumer<Feature, Throwable> biConsumer) {
      this.c = biConsumer == null ? (feature4, exception3) -> {} : biConsumer;
   }

   public void a(String text11, Throwable exception4) {
      FeatureRegistry.Entry entry11 = this.a_method254(text11);
      this.j.add(text11);
      this.c.accept(entry11.a_recovered2, exception4);
      this.dt();
   }

   private void b(FeatureRegistry.Entry entry12) {
      entry12.a_recovered1 = new Subscriptions(this.b_recovered1);

      try {
         entry12.a_recovered2.a(entry12.a_recovered1);
      } catch (RuntimeException exception5) {
         entry12.a_recovered1.close();
         entry12.a_recovered1 = null;
         entry12.a_recovered3 = FeatureRegistry.Mode.UNAVAILABLE;
         this.j.add(entry12.a_recovered2.featureId());
         this.c.accept(entry12.a_recovered2, exception5);
      }
   }

   public void h(String text12, boolean enabled4) {
      if (enabled4 ? this.v.add(text12) : this.v.remove(text12)) {
         this.dt();
      }
   }

   public boolean l(String text13) {
      return (Boolean)this.a_method254(text13).bh.a();
   }

   public void g(String text14, boolean enabled5) {
      FeatureRegistry.Entry entry13 = this.a_method254(text14);
      if (this.cx && enabled5) {
         this.r.add(text14);
      }

      entry13.bh.a_method80(enabled5);
      this.dt();
   }

   private static final class Entry {
      Subscriptions a_recovered1;
      final Feature a_recovered2;
      FeatureRegistry.Mode a_recovered3 = FeatureRegistry.Mode.OFF;
      final SettingTypes.BooleanSetting bh;
      final SettingTypes.KeybindSetting b;

      Entry(Feature feature5, SettingTypes.BooleanSetting booleanSetting2, SettingTypes.KeybindSetting keybindSetting2) {
         this.a_recovered2 = feature5;
         this.bh = booleanSetting2;
         this.b = keybindSetting2;
      }
   }

   public enum Mode {
      ACTIVE,
      OFF,
      POLICY,
      CONFLICT,
      REQUIRES,
      AUTO_QUALITY,
      UNAVAILABLE;
   }
}
