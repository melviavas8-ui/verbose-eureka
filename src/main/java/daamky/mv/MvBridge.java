package daamky.mv;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import daamky.gui.Modules;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.module.ModuleManager;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import daamky.ua.manager.Manager;
import daamky.ua.api.settings.impl.MultiModeSetting;
import daamky.ua.api.settings.bind.KeyBind;
import daamky.ua.api.settings.bind.InputType;
import java.util.function.BooleanSupplier;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.text.Translations;
import java.awt.Color;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.core.Feature;
import ru.morevisuals.core.FeatureRegistry;
import ru.morevisuals.loader.MvHooks;

/**
 * Exposes every MoreVisuals feature as a Daamky module, so all ClickGUI styles can toggle and
 * configure it. MoreVisuals' own config stays the source of truth for its values.
 */
public final class MvBridge {
    private static final Map<String, Runnable> PULL = new HashMap<>();
    private static boolean syncing;

    private static final Map<String, String> RUSSIAN = new HashMap<>();

    static {
        String table = "Mode=Режим|Color=Цвет|Speed=Скорость|Size=Размер|Distance=Дистанция|Targets=Цели|Strength=Сила|Range=Радиус действия|Radius=Радиус|Lifetime=Время жизни|Brightness=Яркость|Volume=Громкость|Self=На себе|Rise Speed=Скорость подъёма|Players=Игроки|Max Distance=Макс. дистанция|Glow=Свечение|Delay=Задержка|Color Mode=Режим цвета|Attack Range=Дистанция атаки|Wobble=Колебание|Triggers=Срабатывания|Through Walls=Сквозь стены|Style=Стиль|Smoothness=Плавность|Smart Crits=Умные криты|Shader Mode=Режим шейдера|Server=Сервер|Second Item=Второй предмет|Saturation=Насыщенность|Render=Отрисовка|Pulse Speed=Скорость пульсации|Priority=Приоритет|Only Items=Только предметы|Name=Имя|Length=Длина|Invisible=Невидимые|Health=Здоровье|Friends=Друзья|Friend Color=Цвет друзей|First Item=Первый предмет|Duration=Длительность|Attack Delay=Задержка атаки|Animation=Анимация|Alpha=Прозрачность|World Spread=Разброс|World Lifetime=Время жизни в мире|World Count=Количество|Wind=Ветер|Weather=Погода|Wave Color=Цвет волны|Wall Check=Проверка стен|Vertical=По вертикали|Trail Length=Длина следа|Totem Volume=Громкость тотема|Totem Sound=Звук тотема|Totem Color=Цвет тотема|Tint=Оттенок|Tint Color=Цвет оттенка|Time=Время|Theme Color=Цвет темы|Text Color=Цвет текста|Target Range=Дистанция цели|FOV=Угол обзора|Only Weapon=Только с оружием|Only Players=Только игроки|No Inventory Aim=Не целиться в инвентаре|Only Armored=Только в броне|Ignore Naked=Игнорировать без брони|Preset=Пресет|Look Range=Дистанция наведения|Keep Range=Держать дистанцию|Options=Опции|Auto Place=Автоустановка|Place Delay=Задержка установки|Return Item=Возвращать предмет|Return Slot=Возвращать слот|Smart=Умный режим|Golden Hearts=Золотые сердца|Double Crystal=Двойной кристалл|Aim Speed=Скорость наводки|Silent Aim=Скрытая наводка|Smooth Aim=Плавная наводка|Mobs=Мобы|Animals=Животные|Naked Players=Игроки без брони|Armor Stands=Стойки для брони|Crystal=Кристалл|Fall=Падение|Elytra=Элитры|Mace=Булава|Pause While Using=Пауза при использовании|Ignore Walls=Игнорировать стены|Sound Type=Тип звука|Pitch=Высота звука|Search Typing=Звук набора|Slider=Звук ползунка|Switch Category=Звук смены категории|No Settings=Звук без настроек|Button=Звук кнопки|Opening=Звук открытия|Closing=Звук закрытия|Unknown Command=Неизвестная команда|Language=Язык|Theme=Тема|Width=Ширина|Height=Высота|Count=Количество|Amount=Количество|Intensity=Интенсивность|Offset=Смещение|Scale=Масштаб|Opacity=Непрозрачность|Thickness=Толщина|Sound=Звук|Effect=Эффект|Enabled=Включено|Only Sword=Только меч|Fill=Заливка|Outline=Контур|Background=Фон|Smooth=Плавно|Glass Blur=Размытие стекла|Glass Refraction=Преломление стекла|Glass Frost=Матовость стекла|Type=Тип|Key=Клавиша";
        for (String pair : table.split("\\|")) {
            int eq = pair.indexOf('=');
            RUSSIAN.put(pair.substring(0, eq), pair.substring(eq + 1));
        }
    }

