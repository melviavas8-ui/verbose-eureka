package uwukozhurok.daamky.weather;

enum WeatherParticleKind {
      RAIN(13, 12898526, 15002870, 0.33999997F, 0.55F, 15.0F, 20.0F, 0.0F, 0.55F, 0.85F),
      SNOW(14, 16317439, 15134458, 0.03F, 0.1F, 0.75F, 1.4499999F, 0.55F, 1.0F, 1.0F),
      EMBERS(15, 16738836, 16757575, 0.034999996F, 0.089999996F, -1.3000001F, -0.39999998F, 0.7F, 0.5F, 1.0F),
      ASH(14, 4867396, 7037792, 0.02F, 0.044999998F, 0.35F, 0.7F, 0.6F, 0.8F, 0.85F),
      DUST(0, 14728324, 13146718, 0.03F, 0.08F, 0.1F, 0.4F, 0.4F, 1.5F, 0.55F),
      LEAVES(12, 8161844, 11565614, 0.05F, 0.08F, 0.6F, 1.2F, 1.2F, 1.4F, 0.95F),
      POLLEN(0, 16771494, 16774352, 0.023999998F, 0.05F, -0.120000005F, 0.12F, 0.5F, 0.6F, 0.7F),
      PETALS(12, 16754882, 16765662, 0.054999996F, 0.089999996F, 0.55F, 0.95F, 1.3F, 1.1F, 1.0F),
      DIAMOND(3, 14545663, 16777215, 0.02F, 0.044999998F, 0.08F, 0.21999998F, 0.25F, 0.4F, 1.0F),
      MOTES(0, 9218303, 13019391, 0.03F, 0.059999995F, -0.34999996F, -0.120000005F, 0.45F, 0.3F, 0.85F),
      BUBBLES(5, 13629183, 11069695, 0.03F, 0.089999996F, -1.4000001F, -0.59999996F, 0.35F, 0.2F, 0.75F),
      PLANKTON(0, 10219519, 13172720, 0.011999999F, 0.027999999F, -0.07999999F, 0.08F, 0.3F, 0.3F, 0.6F),
      NEON(0, 16732120, 5236991, 0.025000002F, 0.05F, -0.20000002F, -0.050000004F, 0.5F, 0.4F, 0.85F),
      SPORES(0, 11992890, 8191850, 0.022000002F, 0.05F, -0.5F, -0.14999999F, 0.55F, 0.6F, 0.8F),
      ACID(13, 12124010, 14352282, 0.3F, 0.5F, 13.0F, 17.0F, 0.0F, 0.5F, 0.75F),
      SPARKLES(3, 16766706, 16777215, 0.02F, 0.05F, -0.10000001F, 0.12F, 0.45F, 0.4F, 0.95F),
      CINDERS(15, 16762980, 16773304, 0.011999999F, 0.027999999F, -3.8000002F, -1.8999999F, 0.9F, 0.7F, 1.0F),
      FIREFLIES(0, 13631322, 16769642, 0.027999999F, 0.045999996F, -0.120000005F, 0.12F, 0.75F, 0.12F, 1.0F),
      BLOOD(0, 16722474, 16742986, 0.02F, 0.05F, -0.27999997F, -0.07999999F, 0.5F, 0.4F, 0.9F),
      GLOWSPORES(0, 4915160, 9080063, 0.017999997F, 0.044999998F, -0.14999999F, 0.1F, 0.8F, 0.3F, 1.0F);

   final int jb;
   final int ne;
   final float py;
   final float bc;
   final float cn;
   final float ma;
   final float jh;
   final float ps;
   final float pq;
   final int ny;

   boolean ac() {
      return this == FIREFLIES;
   }

   WeatherParticleKind(int value, int value2, int value3, float amount, float amount2, float amount3, float amount4, float amount5, float amount6, float amount7) {
      this.jb = value;
      this.ne = value2;
      this.ny = value3;
      this.ps = amount;
      this.bc = amount2;
      this.cn = amount3;
      this.jh = amount4;
      this.py = amount5;
      this.pq = amount6;
      this.ma = amount7;
   }

   boolean bj() {
      return this.jb == 13;
   }

   boolean be() {
      return this.jh < 0.0F;
   }

   boolean ad() {
      return switch (this) {
         case EMBERS, CINDERS, GLOWSPORES, SPORES, PETALS, DIAMOND, ACID, SPARKLES, PLANKTON, NEON, MOTES -> true;
         default -> false;
      };
   }
}
