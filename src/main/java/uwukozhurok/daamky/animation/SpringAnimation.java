package uwukozhurok.daamky.animation;

import uwukozhurok.daamky.core.ClientSettings;

public final class SpringAnimation {
   private float ka;
   public float jt;
   public float eg;
   private float dh;
   public float bo;

   public SpringAnimation a(SpringPreset springPreset) {
      this.ka = springPreset.rx;
      this.dh = springPreset.fl;
      return this;
   }

   public SpringAnimation(float amount, float amount2, float amount3) {
      this.eg = amount;
      this.bo = amount;
      this.ka = amount2;
      this.dh = amount3;
   }

   public SpringAnimation b(float amount4) {
      this.jt += amount4;
      return this;
   }

   public SpringAnimation c(float amount5) {
      this.bo = amount5;
      return this;
   }

   public static SpringAnimation b(float amount6, SpringPreset springPreset2) {
      return new SpringAnimation(amount6, springPreset2.rx, springPreset2.fl);
   }

   public SpringAnimation a_method1(float amount7) {
      this.eg = amount7;
      this.bo = amount7;
      this.jt = 0.0F;
      return this;
   }

   public void s(float amount8) {
      if (ClientSettings.bc) {
         this.eg = this.eg + (this.bo - this.eg) * (1.0F - (float)Math.exp(-amount8 / 0.040000003F));
         this.jt = 0.0F;
      } else {
         float amount9 = this.ka * (this.bo - this.eg) - this.dh * this.jt;
         this.jt += amount9 * amount8;
         this.eg = this.eg + this.jt * amount8;
      }
   }

   public boolean a_method2(float amount10) {
      return Math.abs(this.bo - this.eg) < amount10 && Math.abs(this.jt) < amount10;
   }
}
