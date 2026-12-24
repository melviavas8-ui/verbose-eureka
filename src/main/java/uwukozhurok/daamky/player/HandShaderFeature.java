package uwukozhurok.daamky.player;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class HandShaderFeature extends Feature {
   private SettingTypes.EnumSetting ad;
   private SettingTypes.EnumSetting aq;
   private final Map<Identifier, RenderType>[] a_recovered1 = new Map[HandShaderFeature.Mode.values().length];
   public static final String ag = "player.hand_shader";
   private static final RenderPipeline[] a_recovered2 = new RenderPipeline[HandShaderFeature.Mode.values().length];
   private SettingTypes.FloatSetting bh;

   static {
      for (HandShaderFeature.Mode mode : HandShaderFeature.Mode.values()) {
         a_recovered2[mode.ordinal()] = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(ModRenderPipelines.a("pipeline/hand_fx_" + mode.name().toLowerCase(Locale.ROOT)))
            .withVertexShader(Identifier.withDefaultNamespace("core/entity"))
            .withFragmentShader(ModRenderPipelines.a("core/hand_fx"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withShaderDefine("MV_STYLE", mode.ordinal() + 1)
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withSampler("Sampler2")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS)
            .build();
      }
   }

   public HandShaderFeature() {
      super(
         FeatureDescriptor.b("player.hand_shader")
            .a(FeatureCategory.PLAYER)
            .a("hand")
            .a(0, 1)
            .c(
               "hand shader",
               "hand glint",
               "шейдер рук",
               "перелив",
               "руки",
               "хром",
               "неон",
               "голограмма",
               "галактика",
               "лава",
               "кристалл",
               "золото",
               "код",
               "плазма"
            )
            .a()
      );

      for (int index = 0; index < this.a_recovered1.length; index++) {
         this.a_recovered1[index] = new HashMap();
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.handSkin = new QjangleHooks.HandSkin() {
         @Override
         public int tint() {
            boolean enabled = ClientSettings.em;

            return switch ((HandShaderFeature.Preset)HandShaderFeature.this.aq.a()) {
               case THEME -> ThemeColors.nh & 16777215 | (enabled ? 253 : 255) << 24;
               case OWN -> ThemeColors.a((Float)HandShaderFeature.this.bh.a() / 360.0F, 0.6F, 1.0F) & 16777215 | (enabled ? 253 : 255) << 24;
               case RAINBOW -> (enabled ? 252 : 254) << 24 | 16777215;
            };
         }

         @Override
         public RenderType type(Identifier identifier) {
            HandShaderFeature.Mode mode2 = (HandShaderFeature.Mode)HandShaderFeature.this.ad.a();
            return HandShaderFeature.this.a_recovered1[mode2.ordinal()]
               .computeIfAbsent(
                  identifier,
                  identifier2 -> RenderType.create(
                     "qjangle_hand_" + mode2.name().toLowerCase(Locale.ROOT),
                     RenderSetup.builder(HandShaderFeature.a_recovered2[mode2.ordinal()]).withTexture("Sampler0", identifier2).useLightmap().useOverlay().createRenderSetup()
                  )
               );
         }
      };
   }

   @Override
   protected void ah() {
      QjangleHooks.handSkin = null;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ad = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", HandShaderFeature.Mode.class, HandShaderFeature.Mode.FLOW));
      this.aq = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".colour", HandShaderFeature.Preset.class, HandShaderFeature.Preset.THEME));
      this.bh = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".hue", 0.0F, 359.0F, 300.0F, 1.0F).a(result -> Math.round(result) + "°"));
      this.bh.a(() -> this.aq.a() == HandShaderFeature.Preset.OWN);
   }

   public enum Mode {
      CHROME,
      NEON,
      HOLO,
      FLOW,
      GALAXY,
      LAVA,
      CRYSTAL,
      GOLD,
      CODE,
      PLASMA;
   }

   public enum Preset {
      THEME,
      OWN,
      RAINBOW;
   }
}
