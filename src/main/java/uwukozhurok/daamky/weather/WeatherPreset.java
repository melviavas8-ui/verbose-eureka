package uwukozhurok.daamky.weather;

public enum WeatherPreset {
      SERVER,
      CLEAR,
      RAIN,
      THUNDER,
      ECLIPSE,
      BLOOD_MOON,
      BIOLUM,
      SUMMER,
      WINDY,
      INFERNO,
      SAKURA,
      STARFALL,
      SPACE,
      UNDERWATER,
      RETRO,
      TOXIC,
      NOIR,
      DREAM,
      ASHEN;

   static WeatherPreset.Data b() {
      WeatherTextures weatherTextures = new WeatherTextures();
      weatherTextures.a(0, 11846616)
         .a(3, 0.5F)
         .a(4, 14213872)
         .a(8, 14082286)
         .a(11, 0.008999999F)
         .a(12, 0.02F)
         .a(13, 0.25F)
         .a(14, 0.8F)
         .a(15, 0.4F)
         .a(16, 15660799)
         .a(19, 0.3F)
         .a(21, 0.88000005F)
         .a(36, 0.7F)
         .a(59, 0.85F)
         .a(48, 0.12F);
      return new WeatherPreset.Data(weatherTextures, new WeatherParticleKind[]{WeatherParticleKind.SNOW}, new int[]{1400});
   }

