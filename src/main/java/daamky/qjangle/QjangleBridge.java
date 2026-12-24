package daamky.qjangle;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import daamky.gui.Modules;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.module.ModuleManager;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ButtonSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import daamky.ua.manager.Manager;
import daamky.ua.api.settings.impl.MultiModeSetting;
import daamky.ua.api.settings.bind.KeyBind;
import daamky.ua.api.settings.bind.InputType;
import java.util.function.BooleanSupplier;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.text.Translations;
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
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.loader.QjangleHooks;

/**
 * Exposes every Daamky feature as a Daamky module, so all ClickGUI styles can toggle and
 * configure it. Daamky' own config stays the source of truth for its values.
 */
public final class QjangleBridge {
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

    private QjangleBridge() {
    }

    public static void install(FeatureRegistry registry, ConfigManager config) {
        try {
            Manager manager = Manager.getInstance();
            if (manager == null || manager.getModuleManager() == null) return;
            ModuleManager modules = manager.getModuleManager();

            firstHudSetup(registry, config);
            uwukozhurok.daamky.cosmetics.DaamkyWardrobe.install(registry, config);
            uwukozhurok.daamky.cosmetics.CosmeticStateCache.a = uwukozhurok.daamky.cosmetics.CosmeticShare::remote;
            SettingTypes.BooleanSetting calm = (SettingTypes.BooleanSetting) config.a_method105(
                    new SettingTypes.BooleanSetting("system.daamky_no_auto_v1", false));
            if (!(Boolean) calm.a()) {
                if (registry.b("system.auto_quality") != null) registry.g("system.auto_quality", false);
                calm.a_method80(true);
            }

            JsonObject en = lang("en_us");
            JsonObject ru = lang("ru_ru");
            Set<String> taken = new HashSet<>();
            for (Module m : modules.getModules()) taken.add(norm(m.getName()));

            for (Feature feature : registry.b()) {
                String id = feature.featureId();
                if (id.equals("ui.main_menu") || id.contains("kill") || id.startsWith("daamky.") || id.startsWith("cosmetic.daamky_")) continue;
                try {
                    String name = text(en, "qjangle.feature." + id, pretty(id.substring(id.indexOf('.') + 1)));
                    String fixed = fixedName(id);
                    if (fixed != null) name = fixed;
                    else if (duplicate(taken, name, id)) name = name + " New";
                    while (modules.getByName(name).isPresent()) name = name + " New";
                    String desc = text(ru, "qjangle.feature." + id + ".desc", text(ru, "qjangle.feature." + id, name));
                    String english = text(en, "qjangle.feature." + id + ".desc", name);
                    modules.register(new QjangleModule(name, english, category(id), registry, config, id, en, ru));
                    Translations.DAAMKY.put("qjangle.feature." + id, name);
                } catch (Throwable t) {
                    System.err.println("[Daamky] module bridge failed for " + id + ": " + t);
                }
            }

            if (modules.getByName("Qjangle Settings").isEmpty()) {
                modules.register(new QjangleOpener());
            }

            // Not bridged as a module, but listed by the exiled screen: give it its own name.
            Translations.DAAMKY.put("qjangle.feature.combat.kill_effect", "KillEffect2");
            if (modules.getByName("GUI Blur").isEmpty()) {
                modules.register(new QjangleBlur(config));
            }
            if (modules.getByName("Copy Recovery Code").isEmpty()) {
                modules.register(new Action("Copy Recovery Code", "Copies your cosmetics recovery code", () ->
                        Minecraft.getInstance().keyboardHandler.setClipboard(daamky.ua.newyear.CosmeticSync.recoveryCode())));
                modules.register(new Action("Paste Recovery Code", "Restores cosmetics from the code in the clipboard", () ->
                        daamky.ua.newyear.CosmeticSync.importRecoveryCode(Minecraft.getInstance().keyboardHandler.getClipboard())));
            }
            exposeDaamky(registry, config, modules);

            // Daamky -> Daamky: reflect changes made in the Daamky screens.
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

    /** Daamky modules -> Daamky features, so the exiled ClickGUI lists them too. */
    private static void exposeDaamky(FeatureRegistry registry, ConfigManager config, ModuleManager modules) {
        Set<String> ids = new HashSet<>();
        for (Module module : new ArrayList<>(modules.getModules())) {
            if (module instanceof QjangleModule) continue;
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
        Translations.DAAMKY.put("qjangle.feature." + id, module.getName());
        Translations.DAAMKY.put("qjangle.feature." + id + ".desc", module.getDescription());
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
                var qjangle = config.a_method105(new SettingTypes.BooleanSetting(sid, b.getValue()));
                link(qjangle, setting, sid, russian(b.getName()), () -> qjangle.a_method80(b.getValue()), () -> b.setValue((Boolean) qjangle.a()));
                b.addListener((x, o, n) -> sync(() -> qjangle.a_method80(n)));
            } else if (setting instanceof NumberSetting num) {
                var qjangle = config.a_method105(new SettingTypes.FloatSetting(sid, (float) num.getMin(), (float) num.getMax(),
                        num.getValue().floatValue(), (float) num.getStep()));
                link(qjangle, setting, sid, russian(num.getName()), () -> qjangle.a_method80(num.getValue().floatValue()),
                        () -> num.setValue((double) (Float) qjangle.a()));
                num.addListener((x, o, n) -> sync(() -> qjangle.a_method80(n.floatValue())));
            } else if (setting instanceof ModeSetting mode) {
                var qjangle = config.a_method105(new SettingTypes.ListSetting(sid, mode.getModes(), mode.getValue()));
                link(qjangle, setting, sid, russian(mode.getName()), () -> qjangle.a_method80(mode.getValue()), () -> mode.setValue((String) qjangle.a()));
                mode.addListener((x, o, n) -> sync(() -> qjangle.a_method80(n)));
            } else if (setting instanceof ColorSetting color) {
                var qjangle = config.a_method105(new SettingTypes.ColorSetting(sid, color.getValue().getRGB()));
                link(qjangle, setting, sid, russian(color.getName()), () -> qjangle.a_method80(color.getValue().getRGB()),
                        () -> color.setValue(new Color((Integer) qjangle.a(), true)));
                color.addListener((x, o, n) -> sync(() -> qjangle.a_method80(n.getRGB())));
            } else if (setting instanceof StringSetting text) {
                var qjangle = config.a_method105(new SettingTypes.StringSetting(sid, text.getValue(), 256));
                link(qjangle, setting, sid, russian(text.getName()), () -> qjangle.a_method80(text.getValue()), () -> text.setValue((String) qjangle.a()));
                text.addListener((x, o, n) -> sync(() -> qjangle.a_method80(n)));
            } else if (setting instanceof ButtonSetting button) {
                var qjangle = config.a_method105(new SettingTypes.ActionSetting(sid, button::press));
                Translations.DAAMKY.put("qjangle.setting." + sid, button.getName());
                qjangle.a((BooleanSupplier) button::isVisible);
            } else if (setting instanceof MultiModeSetting multi) {
                int option = 0;
                for (String name : multi.getModes()) {
                    String oid = sid + "_" + (option++);
                    var qjangle = config.a_method105(new SettingTypes.BooleanSetting(oid, multi.isSelected(name)));
                    link(qjangle, setting, oid, russian(multi.getName()) + ": " + russian(name), () -> qjangle.a_method80(multi.isSelected(name)),
                            () -> multi.setSelected(name, (Boolean) qjangle.a()));
                    multi.addListener((x, o, n) -> sync(() -> qjangle.a_method80(multi.isSelected(name))));
                }
            }
        }
    }

    private static void link(uwukozhurok.daamky.config.Setting qjangle, daamky.ua.api.settings.Setting<?> source, String sid,
                             String label, Runnable push, Runnable pull) {
        Translations.DAAMKY.put("qjangle.setting." + sid, label);
        qjangle.a((BooleanSupplier) source::isVisible);
        sync(push);
        PULL.put(sid, pull);
    }

    private static final class KeybindSettingHolder {
        static void link(ConfigManager config, Module module, daamky.ua.api.settings.impl.BindSetting bind, String sid) {
            var qjangle = config.a_method105(new SettingTypes.KeybindSetting(sid));
            Translations.DAAMKY.put("qjangle.setting." + sid, "Клавиша");
            Runnable push = () -> {
                KeyBind key = module.getBind();
                qjangle.a_method80(key != null && key.getType() == InputType.KEYBOARD ? key.getCode() : -1);
            };
            sync(push);
            bind.addListener((x, o, n) -> sync(push));
            PULL.put(sid, () -> {
                int code = (Integer) qjangle.a();
                module.setBind(code < 0 ? KeyBind.NONE : KeyBind.keyboard(code));
            });
        }
    }

    /** One time: exiled draws the Daamky HUD, so its basic widgets start enabled. */
    private static void firstHudSetup(FeatureRegistry registry, ConfigManager config) {
        SettingTypes.BooleanSetting done = (SettingTypes.BooleanSetting) config.a_method105(
                new SettingTypes.BooleanSetting("system.daamky_hud_v1", false));
        if (!(Boolean) done.a()) {
            for (String id : new String[]{"hud.watermark", "hud.armor", "hud.effects", "hud.target"}) {
                if (registry.b(id) != null) registry.g(id, true);
            }
            done.a_method80(true);
        }
        // Existing installs also get the two repaired conditional widgets once.
        SettingTypes.BooleanSetting lists = (SettingTypes.BooleanSetting) config.a_method105(
                new SettingTypes.BooleanSetting("system.daamky_hud_lists_v2", false));
        if (!(Boolean) lists.a()) {
            for (String id : new String[]{"hud.binds", "hud.staff"}) {
                if (registry.b(id) != null) registry.g(id, true);
            }
            lists.a_method80(true);
        }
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
        try (InputStream in = QjangleBridge.class.getResourceAsStream("/assets/qjangle/lang/" + code + ".json")) {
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

    /** A button-like module: does one thing and switches itself off. */
    private static final class Action extends Module {
        private final Runnable run;

        Action(String name, String description, Runnable run) {
            super(name, description, ModuleCategory.MISC);
            this.run = run;
        }

        @Override
        public boolean shouldRestoreEnabledState() {
            return false;
        }

        @Override
        protected void onEnable() {
            Minecraft.getInstance().execute(() -> {
                setEnabled(false);
                run.run();
            });
        }
    }

    /** Blurred glass behind the Daamky interface: looks nicer, costs a lot of FPS. */
    private static final class QjangleBlur extends Module {
        private final SettingTypes.BooleanSetting saved;

        QjangleBlur(ConfigManager config) {
            super("GUI Blur", "Blurred glass behind the interface. Costs FPS.", ModuleCategory.MISC);
            saved = (SettingTypes.BooleanSetting) config.a_method105(new SettingTypes.BooleanSetting("system.daamky_blur", false));
            sync(() -> setEnabled((Boolean) saved.a()));
            uwukozhurok.daamky.blur.BlurPyramid.daamkyBlur = (Boolean) saved.a();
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
            uwukozhurok.daamky.blur.BlurPyramid.daamkyBlur = on;
            if (saved != null) saved.a_method80(on);
        }
    }

    /** Opens the Daamky screen (HUD layout editor and extra options) in any GUI style. */
    private static final class QjangleOpener extends Module {
        QjangleOpener() {
            super("Qjangle Settings", "Редактор HUD и дополнительные настройки", ModuleCategory.MISC);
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
                QjangleHooks.key.pressed("atelier");
            });
        }
    }

    private static final class QjangleModule extends Module {
        private final FeatureRegistry registry;
        private final String id;

        QjangleModule(String name, String desc, ModuleCategory category, FeatureRegistry registry, ConfigManager config,
                 String id, JsonObject en, JsonObject ru) {
            super(name, desc, category);
            this.registry = registry;
            this.id = id;

            List<uwukozhurok.daamky.config.Setting> own = new ArrayList<>();
            for (uwukozhurok.daamky.config.Setting s : config.a()) {
                if (s.ce.startsWith(id + ".") && !s.ce.equals(id + ".enabled") && !s.ce.equals(id + ".key")
                        && !uwukozhurok.daamky.system.ThemeFeature.isSecretSetting(s.ce)) own.add(s);
            }
            Map<String, Integer> names = new LinkedHashMap<>();
            for (uwukozhurok.daamky.config.Setting s : own) {
                String key = "qjangle.setting." + s.ce;
                String label = text(en, key, pretty(s.ce.substring(id.length() + 1)));
                int n = names.merge(label, 1, Integer::sum);
                if (n > 1) label = label + " " + n;
                add(s, label, text(ru, key, label), key, en);
            }

            PULL.put(id + ".enabled", () -> setEnabled(registry.l(id)));
            sync(() -> setEnabled(registry.l(id)));
        }

        private void add(uwukozhurok.daamky.config.Setting s, String label, String desc, String key, JsonObject en) {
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
