package uwukozhurok.daamky.weather;

final class WeatherTextures {
   static final int pl = 0;
   static final int im = 3;
   static final int tn = 4;
   static final int uq = 7;
   static final int su = 8;
   static final int j = 11;
   static final int ya = 12;
   static final int gx = 13;
   static final int u = 14;
   static final int du = 15;
   static final int fj = 16;
   static final int um = 19;
   static final int ao = 20;
   static final int nw = 21;
   static final int l = 22;
   static final int gr = 23;
   static final int hh = 24;
   static final int qh = 27;
   static final int aq = 28;
   static final int yu = 31;
   static final int ls = 32;
   static final int ky = 33;
   static final int za = 34;
   static final int cl = 35;
   static final int mp = 36;
   static final int wt = 37;
   static final int rg = 50;
   final float[] br = new float[61];
   static final int fq = 55;
   static final int mo = 38;
   static final int fu = 59;
   static final int qj = 42;
   static final int pa = 53;
   int hs;
   static final int zc = 51;
   static final int op = 40;
   static final int wo = 43;
   static final int om = 41;
   static final int ct = 49;
   static final int ab = 58;
   static final int ou = 61;
   static final int as = 52;
   static final int un = 60;
   static final int jo = 39;
   static final int wk = 57;
   static final int f = 56;
   static final int ce = 48;
   static final int wp = 46;
   static final int gg = 54;
   static final int ud = 47;

   WeatherTextures a(int value, float amount) {
      this.br[value] = amount;
      return this;
   }

   WeatherTextures a(int value2, int value3) {
      this.br[value2] = (value3 >> 16 & 0xFF) / 255.0F;
      this.br[value2 + 1] = (value3 >> 8 & 0xFF) / 255.0F;
      this.br[value2 + 2] = (value3 & 0xFF) / 255.0F;
      return this;
   }

   WeatherTextures a() {
      WeatherTextures weatherTextures = new WeatherTextures();
      System.arraycopy(this.br, 0, weatherTextures.br, 0, 61);
      weatherTextures.hs = this.hs;
      return weatherTextures;
   }

   WeatherTextures() {
      this.br[20] = 1.0F;
      this.br[21] = 1.0F;
      this.a(16, 16777215);
      this.a(24, 16054527);
      this.a(43, 16774360);
   }

   void a(WeatherTextures weatherTextures2, float amount2) {
      for (int index = 0; index < 61; index++) {
         this.br[index] = this.br[index] + (weatherTextures2.br[index] - this.br[index]) * amount2;
      }
   }

   boolean g() {
      if (this.hs == 0
         && !(this.br[3] > 0.003F)
         && !(this.br[7] > 0.003F)
         && !(this.br[11] > 5.0E-5F)
         && !(this.br[19] > 0.003F)
         && !(this.br[22] > 0.003F)
         && !(this.br[23] > 0.003F)
         && !(this.br[31] > 0.003F)
         && !(this.br[32] > 0.003F)
         && !(this.br[33] > 0.003F)
         && !(this.br[37] > 0.003F)
         && !(this.br[40] > 0.003F)
         && !(this.br[41] > 0.003F)
         && !(this.br[42] > 0.003F)
         && !(this.br[39] > 0.003F)) {
         for (int index2 = 48; index2 <= 60; index2++) {
            if (index2 != 58 && this.br[index2] > 0.003F) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   WeatherTextures a(int value4) {
      this.hs = value4;
      return this;
   }
}