    /** Russian label for a Daamky setting; unknown names are shown as they are. */
    private static String russian(String name) {
        return RUSSIAN.getOrDefault(name, name);
    }

    private static String fixedName(String id) {
        return switch (id) {
            case "player.aura" -> "Player Glow";
            case "player.swing" -> "Swing Animation New";
            case "player.aspect" -> "Aspect Ratio New";
            case "player.hand_shader" -> "Shader Hand New";
            case "world.block_outline" -> "Block Overlay New";
            case "world.norender" -> "No Render New";
            case "ui.hotbar" -> "CustomHotbar New";
            default -> null;
        };
    }

    private MvBridge() {
    }

    public static void install(FeatureRegistry registry, ConfigManager config) {
        try {
            Manager manager = Manager.getInstance();
            if (manager == null || manager.getModuleManager() == null) return;
            ModuleManager modules = manager.getModuleManager();

            firstHudSetup(registry, config);

            JsonObject en = lang("en_us");
            JsonObject ru = lang("ru_ru");
            Set<String> taken = new HashSet<>();
            for (Module m : modules.getModules()) taken.add(norm(m.getName()));

            for (Feature feature : registry.b()) {
                String id = feature.featureId();
                if (id.equals("ui.main_menu") || id.contains("kill") || id.startsWith("daamky.")) continue;
                try {
                    String name = text(en, "morevisuals.feature." + id, pretty(id.substring(id.indexOf('.') + 1)));
                    String fixed = fixedName(id);
                    if (fixed != null) name = fixed;
                    else if (duplicate(taken, name, id)) name = name + " New";
                    while (modules.getByName(name).isPresent()) name = name + " New";
                    String desc = text(ru, "morevisuals.feature." + id + ".desc", text(ru, "morevisuals.feature." + id, name));
                    String english = text(en, "morevisuals.feature." + id + ".desc", name);
                    modules.register(new MvModule(name, english, category(id), registry, config, id, en, ru));
                    Translations.DAAMKY.put("morevisuals.feature." + id, name);
                } catch (Throwable t) {
                    System.err.println("[Daamky] module bridge failed for " + id + ": " + t);
                }
            }

            if (modules.getByName("MV Settings").isEmpty()) {
                modules.register(new MvOpener());
            }

            // Not bridged as a module, but listed by the exiled screen: give it its own name.
            Translations.DAAMKY.put("morevisuals.feature.combat.kill_effect", "KillEffect2");
            if (modules.getByName("GUI Blur").isEmpty()) {
                modules.register(new MvBlur(config));
            }
            exposeDaamky(registry, config, modules);

            // MoreVisuals -> Daamky: reflect changes made in the MoreVisuals screens.
            config.c(setting -> {
                Runnable pull = PULL.get(setting.ce);
                if (pull != null) sync(pull);
            });

            // Daamky's config was loaded before these modules existed: load again so their binds return.
            manager.getConfigManager().loadAll();
            Modules.bindToTarget(modules);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    /** Daamky modules -> MoreVisuals features, so the exiled ClickGUI lists them too. */
    private static void exposeDaamky(FeatureRegistry registry, ConfigManager config, ModuleManager modules) {
        Set<String> ids = new HashSet<>();
        for (Module module : new ArrayList<>(modules.getModules())) {
            if (module instanceof MvModule) continue;
            try {
                String slug = module.getName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
                String id = "daamky.m_" + slug;
                while (!ids.add(id)) id = id + "_x";
                expose(registry, config, module, id);
            } catch (Throwable t) {
                System.err.println("[Daamky] cannot show " + module.getName() + " in exiled GUI: " + t);
            }
        }
        registry.dt();
    }

    private static FeatureCategory featureCategory(ModuleCategory c) {
        return switch (c) {
            case COMBAT -> FeatureCategory.COMBAT;
            case MOVEMENT -> FeatureCategory.MOVEMENT;
            case VISUAL, WORLD, DISPLAY -> FeatureCategory.RENDER;
            case PLAYER -> FeatureCategory.PLAYER;
            case AUTOBUY, HVH -> FeatureCategory.HVH;
            default -> FeatureCategory.MISC;
        };
    }

    private static final class DaamkyFeature extends Feature {
        DaamkyFeature(FeatureDescriptor descriptor) {
            super(descriptor);
        }
    }

    private static void expose(FeatureRegistry registry, ConfigManager config, Module module, String id) {
        Translations.DAAMKY.put("morevisuals.feature." + id, module.getName());
        Translations.DAAMKY.put("morevisuals.feature." + id + ".desc", module.getDescription());
        registry.a(new DaamkyFeature(FeatureDescriptor.b(id)
                .a(module.getName().equals("Appearance") ? FeatureCategory.SETTINGS : featureCategory(module.getCategory()))
                .a("dot")
                .a(0, 0)
                .b(false)
                .c(module.getName().toLowerCase(Locale.ROOT))
                .a(module.isEnabled())
                .a()));
        sync(() -> registry.g(id, module.isEnabled()));
        module.addStateListener(changed -> sync(() -> registry.g(id, module.isEnabled())));
        PULL.put(id + ".enabled", () -> module.setEnabled(registry.l(id)));

        var bind = module.getBindSetting();
        KeybindSettingHolder.link(config, module, bind, id + ".bind");

        int index = 0;
        for (var setting : module.getSettings()) {
            String sid = id + ".s" + (index++);
            if (setting instanceof BooleanSetting b) {
                var mv = config.a_method105(new SettingTypes.BooleanSetting(sid, b.getValue()));
                link(mv, setting, sid, russian(b.getName()), () -> mv.a_method80(b.getValue()), () -> b.setValue((Boolean) mv.a()));
                b.addListener((x, o, n) -> sync(() -> mv.a_method80(n)));
            } else if (setting instanceof NumberSetting num) {
                var mv = config.a_method105(new SettingTypes.FloatSetting(sid, (float) num.getMin(), (float) num.getMax(),
                        num.getValue().floatValue(), (float) num.getStep()));
                link(mv, setting, sid, russian(num.getName()), () -> mv.a_method80(num.getValue().floatValue()),
                        () -> num.setValue((double) (Float) mv.a()));
                num.addListener((x, o, n) -> sync(() -> mv.a_method80(n.floatValue())));
            } else if (setting instanceof ModeSetting mode) {
                var mv = config.a_method105(new SettingTypes.ListSetting(sid, mode.getModes(), mode.getValue()));
                link(mv, setting, sid, russian(mode.getName()), () -> mv.a_method80(mode.getValue()), () -> mode.setValue((String) mv.a()));
                mode.addListener((x, o, n) -> sync(() -> mv.a_method80(n)));
            } else if (setting instanceof ColorSetting color) {
                var mv = config.a_method105(new SettingTypes.ColorSetting(sid, color.getValue().getRGB()));
                link(mv, setting, sid, russian(color.getName()), () -> mv.a_method80(color.getValue().getRGB()),
                        () -> color.setValue(new Color((Integer) mv.a(), true)));
                color.addListener((x, o, n) -> sync(() -> mv.a_method80(n.getRGB())));
            } else if (setting instanceof StringSetting text) {
                var mv = config.a_method105(new SettingTypes.StringSetting(sid, text.getValue(), 256));
                link(mv, setting, sid, russian(text.getName()), () -> mv.a_method80(text.getValue()), () -> text.setValue((String) mv.a()));
                text.addListener((x, o, n) -> sync(() -> mv.a_method80(n)));
            } else if (setting instanceof MultiModeSetting multi) {
                int option = 0;
                for (String name : multi.getModes()) {
                    String oid = sid + "_" + (option++);
                    var mv = config.a_method105(new SettingTypes.BooleanSetting(oid, multi.isSelected(name)));
                    link(mv, setting, oid, russian(multi.getName()) + ": " + russian(name), () -> mv.a_method80(multi.isSelected(name)),
                            () -> multi.setSelected(name, (Boolean) mv.a()));
                    multi.addListener((x, o, n) -> sync(() -> mv.a_method80(multi.isSelected(name))));
                }
            }
        }
    }

    private static void link(ru.morevisuals.config.Setting mv, daamky.ua.api.settings.Setting<?> source, String sid,
                             String label, Runnable push, Runnable pull) {
        Translations.DAAMKY.put("morevisuals.setting." + sid, label);
        mv.a((BooleanSupplier) source::isVisible);
        sync(push);
        PULL.put(sid, pull);
    }

    private static final class KeybindSettingHolder {
        static void link(ConfigManager config, Module module, daamky.ua.api.settings.impl.BindSetting bind, String sid) {
            var mv = config.a_method105(new SettingTypes.KeybindSetting(sid));
            Translations.DAAMKY.put("morevisuals.setting." + sid, "Клавиша");
            Runnable push = () -> {
                KeyBind key = module.getBind();
                mv.a_method80(key != null && key.getType() == InputType.KEYBOARD ? key.getCode() : -1);
            };
            sync(push);
            bind.addListener((x, o, n) -> sync(push));
            PULL.put(sid, () -> {
                int code = (Integer) mv.a();
                module.setBind(code < 0 ? KeyBind.NONE : KeyBind.keyboard(code));
            });
        }
    }

    /** One time: exiled draws the MoreVisuals HUD, so its basic widgets start enabled. */
    private static void firstHudSetup(FeatureRegistry registry, ConfigManager config) {
        SettingTypes.BooleanSetting done = (SettingTypes.BooleanSetting) config.a_method105(
                new SettingTypes.BooleanSetting("system.daamky_hud_v1", false));
        if ((Boolean) done.a()) return;
        for (String id : new String[]{"hud.watermark", "hud.armor", "hud.effects", "hud.target"}) {
            if (registry.b(id) != null) registry.g(id, true);
        }
        done.a_method80(true);
    }

    static void sync(Runnable r) {
        if (syncing) return;
        syncing = true;
        try {
            r.run();
        } catch (Throwable t) {
            System.err.println("[Daamky] module bridge sync failed: " + t);
        } finally {
            syncing = false;
        }
    }

    private static ModuleCategory category(String id) {
        if (id.contains("sprint")) return ModuleCategory.MOVEMENT;
        String group = id.substring(0, Math.max(0, id.indexOf('.')));
        return switch (group) {
            case "combat" -> ModuleCategory.VISUAL;
            case "player" -> ModuleCategory.PLAYER;
            case "ui", "system" -> ModuleCategory.MISC;
            default -> ModuleCategory.VISUAL;
        };
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static boolean duplicate(Set<String> taken, String name, String id) {
        String tail = norm(id.substring(id.indexOf('.') + 1));
        if (taken.contains(norm(name)) || taken.contains(tail)) return true;
        if (tail.contains("bright")) return taken.contains("fullbright");
        if (tail.contains("particle")) return taken.contains("particles");
        if (tail.contains("freelook")) return taken.contains("freelook");
        if (tail.contains("jump")) return taken.contains("jumpcircles") || taken.contains("jumpcircle");
        if (tail.contains("trail")) return taken.contains("dashtrail");
        if (tail.contains("swing")) return taken.contains("swinganimation");
        return false;
    }

    private static JsonObject lang(String code) {
        try (InputStream in = MvBridge.class.getResourceAsStream("/assets/morevisuals/lang/" + code + ".json")) {
            if (in == null) return new JsonObject();
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(r).getAsJsonObject();
            }
        } catch (Exception e) {
            return new JsonObject();
        }
    }

    private static String text(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }

    private static String pretty(String raw) {
        StringBuilder b = new StringBuilder();
        for (String part : raw.toLowerCase(Locale.ROOT).split("[_.]")) {
            if (part.isEmpty()) continue;
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return b.toString();
    }

    /** Blurred glass behind the MoreVisuals interface: looks nicer, costs a lot of FPS. */
    private static final class MvBlur extends Module {
        private final SettingTypes.BooleanSetting saved;

        MvBlur(ConfigManager config) {
            super("GUI Blur", "Blurred glass behind the interface. Costs FPS.", ModuleCategory.MISC);
            saved = (SettingTypes.BooleanSetting) config.a_method105(new SettingTypes.BooleanSetting("system.daamky_blur", false));
            sync(() -> setEnabled((Boolean) saved.a()));
            ru.morevisuals.blur.BlurPyramid.daamkyBlur = (Boolean) saved.a();
        }

        @Override
        public boolean shouldRestoreEnabledState() {
            return false;
        }

        @Override
        protected void onEnable() {
            apply(true);
        }

        @Override
        protected void onDisable() {
            apply(false);
        }

        private void apply(boolean on) {
            ru.morevisuals.blur.BlurPyramid.daamkyBlur = on;
            if (saved != null) saved.a_method80(on);
        }
    }

    /** Opens the MoreVisuals screen (HUD layout editor and extra options) in any GUI style. */
    private static final class MvOpener extends Module {
        MvOpener() {
            super("MV Settings", "Редактор HUD и дополнительные настройки", ModuleCategory.MISC);
        }

        @Override
        public boolean shouldRestoreEnabledState() {
            return false;
        }

        @Override
        protected void onEnable() {
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                setEnabled(false);
                MvHooks.key.pressed("atelier");
            });
        }
    }

    private static final class MvModule extends Module {
        private final FeatureRegistry registry;
        private final String id;

        MvModule(String name, String desc, ModuleCategory category, FeatureRegistry registry, ConfigManager config,
                 String id, JsonObject en, JsonObject ru) {
            super(name, desc, category);
            this.registry = registry;
            this.id = id;

            List<ru.morevisuals.config.Setting> own = new ArrayList<>();
            for (ru.morevisuals.config.Setting s : config.a()) {
                if (s.ce.startsWith(id + ".") && !s.ce.equals(id + ".enabled") && !s.ce.equals(id + ".key")) own.add(s);
            }
            Map<String, Integer> names = new LinkedHashMap<>();
            for (ru.morevisuals.config.Setting s : own) {
                String key = "morevisuals.setting." + s.ce;
                String label = text(en, key, pretty(s.ce.substring(id.length() + 1)));
                int n = names.merge(label, 1, Integer::sum);
                if (n > 1) label = label + " " + n;
                add(s, label, text(ru, key, label), key, en);
            }

            PULL.put(id + ".enabled", () -> setEnabled(registry.l(id)));
            sync(() -> setEnabled(registry.l(id)));
        }

        private void add(ru.morevisuals.config.Setting s, String label, String desc, String key, JsonObject en) {
            if (s instanceof SettingTypes.BooleanSetting) {
                BooleanSetting d = register(new BooleanSetting(label, desc, (Boolean) s.a()));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n)));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue((Boolean) s.a()));
            } else if (s instanceof SettingTypes.FloatSetting f) {
                double step = f.bl > 0f ? f.bl : Math.max(0.001, (f.r - f.ul) / 100.0);
                NumberSetting d = register(new NumberSetting(label, desc, ((Float) s.a()), f.ul, f.r, step));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n.floatValue())));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue((double) (Float) s.a()));
            } else if (s instanceof SettingTypes.EnumSetting e) {
                Enum[] values = e.options();
                String[] modes = new String[values.length];
                for (int i = 0; i < values.length; i++) {
                    String raw = values[i].name().toLowerCase(Locale.ROOT);
                    modes[i] = text(en, key + "." + raw, pretty(raw));
                }
                ModeSetting d = register(new ModeSetting(label, desc, modes[((Enum) s.a()).ordinal()], modes));
                d.addListener((x, o, n) -> sync(() -> {
                    for (int i = 0; i < modes.length; i++) {
                        if (modes[i].equals(n)) {
                            s.a_method80(values[i]);
                            break;
                        }
                    }
                }));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue(modes[((Enum) s.a()).ordinal()]));
            } else if (s instanceof SettingTypes.ColorSetting) {
                ColorSetting d = register(new ColorSetting(label, desc, new Color((Integer) s.a(), true)));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n.getRGB())));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue(new Color((Integer) s.a(), true)));
            } else if (s instanceof SettingTypes.ColorChoiceSetting c) {
                ColorSetting d = register(new ColorSetting(label, desc, new Color(c.f())));
                d.addListener((x, o, n) -> sync(() -> c.d(n.getRGB() & 0xFFFFFF)));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue(new Color(c.f())));
            } else if (s instanceof SettingTypes.StringSetting t) {
                StringSetting d = register(new StringSetting(label, desc, (String) s.a(), t.mj));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n)));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue((String) s.a()));
            }
        }

        @Override
        public boolean shouldRestoreEnabledState() {
            return false;
        }

        @Override
        protected void onEnable() {
            sync(() -> registry.g(id, true));
        }

        @Override
        protected void onDisable() {
            sync(() -> registry.g(id, false));
        }
    }
}
