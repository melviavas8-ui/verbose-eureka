package uwukozhurok.daamky.core;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class FeatureDescriptor {
   public final Set<String> f_recovered1;
   public final String e;
   public final FeatureCategory c;
   public final Set b_recovered1;
   public final String f_recovered2;
   public final List<String> ad;
   public final int ln;
   public final FeatureDescriptor.Mode b_recovered2;
   public final int ik;
   public final boolean cy;
   public final Set<String> q_recovered1;
   public final boolean q_recovered2;
   private static final Pattern f_recovered3 = Pattern.compile("[a-z_]+\\.[a-z0-9_]+");

   public static FeatureDescriptor.Entry b(String text) {
      if (!f_recovered3.matcher(text).matches()) {
         throw new IllegalArgumentException("feature id must be category.name in snake_case: " + text);
      } else {
         return new FeatureDescriptor.Entry(text);
      }
   }

   private FeatureDescriptor(FeatureDescriptor.Entry entry) {
      this.e = entry.l;
      this.c = entry.a_recovered3;
      this.f_recovered2 = entry.gb;
      this.ln = entry.cx;
      this.ik = entry.bn;
      this.b_recovered1 = entry.a_recovered2.isEmpty() ? Set.of() : Set.copyOf(entry.a_recovered2);
      this.b_recovered2 = entry.a_recovered1;
      this.ad = List.copyOf(entry.aq);
      this.cy = entry.fo;
      this.q_recovered2 = entry.cq;
      this.f_recovered1 = Set.copyOf(entry.u);
      this.q_recovered1 = Set.copyOf(entry.p);
   }

   public static final class Entry {
      private final String l;
      private List aq;
      private boolean cq;
      private FeatureDescriptor.Mode a_recovered1;
      private int cx;
      private Set u;
      private int bn;
      private boolean fo;
      private Set p;
      private final EnumSet a_recovered2;
      private FeatureCategory a_recovered3;
      private String gb = "dot";

      public FeatureDescriptor.Entry a(String text2) {
         this.gb = text2;
         return this;
      }

      public FeatureDescriptor.Entry a(PolicyCapability... values) {
         this.a_recovered2.addAll(List.of(values));
         return this;
      }

      private Entry(String text3) {
         this.a_recovered2 = EnumSet.noneOf(PolicyCapability.class);
         this.a_recovered1 = FeatureDescriptor.Mode.MVP;
         this.aq = List.of();
         this.cq = true;
         this.u = Set.of();
         this.p = Set.of();
         this.l = text3;
      }

      public FeatureDescriptor.Entry a(FeatureCategory featureCategory) {
         this.a_recovered3 = featureCategory;
         return this;
      }

      public FeatureDescriptor.Entry a(int value, int value2) {
         this.cx = value;
         this.bn = value2;
         return this;
      }

      public FeatureDescriptor.Entry a(boolean enabled) {
         this.fo = enabled;
         return this;
      }

      public FeatureDescriptor.Entry b(boolean enabled2) {
         this.cq = enabled2;
         return this;
      }

      public FeatureDescriptor.Entry c(String... values2) {
         this.aq = List.of(values2);
         return this;
      }

      public FeatureDescriptor.Entry a(FeatureDescriptor.Mode mode) {
         this.a_recovered1 = mode;
         return this;
      }

      public FeatureDescriptor a() {
         if (this.a_recovered3 == null) {
            throw new IllegalStateException(this.l + ": category is required");
         } else {
            return new FeatureDescriptor(this);
         }
      }

      public FeatureDescriptor.Entry b(String... values3) {
         this.p = Set.of(values3);
         return this;
      }

      public FeatureDescriptor.Entry a(String... values4) {
         this.u = Set.of(values4);
         return this;
      }
   }

   public enum Mode {
      MVP,
      V1_1,
      V1_2,
      V2_0;
   }
}
