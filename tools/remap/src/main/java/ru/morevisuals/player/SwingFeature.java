package ru.morevisuals.player;

import java.util.Locale;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

public final class SwingFeature extends Feature {
   public static final String dq = "player.swing";
   private final long[] k = new long[2];
   private SettingTypes.EnumSetting az;
   private static final float ms = 0.3F;
   private SettingTypes.FloatSetting u;
   private SettingTypes.EnumSetting w;
   private SettingTypes.FloatSetting b;
   private SettingTypes.FloatSetting bm;
   public int lj;
   private final float[] p = new float[2];
   private SettingTypes.FloatSetting ae;
   private SettingTypes.FloatSetting af;
   private SettingTypes.FloatSetting ai;
   private SettingTypes.FloatSetting bj;
   private SettingTypes.FloatSetting an;

   @Override
   protected void a(ConfigManager configManager) {
      this.az = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", SwingFeature.Mode2.class, SwingFeature.Mode2.SMOOTH));
      this.af = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".speed", 0.5F, 2.0F, 1.0F, 0.1F).a(result -> "×" + String.format(Locale.ROOT, "%.1f", result).replace('.', ','))
      );
      this.bm = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".power", 0.3F, 1.6F, 1.0F, 0.05F).a(result2 -> Math.round(result2 * 100.0F) + " %")
      );
      this.w = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".curve", SwingFeature.Mode.class, SwingFeature.Mode.SOFT));
      this.ai = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".forward", -0.59999996F, 0.6F, 0.21999998F, 0.01F).a(HandsFeature::k));
      this.ae = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".up", -0.39999998F, 0.4F, 0.12F, 0.01F).a(HandsFeature::k));
      this.bj = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".aside", -0.39999998F, 0.4F, 0.15999998F, 0.01F).a(HandsFeature::k));
      this.u = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".pitch", -180.0F, 180.0F, -45.0F, 1.0F).a(HandsFeature::b));
      this.b = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".yaw", -180.0F, 180.0F, 30.0F, 1.0F).a(HandsFeature::b));
      this.an = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".roll", -180.0F, 180.0F, -12.0F, 1.0F).a(HandsFeature::b));
      this.w.a(() -> this.az.a() == SwingFeature.Mode2.CUSTOM);

      for (SettingTypes.FloatSetting floatSetting : new SettingTypes.FloatSetting[]{this.ai, this.ae, this.bj, this.u, this.b, this.an}) {
         floatSetting.a(() -> this.az.a() == SwingFeature.Mode2.CUSTOM);
      }
   }

   private static void a(MatrixStack matrices, float amount, int value) {
      float amount2 = MathHelper.sin(amount * amount * 3.1415925F);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value * (45.0F + amount2 * -20.0F)));
      float amount3 = MathHelper.sin(MathHelper.sqrt(amount) * 3.1415925F);
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value * amount3 * -20.0F));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(amount3 * -80.0F));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value * -45.0F));
   }

   private boolean a(MatrixStack matrices2, float amount4, boolean enabled) {
      int value2 = enabled ? 0 : 1;
      long timestamp = System.nanoTime();
      if (amount4 > 0.0F && (this.p[value2] == 0.0F || amount4 < this.p[value2] - 0.25F)) {
         this.k[value2] = timestamp;
      }

      this.p[value2] = amount4;
      float amount5 = 0.0F;
      if (this.k[value2] != 0L) {
         amount5 = (float)(timestamp - this.k[value2]) / 1.0E9F / (0.3F / (Float)this.af.a());
         if (amount5 >= 1.0F) {
            amount5 = 0.0F;
            this.k[value2] = 0L;
         }
      }

      if (amount5 > 0.0F) {
         this.lj++;
      }

      this.b(matrices2, amount5, enabled ? 1 : -1);
      return true;
   }

   private void b(MatrixStack matrices3, float amount6, int value3) {
      if (amount6 <= 0.0F) {
         matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * 45.0F));
         matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * -45.0F));
      } else {
         float amount7 = MathHelper.sin(amount6 * 3.1415925F) * (Float)this.bm.a();
         switch ((SwingFeature.Mode2)this.az.a()) {
            case SMOOTH:
               float amount8 = amount6 * amount6 * (3.0F - 2.0F * amount6);
               matrices3.translate(
                  value3 * -0.39999998F * MathHelper.sin(MathHelper.sqrt(amount8) * 3.1415925F),
                  0.2F * MathHelper.sin(MathHelper.sqrt(amount8) * 3.1415925F * 2.0F),
                  -0.20000002F * MathHelper.sin(amount8 * 3.1415925F)
               );
               a(matrices3, amount8, value3);
               break;
            case CHOP:
               matrices3.translate(value3 * -0.22000001F * amount7, 0.12F * amount7 - 0.18F * amount6 * amount7, -0.15999998F * amount7);
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * (45.0F - 25.0F * amount7)));
               matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value3 * (30.0F - 70.0F * amount6) * amount7));
               matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-75.0F * MathHelper.sin(MathHelper.sqrt(amount6) * 3.1415925F)));
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * -45.0F));
               break;
            case LUNGE:
               matrices3.translate(value3 * -0.07999999F * amount7, 0.03F * amount7, -0.38000003F * amount7);
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * 45.0F));
               matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-14.0F * amount7));
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * -45.0F));
               break;
            case SPIN:
               float amount9 = amount6 * amount6 * (3.0F - 2.0F * amount6);
               matrices3.translate(value3 * -0.120000005F * amount7, 0.059999995F * amount7, -0.120000005F * amount7);
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * 45.0F));
               matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-360.0F * amount9));
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * -45.0F));
               break;
            case CUSTOM:
               float amount10 = switch ((SwingFeature.Mode)this.w.a()) {
                  case SOFT -> MathHelper.sin(amount6 * 3.1415925F);
                  case SHARP -> (float)Math.pow(MathHelper.sin(MathHelper.sqrt(amount6) * 3.1415925F), 1.5);
                  case SPRING -> MathHelper.sin(amount6 * 3.1415925F) * (1.0F + 0.25F * MathHelper.sin(amount6 * 3.1415925F * 3.0F) * (1.0F - amount6));
               } * (Float)this.bm.a();
               matrices3.translate(value3 * -(Float)this.bj.a() * amount10, (Float)this.ae.a() * amount10, -(Float)this.ai.a() * amount10);
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * 45.0F));
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * (Float)this.b.a() * amount10));
               matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees((Float)this.u.a() * amount10));
               matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value3 * (Float)this.an.a() * amount10));
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value3 * -45.0F));
         }
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.k[0] = this.k[1] = 0L;
      this.p[0] = this.p[1] = 0.0F;
      MvHooks.swing = this::a;
   }

   public SwingFeature() {
      super(FeatureDescriptor.b("player.swing").a(FeatureCategory.PLAYER).a("sword").a(0, 0).c("swing animations", "animations", "анимации", "анимация удара", "взмах", "1.7").a());
   }

   @Override
   protected void ah() {
      MvHooks.swing = null;
   }

   public enum Mode {
      SOFT,
      SHARP,
      SPRING;
   }

   public enum Mode2 {
      SMOOTH,
      CHOP,
      LUNGE,
      SPIN,
      CUSTOM;
   }
}