   WeatherPreset.Data a_method84() {
      WeatherTextures weatherTextures2 = new WeatherTextures();

      return switch (this) {
         case SERVER, CLEAR -> new WeatherPreset.Data(weatherTextures2.a(59, 0.32000002F), new WeatherParticleKind[0], new int[0]);
         case RAIN -> {
            weatherTextures2.a(0, 6187124)
               .a(3, 0.55F)
               .a(4, 9344930)
               .a(7, 0.9F)
               .a(8, 8818844)
               .a(11, 0.010999999F)
               .a(12, 0.03F)
               .a(13, 0.35F)
               .a(14, 2.2F)
               .a(15, 0.8F)
               .a(16, 14477055)
               .a(19, 0.35F)
               .a(20, 0.9700001F)
               .a(21, 0.84000003F)
               .a(28, 658964)
               .a(31, 0.2F)
               .a(34, 1.0F)
               .a(36, 0.85F)
               .a(59, 0.95F)
               .a(48, 0.35F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.RAIN}, new int[]{1900});
         }
         case THUNDER -> {
            weatherTextures2.a(0, 3028290)
               .a(3, 0.7200001F)
               .a(4, 5792110)
               .a(7, 1.0F)
               .a(8, 5528939)
               .a(11, 0.015999999F)
               .a(12, 0.025000002F)
               .a(13, 0.55F)
               .a(14, 4.5F)
               .a(15, 1.8F)
               .a(16, 13161712)
               .a(19, 0.45F)
               .a(20, 1.08F)
               .a(21, 0.75F)
               .a(28, 263692)
               .a(31, 0.4F)
               .a(34, 1.0F)
               .a(35, 1.0F)
               .a(36, 1.0F)
               .a(59, 1.0F)
               .a(48, 0.25F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.RAIN}, new int[]{2400});
         }
         case ECLIPSE -> {
            weatherTextures2.a(10)
               .a(8, 2760250)
               .a(11, 0.008000001F)
               .a(12, 0.02F)
               .a(14, 0.3F)
               .a(16, 14207231)
               .a(19, 0.5F)
               .a(20, 1.1199999F)
               .a(21, 0.8F)
               .a(28, 328204)
               .a(31, 0.5F)
               .a(42, 0.45F)
               .a(58, 0.55F)
               .a(48, 0.18F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.MOTES, WeatherParticleKind.SPARKLES}, new int[]{260, 120});
         }
         case BLOOD_MOON -> {
            weatherTextures2.a(11)
               .a(8, 3803144)
               .a(11, 0.015999999F)
               .a(12, 0.017999997F)
               .a(13, 0.4F)
               .a(14, 0.8F)
               .a(16, 16757924)
               .a(19, 0.55F)
               .a(20, 1.1500001F)
               .a(21, 1.05F)
               .a(28, 1441792)
               .a(31, 0.55F)
               .a(48, 0.5F)
               .a(42, 0.35F)
               .a(58, 0.5F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.BLOOD, WeatherParticleKind.ASH}, new int[]{420, 240});
         }
         case BIOLUM -> {
            weatherTextures2.a(12)
               .a(8, 408132)
               .a(11, 0.017999997F)
               .a(12, 0.02F)
               .a(13, 0.35F)
               .a(14, 0.4F)
               .a(16, 11862000)
               .a(19, 0.55F)
               .a(20, 1.0599998F)
               .a(21, 1.1500001F)
               .a(28, 5148)
               .a(31, 0.4F)
               .a(48, 0.55F)
               .a(37, 0.55F)
               .a(42, 0.6499999F)
               .a(58, 0.7F)
               .a(7, 0.4F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.GLOWSPORES, WeatherParticleKind.PLANKTON}, new int[]{900, 500});
         }
         case SUMMER -> {
            weatherTextures2.a(0, 5148400)
               .a(3, 0.21999998F)
               .a(4, 16309412)
               .a(8, 16176794)
               .a(11, 0.005F)
               .a(12, 0.03F)
               .a(13, 0.3F)
               .a(14, 0.6F)
               .a(16, 16773336)
               .a(19, 0.38000003F)
               .a(20, 1.05F)
               .a(21, 1.1199999F)
               .a(22, 0.5F)
               .a(59, 0.42F)
               .a(39, 0.18F)
               .a(43, 16770736)
               .a(42, 0.2F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.POLLEN, WeatherParticleKind.FIREFLIES}, new int[]{520, 160});
         }
         case WINDY -> {
            weatherTextures2.a(0, 12096092)
               .a(3, 0.7200001F)
               .a(4, 14201978)
               .a(8, 13806190)
               .a(11, 0.031999998F)
               .a(12, 0.011999999F)
               .a(13, 0.9F)
               .a(14, 10.0F)
               .a(15, 4.0F)
               .a(16, 16772040)
               .a(19, 0.45F)
               .a(20, 0.95F)
               .a(21, 0.9F)
               .a(28, 4862488)
               .a(31, 0.3F)
               .a(36, 0.9F)
               .a(50, 0.85F)
               .a(59, 0.5F)
               .a(48, 0.4F)
               .a(22, 0.2F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.DUST, WeatherParticleKind.LEAVES}, new int[]{1600, 160});
         }
         case INFERNO -> {
            weatherTextures2.a(0, 786946)
               .a(3, 0.6F)
               .a(4, 9050632)
               .a(8, 3804678)
               .a(11, 0.011999999F)
               .a(12, 0.02F)
               .a(13, 0.6499999F)
               .a(14, 1.5F)
               .a(15, 0.8F)
               .a(16, 16765620)
               .a(19, 0.42F)
               .a(20, 1.1199999F)
               .a(21, 1.1199999F)
               .a(28, 1310720)
               .a(31, 0.5F)
               .a(22, 0.85F)
               .a(36, 1.0F)
               .a(57, 1.0F)
               .a(56, 1.0F)
               .a(42, 0.85F)
               .a(58, 1.0F)
               .a(48, 0.3F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.EMBERS, WeatherParticleKind.CINDERS, WeatherParticleKind.ASH}, new int[]{2000, 500, 300});
         }
         case SAKURA -> {
            weatherTextures2.a(0, 9875696)
               .a(3, 0.3F)
               .a(4, 16306400)
               .a(8, 16307940)
               .a(11, 0.0060000005F)
               .a(12, 0.03F)
               .a(13, 0.3F)
               .a(14, 1.8F)
               .a(15, 0.9F)
               .a(16, 16773364)
               .a(19, 0.3F)
               .a(21, 1.0599998F)
               .a(59, 0.35F)
               .a(42, 0.3F)
               .a(39, 0.21999998F)
               .a(43, 16769772);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.PETALS}, new int[]{560});
         }
         case STARFALL -> {
            weatherTextures2.a(0, 329756)
               .a(3, 0.88000005F)
               .a(4, 3809632)
               .a(8, 2234430)
               .a(11, 0.0060000005F)
               .a(12, 0.03F)
               .a(14, 0.3F)
               .a(16, 12897535)
               .a(19, 0.45F)
               .a(20, 1.05F)
               .a(21, 0.95F)
               .a(23, 1.0F)
               .a(28, 131850)
               .a(31, 0.3F)
               .a(60, 0.8F)
               .a(42, 0.35F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.MOTES}, new int[]{380});
         }
         case SPACE -> {
            weatherTextures2.a(7)
               .a(8, 919584)
               .a(11, 0.004F)
               .a(12, 0.02F)
               .a(14, 0.2F)
               .a(16, 14476543)
               .a(19, 0.45F)
               .a(20, 1.1500001F)
               .a(21, 0.85F)
               .a(28, 131082)
               .a(31, 0.4F)
               .a(42, 0.3F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.MOTES, WeatherParticleKind.DIAMOND}, new int[]{320, 260});
         }
         case UNDERWATER -> {
            weatherTextures2.a(9)
               .a(8, 674396)
               .a(11, 0.03F)
               .a(12, 0.0F)
               .a(13, 0.3F)
               .a(14, 0.3F)
               .a(16, 9234175)
               .a(19, 0.6F)
               .a(21, 0.9F)
               .a(37, 1.0F)
               .a(38, 1.0F)
               .a(39, 0.8F)
               .a(43, 12121343)
               .a(28, 4124)
               .a(31, 0.45F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.BUBBLES, WeatherParticleKind.PLANKTON}, new int[]{300, 600});
         }
         case RETRO -> {
            weatherTextures2.a(8)
               .a(8, 7215718)
               .a(11, 0.0060000005F)
               .a(12, 0.02F)
               .a(14, 0.4F)
               .a(16, 16764159)
               .a(19, 0.5F)
               .a(20, 1.1F)
               .a(21, 1.3F)
               .a(40, 1.0F)
               .a(42, 0.6F)
               .a(28, 1310750)
               .a(31, 0.4F)
               .a(51, 0.6499999F)
               .a(52, 0.7F)
               .a(58, 1.0F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.NEON}, new int[]{200});
         }
         case TOXIC -> {
            weatherTextures2.a(0, 5927444)
               .a(3, 0.75F)
               .a(4, 11851832)
               .a(8, 7248414)
               .a(11, 0.022000002F)
               .a(12, 0.015000001F)
               .a(13, 0.7F)
               .a(14, 1.2F)
               .a(15, 0.6F)
               .a(16, 14221210)
               .a(19, 0.55F)
               .a(20, 1.1F)
               .a(21, 1.1F)
               .a(42, 0.45F)
               .a(28, 663040)
               .a(31, 0.4F)
               .a(36, 0.9F)
               .a(7, 0.6F)
               .a(55, 1.0F)
               .a(48, 0.5F)
               .a(58, 0.35F)
               .a(59, 0.7F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.SPORES, WeatherParticleKind.ACID}, new int[]{800, 700});
         }
         case NOIR -> {
            weatherTextures2.a(0, 5789790)
               .a(3, 0.6F)
               .a(4, 9211026)
               .a(8, 8289924)
               .a(11, 0.011999999F)
               .a(12, 0.03F)
               .a(14, 1.5F)
               .a(19, 1.0F)
               .a(20, 1.3500001F)
               .a(21, 0.0F)
               .a(41, 1.0F)
               .a(28, 0)
               .a(31, 0.6F)
               .a(7, 0.7F)
               .a(34, 1.0F)
               .a(36, 1.0F)
               .a(53, 1.0F)
               .a(48, 0.15F)
               .a(59, 0.9F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.RAIN}, new int[]{1300});
         }
         case DREAM -> {
            weatherTextures2.a(0, 13021946)
               .a(3, 0.55F)
               .a(4, 16767210)
               .a(8, 16440562)
               .a(11, 0.01F)
               .a(12, 0.02F)
               .a(13, 0.4F)
               .a(14, 0.5F)
               .a(16, 16773887)
               .a(19, 0.4F)
               .a(20, 0.92F)
               .a(21, 0.9F)
               .a(42, 0.9F)
               .a(39, 0.4F)
               .a(43, 16769268)
               .a(54, 1.0F)
               .a(58, 0.45F)
               .a(59, 0.5F)
               .a(48, 0.25F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.SPARKLES, WeatherParticleKind.PETALS}, new int[]{460, 140});
         }
         case ASHEN -> {
            weatherTextures2.a(0, 5393484)
               .a(3, 0.75F)
               .a(4, 10386018)
               .a(8, 7103070)
               .a(11, 0.025000002F)
               .a(12, 0.011999999F)
               .a(13, 0.6F)
               .a(14, 1.1F)
               .a(15, 0.5F)
               .a(16, 16773344)
               .a(19, 0.5F)
               .a(20, 1.05F)
               .a(21, 0.45F)
               .a(28, 1313800)
               .a(31, 0.45F)
               .a(36, 1.0F)
               .a(56, 0.85F)
               .a(48, 0.35F)
               .a(59, 0.95F)
               .a(42, 0.2F);
            yield new WeatherPreset.Data(weatherTextures2, new WeatherParticleKind[]{WeatherParticleKind.ASH, WeatherParticleKind.EMBERS}, new int[]{1200, 140});
         }
      };
   }

   record Data(WeatherTextures look, WeatherParticleKind[] species, int[] counts) {
   }
}
