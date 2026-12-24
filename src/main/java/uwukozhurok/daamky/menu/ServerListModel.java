package uwukozhurok.daamky.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;

final class ServerListModel {
   double l;
   private int uc;
   private List v;
   double c;
   private List ah;
   private final Map<String, SpringAnimation> bb;
   private String bu;
   private int ay;
   private final Map<String, SpringAnimation> af = new HashMap();
   private String as;

   String c() {
      return this.bu;
   }

   boolean f(double amount, double amount2) {
      ServerListModel.Region region = this.a(amount, amount2);
      this.as = region == null ? null : region.id();
      if (region != null) {
         this.b_method147(region.id());
      }

      return region != null;
   }

   void ds() {
      this.ah = this.v;
      this.ay = this.uc;
      ServerListModel.Region region2 = this.a(this.l, this.c);
      this.bu = region2 == null ? null : region2.id();
   }

   void j(float amount3) {
      for (Entry entry : this.af.entrySet()) {
         ((SpringAnimation)entry.getValue()).c(((String)entry.getKey()).equals(this.bu) ? 1.0F : 0.0F);
         ((SpringAnimation)entry.getValue()).s(amount3);
      }

      for (Entry entry2 : this.bb.entrySet()) {
         ((SpringAnimation)entry2.getValue()).c(((String)entry2.getKey()).equals(this.as) && ((String)entry2.getKey()).equals(this.bu) ? 1.0F : 0.0F);
         ((SpringAnimation)entry2.getValue()).s(amount3);
      }
   }

   void b(String text, float amount4, float amount5, float amount6, float amount7) {
      this.v.add(new ServerListModel.Region(text, amount4, amount5, amount6, amount7, null));
   }

   boolean b(double amount8, double amount9) {
      ServerListModel.Region region3 = this.a(amount8, amount9);
      String text2 = this.as;
      this.as = null;
      if (region3 != null && region3.id().equals(text2) && region3.action() != null) {
         region3.action().run();
         return true;
      } else {
         return region3 != null;
      }
   }

   float a_method146(String text3) {
      return this.af.computeIfAbsent(text3, text4 -> SpringAnimation.b(0.0F, SpringPreset.SNAPPY)).eg;
   }

   void ia() {
      this.uc = this.v.size();
   }

   void y() {
      this.v = new ArrayList();
      this.uc = 0;
   }

   boolean l() {
      return this.ay > 0;
   }

   ServerListModel.Region a(double amount10, double amount11) {
      for (int index = this.ah.size() - 1; index >= this.ay; index--) {
         ServerListModel.Region region4 = (ServerListModel.Region)this.ah.get(index);
         if (region4.a(amount10, amount11)) {
            return region4;
         }
      }

      return null;
   }

   ServerListModel() {
      this.bb = new HashMap();
      this.ah = new ArrayList();
      this.v = new ArrayList();
      this.l = -1.0;
      this.c = -1.0;
   }

   void a(String text5, float amount12, float amount13, float amount14, float amount15, Runnable runnable) {
      this.v.add(new ServerListModel.Region(text5, amount12, amount13, amount14, amount15, runnable));
   }

   float b_method147(String text6) {
      return this.bb.computeIfAbsent(text6, text7 -> SpringAnimation.b(0.0F, SpringPreset.STIFF)).eg;
   }

   boolean d(double amount16, double amount17) {
      return this.a(amount16, amount17) != null;
   }

   boolean g(String text8) {
      return text8.equals(this.bu);
   }

   record Region(String id, float x, float y, float w, float h, Runnable action) {
      boolean a(double amount18, double amount19) {
         return amount18 >= this.x && amount19 >= this.y && amount18 < this.x + this.w && amount19 < this.y + this.h;
      }
   }
}
