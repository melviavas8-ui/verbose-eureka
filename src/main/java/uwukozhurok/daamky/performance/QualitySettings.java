package uwukozhurok.daamky.performance;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.Feature;

public final class QualitySettings {
   private boolean dw;
   private final FrameProfiler a_recovered1;
   private int kt;
   private QualitySettings.Mode a_recovered2;
   private boolean gk;
   private final int to;
   private QualitySettings.@Nullable Entry a_recovered3;
   private float pm;
   private float gl;
   private float lv;
   private boolean ey;
   private final int tg;
   private final List<QualitySettings.Entry> av;
   private final List<QualitySettings.Entry> an = new ArrayList();
   private int ns;

   private void er() {
      this.av.clear();
      this.av.addAll(this.an);
      if (this.a_recovered2 == QualitySettings.Mode.COST) {
         this.av.sort((entry, entry2) -> {
            boolean enabled = !entry.ae() || entry.cp;
            boolean enabled2 = !entry2.ae() || entry2.cp;
            if (enabled != enabled2) {
               return enabled ? -1 : 1;
            }

            int value = Float.compare(entry2.af(), entry.af());
            return value != 0 ? value : Integer.compare(entry.pb, entry2.pb);
         });
      } else {
         this.av.sort((entry3, entry4) -> Integer.compare(entry3.pb, entry4.pb));
      }
   }

   public boolean de() {
      return this.dw;
   }

   public float cd() {
      return this.pm + this.lv;
   }

   public QualitySettings.Mode a_method174() {
      return this.a_recovered2;
   }

   public float ax() {
      return this.gl;
   }

   public void a(FeatureRegistry featureRegistry) {
      int value2 = featureRegistry.b().size();
      if (value2 != this.ns) {
         this.b(featureRegistry);
      }

      boolean enabled3 = this.a_recovered1.l() != this.kt;

      for (QualitySettings.Entry entry5 : this.an) {
         if (entry5.ae()) {
            Feature feature = featureRegistry.b(entry5.dr);
            boolean enabled4 = feature != null && featureRegistry.l(entry5.dr);
            boolean enabled5 = feature != null && featureRegistry.c(entry5.dr);
            if (enabled4 != entry5.ei || enabled5 != entry5.cp) {
               enabled3 = true;
            }

            entry5.ei = enabled4;
            entry5.cp = enabled5;
         }
      }

      if (enabled3) {
         this.kt = this.a_recovered1.l();
         this.pm = 0.0F;
         this.lv = 0.0F;
         this.dw = this.a_recovered1.ai() > 0;
         this.gk = (this.a_recovered1.a_method177(this.tg) & 1L << this.to) != 0L;

         for (QualitySettings.Entry entry6 : this.an) {
            entry6.ty = this.a_recovered1.b(entry6.vz);
            entry6.c = this.a_recovered1.g(entry6.vz);
            if (this.a(entry6)) {
               this.pm = this.pm + entry6.ty;
               this.lv = this.lv + Math.max(0.0F, entry6.c);
            }
         }

         this.fa();
         this.er();
      }
   }

   public List<QualitySettings.Entry> k() {
      return this.av;
   }

   public QualitySettings(FrameProfiler frameProfiler) {
      this.av = new ArrayList();
      this.kt = -1;
      this.ns = -1;
      this.a_recovered2 = QualitySettings.Mode.COST;
      this.a_recovered1 = frameProfiler;
      this.tg = frameProfiler.a("glass", FrameProfiler.Mode.SHARED);
      this.to = frameProfiler.a("atelier", FrameProfiler.Mode.SYSTEM);
   }

   public void a(QualitySettings.Mode mode) {
      if (mode != this.a_recovered2) {
         this.a_recovered2 = mode;
         this.er();
      }
   }

   public float ar() {
      return this.pm;
   }

   public int at() {
      return this.kt;
   }

   public QualitySettings.@Nullable Entry a_method175() {
      return this.a_recovered3;
   }

   private void fa() {
      this.a_recovered3 = null;
      this.gl = 0.0F;
      this.ey = false;

      for (QualitySettings.Entry entry7 : this.an) {
         if (entry7.ae() && entry7.cp && !entry7.dr.equals("system.budget")) {
            boolean enabled6 = this.b(this.tg, entry7.vz);
            float amount = entry7.af() + (enabled6 ? this.l(this.tg) : 0.0F);
            if (amount > this.gl) {
               this.a_recovered3 = entry7;
               this.gl = amount;
               this.ey = enabled6;
            }
         }
      }
   }

   public boolean cg() {
      return this.ey;
   }

   public float cb() {
      return this.lv;
   }

   public boolean a(QualitySettings.Entry entry8) {
      return entry8.vz != this.to && (!this.gk || entry8.vz != this.tg);
   }

   private void b(FeatureRegistry featureRegistry2) {
      this.an.clear();
      int value3 = 0;

      for (Feature feature2 : featureRegistry2.b()) {
         this.an.add(new QualitySettings.Entry(this.a_recovered1.a(feature2.featureId(), FrameProfiler.Mode.FEATURE), feature2.featureId(), FrameProfiler.Mode.FEATURE, value3++));
      }

      for (int index = 0; index < this.a_recovered1.ca(); index++) {
         if (this.a_recovered1.a_method176(index) != FrameProfiler.Mode.FEATURE) {
            QualitySettings.Entry entry9 = new QualitySettings.Entry(index, this.a_recovered1.e(index), this.a_recovered1.a_method176(index), value3++);
            entry9.ei = true;
            entry9.cp = true;
            this.an.add(entry9);
         }
      }

      this.ns = featureRegistry2.b().size();
      this.kt = -1;
   }

   public boolean b(int value4, int value5) {
      long time = this.a_recovered1.a_method177(value4) & ~(1L << this.to);
      return time == 1L << value5;
   }

   private float l(int value6) {
      for (QualitySettings.Entry entry10 : this.an) {
         if (entry10.vz == value6) {
            return entry10.af();
         }
      }

      return 0.0F;
   }

   public float c() {
      float amount2 = Math.max(0.0F, this.a_recovered1.b(this.to)) + Math.max(0.0F, this.a_recovered1.g(this.to));
      if (this.gk) {
         amount2 += Math.max(0.0F, this.a_recovered1.b(this.tg)) + Math.max(0.0F, this.a_recovered1.g(this.tg));
      }

      return amount2;
   }

   public static final class Entry {
      public final String dr;
      final int pb;
      public boolean cp;
      public boolean ei;
      public float ty;
      public final int vz;
      public final FrameProfiler.Mode a;
      public float c;

      public float af() {
         return this.ty + Math.max(0.0F, this.c);
      }

      public boolean ae() {
         return this.a == FrameProfiler.Mode.FEATURE;
      }

      Entry(int value7, String text, FrameProfiler.Mode mode2, int value8) {
         this.vz = value7;
         this.dr = text;
         this.a = mode2;
         this.pb = value8;
      }
   }

   public enum Mode {
      COST,
      ORDER;
   }
}
