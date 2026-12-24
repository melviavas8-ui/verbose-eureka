package uwukozhurok.daamky.cosmetics;

import daamky.ua.newyear.CosmeticCatalog;
import daamky.ua.newyear.WardrobeStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.cosmetics.wardrobe.WardrobeScreen;
import uwukozhurok.daamky.text.Translations;

/**
 * Daamky's own cosmetics as extra rows of the wardrobe. The equipped items live in Daamky's
 * store (which is what the server sync sends and the renderer draws).
 * Generated from CosmeticCatalog: regenerate when the catalog changes.
 */
public final class DaamkyWardrobe {
    public enum Head {
        NONE,
        head_ice_tiara,
        head_jester_cap,
        head_propeller_beanie,
        head_nimb,
        head_leaf_hat,
        head_flower_frog_hat,
        head_bro9i_mask,
        head_penguin_hat,
        head_kishlak_hat,
        head_bear_hat,
        head_armadillo_hat,
        head_camel_hat,
        head_chicken_hat,
        head_flower_frog_mob_hat,
        head_sheep_hat,
        head_gentleman_tophat,
        head_cyber_visor,
        head_knight_helm,
        head_pirate_tricorne,
        head_ninja_hood,
        head_royal_crown,
        head_neon_headphones,
        head_oni_mask,
        head_wizard_hat,
        head_viking_helm,
        head_street_bucket_hat,
        head_samurai_kabuto,
        head_astro_helmet,
        head_kitty_headphones,
        head_bogatyr_shelom,
        head_pharaoh_nemes,
        head_steam_aviator,
        head_plague_beak,
        head_hoplite_corinthian,
        head_tuareg_tagelmust,
        head_racer_helmet,
        head_mecha_helm,
        head_diver_helmet,
        head_artist_beret,
        head_chef_toque,
        head_firefighter_helmet,
        head_pumpkin_lantern,
        head_frog_hat,
        head_mariachi_sombrero,
        head_seraph_halo,
        head_deerstalker,
        head_kitsune_mask,
        head_maharaja_turban,
        head_amanita_cap,
        head_graduation_cap;
    }

    public enum Cape {
        NONE,
        cape_frost,
        cape_aurora,
        cape_crystal_shards,
        cape_journey_scarf,
        cape_ermine,
        cape_pelisse,
        cape_jarl_fur,
        cape_wolf_pelt,
        cape_parade,
        cape_royal,
        cape_shadow,
        cape_dragon,
        cape_phoenix,
        cape_galaxy,
        cape_emerald,
        cape_knight,
        cape_vampire,
        cape_angel,
        cape_toxic,
        cape_neon,
        cape_pilgrim,
        cape_raven,
        cape_swallowtail,
        cape_wayfarer,
        cape_jinbaori,
        cape_war_banner,
        cape_cathedral,
        cape_lava,
        cape_sakura,
        cape_hologram,
        cape_nomad,
        cape_patchwork,
        cape_capelet,
        cape_ranger_hood,
        cape_tattered_wraith,
        cape_quetzal,
        cape_hero,
        cape_matador,
        cape_opera,
        cape_mino,
        cape_stained_glass,
        cape_waterfall,
        cape_ghillie,
        cape_lamellar,
        cape_bat,
        cape_kasaya,
        cape_origami,
        cape_jellyfish,
        cape_sail,
        cape_highwayman,
        cape_horo,
        cape_cloud;
    }

    public enum Back {
        NONE,
        back_ice_crystal_wings,
        back_lantern_yoke,
        back_balloon_bundle,
        back_pulse_wings,
        back_dark_wings,
        back_ghoul_wings,
        back_rocker_wings,
        back_wota_wings,
        back_easter_wings,
        back_flower_angel_wings,
        back_baby_dragon_wings,
        back_blue_dragon_wings,
        back_vulcano_wings,
        back_pulse_katana,
        back_frog_backpack,
        back_flower_backpack_5,
        back_flower_backpack_6,
        back_flower_backpack_7,
        back_flower_backpack_8,
        back_flower_backpack_4,
        back_flower_backpack_9,
        back_flower_backpack_3,
        back_flower_backpack_2,
        back_flower_backpack_1,
        back_jetpack_comet,
        back_gentleman_umbrella,
        back_cyber_pack,
        back_knight_shield,
        back_pirate_parrot,
        back_ninja_blades,
        back_angel_wings,
        back_dragon_wings,
        back_explorer_pack,
        back_hunter_quiver,
        watch_rolex_submariner,
        watch_rolex_hulk,
        watch_rolex_gmt_pepsi,
        watch_rolex_daytona,
        watch_rolex_day_date,
        watch_rolex_datejust,
        watch_patek_nautilus,
        watch_patek_aquanaut,
        watch_patek_calatrava,
        watch_ap_royal_oak,
        watch_ap_offshore,
        watch_richard_mille,
        watch_piaget_polo,
        watch_cartier_santos,
        watch_hublot_big_bang,
        neck_gold_cuban,
        neck_diamond_drop,
        neck_ruby_heart,
        neck_pearl_choker,
        neck_cross_silver,
        neck_emerald_lux,
        neck_fang_tribal,
        neck_amethyst,
        neck_dog_tags,
        neck_sapphire_double,
        neck_gold_coin,
        neck_neon_pulse,
        neck_obsidian_shard,
        neck_choker_velvet,
        neck_infinity_gold,
        pol_putin,
        pol_zelensky,
        pol_trump,
        pol_obama,
        pol_lukashenko,
        pol_medvedev,
        pol_zhirinovsky,
        pol_kadyrov,
        pol_nazarbayev,
        pol_tokayev,
        pol_lavrov,
        back_guitar_gigbag,
        back_fairy_wings,
        back_mech_tentacles,
        watch_omega_speedmaster,
        watch_casio_gshock,
        watch_apple_ultra,
        watch_tag_monaco,
        watch_breitling_navitimer,
        watch_jacob_astronomia,
        watch_jacob_godfather,
        watch_tennis_bracelet,
        watch_tennis_emerald,
        watch_tennis_sapphire,
        watch_tennis_ruby,
        watch_tennis_rainbow,
        watch_tennis_double,
        watch_tennis_black,
        neck_iced_cuban,
        neck_rosary,
        neck_name_plate,
        neck_usekh,
        neck_magatama,
        neck_locket,
        neck_claw_chain,
        neck_pearl_bow,
        back_steam_boiler,
        back_plague_satchel,
        back_hoplite_aspis,
        back_mecha_thrusters,
        back_diver_tanks,
        back_sashimono_banner,
        back_coffin,
        back_holo_halo,
        back_sapling_pot,
        back_scroll_case,
        back_void_tendrils,
        back_boombox,
        back_monarch_wings,
        back_teddy_backpack,
        back_turtle_shell,
        back_skateboard,
        back_surfboard,
        back_greatsword_sheath,
        back_clockwork_key,
        back_phoenix_wings,
        back_flower_basket,
        item_gapple_inferno,
        item_gapple_frost,
        item_gapple_void,
        item_gapple_crown,
        item_gapple_emerald,
        item_gapple_amethyst,
        item_gapple_storm,
        item_gapple_abyss,
        item_gapple_sakura,
        item_gapple_neon,
        item_gapple_cogwork,
        item_gapple_bone,
        item_gapple_blood,
        item_gapple_sun,
        item_gapple_moon,
        item_gapple_nether,
        item_gapple_ender,
        item_gapple_candy,
        item_gapple_toxin,
        item_gapple_jungle,
        item_gapple_pharaoh,
        item_gapple_rune,
        item_gapple_galaxy,
        item_gapple_obsidian,
        item_gapple_prismarine,
        item_gapple_dragon,
        item_gapple_angel,
        item_gapple_demon,
        item_gapple_ruby,
        item_gapple_sapphire,
        item_gapple_copper,
        item_gapple_glitch,
        item_gapple_rainbow,
        item_egapple_inferno,
        item_egapple_frost,
        item_egapple_void,
        item_egapple_crown,
        item_egapple_emerald,
        item_egapple_amethyst,
        item_egapple_storm,
        item_egapple_abyss,
        item_egapple_sakura,
        item_egapple_neon,
        item_egapple_cogwork,
        item_egapple_bone,
        item_egapple_blood,
        item_egapple_sun,
        item_egapple_moon,
        item_egapple_nether,
        item_egapple_ender,
        item_egapple_candy,
        item_egapple_toxin,
        item_egapple_jungle,
        item_egapple_pharaoh,
        item_egapple_rune,
        item_egapple_galaxy,
        item_egapple_obsidian,
        item_egapple_prismarine,
        item_egapple_dragon,
        item_egapple_angel,
        item_egapple_demon,
        item_egapple_ruby,
        item_egapple_sapphire,
        item_egapple_copper,
        item_egapple_glitch,
        item_egapple_rainbow,
        item_totem_inferno,
        item_totem_frost,
        item_totem_void,
        item_totem_crown,
        item_totem_emerald,
        item_totem_amethyst,
        item_totem_storm,
        item_totem_abyss,
        item_totem_sakura,
        item_totem_neon,
        item_totem_cogwork,
        item_totem_bone,
        item_totem_blood,
        item_totem_sun,
        item_totem_moon,
        item_totem_nether,
        item_totem_ender,
        item_totem_candy,
        item_totem_toxin,
        item_totem_jungle,
        item_totem_pharaoh,
        item_totem_rune,
        item_totem_galaxy,
        item_totem_obsidian,
        item_totem_prismarine,
        item_totem_dragon,
        item_totem_angel,
        item_totem_demon,
        item_totem_ruby,
        item_totem_sapphire,
        item_totem_copper,
        item_totem_glitch,
        item_totem_rainbow,
        item_anchor_inferno,
        item_anchor_frost,
        item_anchor_void,
        item_anchor_crown,
        item_anchor_emerald,
        item_anchor_amethyst,
        item_anchor_storm,
        item_anchor_abyss,
        item_anchor_sakura,
        item_anchor_neon,
        item_anchor_cogwork,
        item_anchor_bone,
        item_anchor_blood,
        item_anchor_sun,
        item_anchor_moon,
        item_anchor_nether,
        item_anchor_ender,
        item_anchor_candy,
        item_anchor_toxin,
        item_anchor_jungle,
        item_anchor_pharaoh,
        item_anchor_rune,
        item_anchor_galaxy,
        item_anchor_obsidian,
        item_anchor_prismarine,
        item_anchor_dragon,
        item_anchor_angel,
        item_anchor_demon,
        item_anchor_ruby,
        item_anchor_sapphire,
        item_anchor_copper,
        item_anchor_glitch,
        item_anchor_rainbow,
        item_crystal_inferno,
        item_crystal_frost,
        item_crystal_void,
        item_crystal_crown,
        item_crystal_emerald,
        item_crystal_amethyst,
        item_crystal_storm,
        item_crystal_abyss,
        item_crystal_sakura,
        item_crystal_neon,
        item_crystal_cogwork,
        item_crystal_bone,
        item_crystal_blood,
        item_crystal_sun,
        item_crystal_moon,
        item_crystal_nether,
        item_crystal_ender,
        item_crystal_candy,
        item_crystal_toxin,
        item_crystal_jungle,
        item_crystal_pharaoh,
        item_crystal_rune,
        item_crystal_galaxy,
        item_crystal_obsidian,
        item_crystal_prismarine,
        item_crystal_dragon,
        item_crystal_angel,
        item_crystal_demon,
        item_crystal_ruby,
        item_crystal_sapphire,
        item_crystal_copper,
        item_crystal_glitch,
        item_crystal_rainbow,
        item_totem_putin;
    }

    public enum Pet {
        NONE,
        pet_penguin,
        pet_yeti_cub,
        pet_star_bunny,
        pet_pulse_4,
        pet_pulse_3,
        pet_pulse_2,
        pet_pulse_1,
        pet_cake,
        pet_flower_bee,
        pet_duck,
        pet_flower_namaz,
        pet_radish,
        pet_flower_demon,
        pet_flower_angel,
        pet_ember_fox,
        pet_mini_dragon,
        pet_firefly_spirit,
        pet_robot_ball,
        pet_ghost_cat,
        pet_crystal_turtle,
        pet_cloud_sheep,
        pet_mushroom_buddy,
        pet_mech_owl,
        pet_slime,
        pet_shadow_raven,
        pet_sea_octopus,
        pet_golem_pup,
        pet_pumpkin_lantern,
        pet_teddy_bear,
        pet_axolotl,
        pet_red_panda,
        pet_corgi,
        pet_capybara,
        pet_baby_phoenix,
        pet_jellyfish,
        pet_bumble_bee,
        pet_hedgehog,
        pet_frog_prince,
        pet_koi_spirit,
        pet_dino_hatchling,
        pet_panda_cub,
        pet_ufo_drone;
    }

    public enum Body {
        NONE,
        body_winter_parka,
        body_puffer_vest,
        body_gentleman_tailcoat,
        body_cyber_jacket,
        body_knight_armor,
        body_pirate_coat,
        body_ninja_garb,
        body_bomber_jacket,
        body_tactical_vest,
        body_arcane_robe,
        body_varsity_hoodie,
        body_biker_jacket,
        body_sakura_kimono,
        body_detective_trench,
        body_bogatyr_kolchuga,
        body_pharaoh_usekh,
        body_steam_greatcoat,
        body_plague_coat,
        body_hoplite_cuirass,
        body_tuareg_robe,
        body_racer_suit,
        body_mecha_chest,
        body_diver_suit,
        body_hawaiian_shirt,
        body_bard_doublet,
        body_yellow_raincoat,
        body_lab_coat;
    }

    public enum Legs {
        NONE,
        legs_frost_greaves,
        legs_gentleman_trousers,
        legs_cyber_pants,
        legs_knight_greaves,
        legs_pirate_boots,
        legs_ninja_tabi,
        legs_cargo_pants,
        legs_ripped_jeans,
        legs_cowboy_chaps,
        legs_moon_boots,
        legs_track_pants,
        legs_samurai_hakama,
        legs_skater_shorts,
        legs_highland_kilt,
        legs_bogatyr_sapogi,
        legs_pharaoh_shendyt,
        legs_steam_boots,
        legs_plague_boots,
        legs_hoplite_greaves,
        legs_tuareg_sirwal,
        legs_racer_boots,
        legs_mecha_legs,
        legs_diver_boots,
        legs_muay_thai,
        legs_goth_platforms,
        legs_ballet_tutu,
        legs_rocket_boots,
        legs_roller_skates;
    }

    public enum Weapon {
        NONE,
        weapon_wanderer_katana,
        weapon_knight_longsword,
        weapon_cyber_blade,
        weapon_pirate_cutlass,
        weapon_frost_brand,
        weapon_viking_axe,
        weapon_berserker_axe,
        weapon_gear_axe,
        weapon_elven_hatchet,
        weapon_magma_axe,
        weapon_elven_longbow,
        weapon_hunter_recurve,
        weapon_crystal_bow,
        weapon_dragon_bow,
        weapon_cyber_bow,
        weapon_paladin_hammer,
        weapon_morning_star,
        weapon_crystal_scepter,
        weapon_skull_mace,
        weapon_storm_maul,
        weapon_tidal_trident,
        weapon_dragon_lance,
        weapon_phoenix_spear,
        weapon_knight_halberd,
        weapon_cyber_pike,
        weapon_crossguard_saber,
        weapon_obsidian_greatsword,
        weapon_sakura_wakizashi,
        weapon_labrys,
        weapon_glacier_axe,
        weapon_chainsaw_axe,
        weapon_bone_bow,
        weapon_solar_bow,
        weapon_compound_bow,
        weapon_meteor_flail,
        weapon_rune_warhammer,
        weapon_jester_mace,
        weapon_naginata,
        weapon_lightning_javelin,
        weapon_bamboo_spear,
        weapon_gladius,
        weapon_zweihander,
        weapon_sultan_scimitar,
        weapon_musketeer_rapier,
        weapon_highland_claymore,
        weapon_khopesh,
        weapon_flamberge,
        weapon_void_runeblade,
        weapon_buster_sword,
        weapon_leaf_blade,
        weapon_bone_sword,
        weapon_jade_dao,
        weapon_holy_avenger,
        weapon_prism_sword,
        weapon_shotel,
        weapon_gunblade,
        weapon_candy_cane_sword,
        weapon_coral_blade,
        weapon_thunder_nodachi,
        weapon_bokken,
        weapon_serpent_kris,
        weapon_moonlight_greatsword,
        weapon_bloodthirster,
        weapon_pixel_sword,
        weapon_clockwork_blade,
        weapon_yumi,
        weapon_mongol_bow,
        weapon_yew_longbow,
        weapon_vine_bow,
        weapon_shadow_bow,
        weapon_storm_bow,
        weapon_cupid_bow,
        weapon_tidal_bow,
        weapon_ember_bow,
        weapon_scythian_bow,
        weapon_steampunk_bow,
        weapon_void_bow,
        weapon_moon_bow,
        weapon_bamboo_bow,
        weapon_antler_bow,
        weapon_serpent_bow,
        weapon_rainbow_bow,
        weapon_royal_bow,
        weapon_spider_bow,
        weapon_sakura_bow,
        weapon_demon_bow,
        weapon_constellation_bow,
        weapon_wind_bow,
        weapon_obsidian_bow,
        weapon_harp_bow,
        weapon_shestoper,
        weapon_hetman_bulava,
        weapon_kanabo,
        weapon_macuahuitl,
        weapon_caveman_club,
        weapon_judge_gavel,
        weapon_sledgehammer,
        weapon_forge_hammer,
        weapon_holy_censer,
        weapon_solar_mace,
        weapon_lollipop_mace,
        weapon_anchor_mace,
        weapon_bell_mace,
        weapon_geode_mace,
        weapon_gravity_hammer,
        weapon_triple_flail,
        weapon_tiki_club,
        weapon_void_scepter,
        weapon_dragon_skull_maul,
        weapon_bone_club,
        weapon_royal_scepter,
        weapon_urchin_mace,
        weapon_clock_hammer,
        weapon_mushroom_mace,
        weapon_brazier_mace,
        weapon_tomahawk,
        weapon_executioner_axe,
        weapon_fire_axe,
        weapon_dwarven_axe,
        weapon_crescent_axe,
        weapon_bardiche,
        weapon_butcher_cleaver,
        weapon_shark_tooth_axe,
        weapon_stone_axe,
        weapon_stormbreaker,
        weapon_lumberjack_axe,
        weapon_jade_dragon_axe,
        weapon_amethyst_axe,
        weapon_soul_reaver,
        weapon_epsilon_axe,
        weapon_plasma_axe,
        weapon_guitar_axe,
        weapon_sunforge_axe,
        weapon_bat_wing_axe,
        weapon_celtic_axe,
        weapon_root_axe,
        weapon_pumpkin_axe,
        weapon_masakari,
        weapon_rift_axe,
        weapon_ice_axe,
        weapon_dory,
        weapon_assegai,
        weapon_guandao,
        weapon_glaive,
        weapon_partisan,
        weapon_hades_bident,
        weapon_war_scythe,
        weapon_jumonji_yari,
        weapon_harpoon,
        weapon_pitchfork,
        weapon_gungnir,
        weapon_holy_lance,
        weapon_glacier_spike,
        weapon_plasma_lance,
        weapon_bone_spear,
        weapon_serpent_spear,
        weapon_lotus_spear,
        weapon_feather_spear,
        weapon_void_spear,
        weapon_banner_spear,
        weapon_demon_trident,
        weapon_moon_halberd,
        weapon_lantern_spear,
        weapon_crystal_spire,
        weapon_drill_lance,
        weapon_xbow_inferno,
        weapon_xbow_frost,
        weapon_xbow_void,
        weapon_xbow_crown,
        weapon_xbow_emerald,
        weapon_xbow_amethyst,
        weapon_xbow_storm,
        weapon_xbow_abyss,
        weapon_xbow_sakura,
        weapon_xbow_neon,
        weapon_xbow_cogwork,
        weapon_xbow_bone,
        weapon_xbow_blood,
        weapon_xbow_sun,
        weapon_xbow_moon,
        weapon_xbow_nether,
        weapon_xbow_ender,
        weapon_xbow_candy,
        weapon_xbow_toxin,
        weapon_xbow_jungle,
        weapon_xbow_pharaoh,
        weapon_xbow_rune,
        weapon_xbow_galaxy,
        weapon_xbow_obsidian,
        weapon_xbow_prismarine,
        weapon_xbow_dragon,
        weapon_xbow_angel,
        weapon_xbow_demon,
        weapon_xbow_ruby,
        weapon_xbow_sapphire,
        weapon_xbow_copper,
        weapon_xbow_glitch,
        weapon_xbow_rainbow;
    }

    public enum Character {
        NONE,
        char_samurai_wanderer,
        char_magical_girl,
        char_space_hunter,
        char_necromancer,
        char_cyber_ninja,
        char_pirate_captain,
        char_paladin,
        char_vampire_aristocrat,
        char_steampunk_mechanic,
        char_forest_elf,
        char_demon_berserker,
        char_elemental_lord,
        char_suit_agent,
        char_rock_star,
        char_mech_pilot,
        char_ice_witch,
        char_desert_nomad,
        char_deep_sea_diver,
        char_plague_doctor,
        char_astronaut,
        char_gladiator,
        char_druid,
        char_clockwork_android,
        char_abyss_knight,
        char_shaolin_monk,
        char_cowboy_gunslinger,
        char_viking_jarl,
        char_egyptian_pharaoh,
        char_arctic_explorer,
        char_mad_scientist,
        char_jester_harlequin,
        char_netrunner,
        char_templar_crusader,
        char_jaguar_warrior,
        char_ghost_bride,
        char_lava_golem,
        char_beekeeper,
        char_fallen_angel,
        char_idol_singer,
        char_firefighter;
    }

    private record Slot(String catalog, String key, String ru, Class<? extends Enum<?>> type, Enum<?> none) {
    }

    private static final Slot[] SLOTS = {
        new Slot("HEAD", "head", "Голова", Head.class, Head.NONE),
        new Slot("CAPE", "cape", "Плащ", Cape.class, Cape.NONE),
        new Slot("BACK", "back", "Спина", Back.class, Back.NONE),
        new Slot("PET", "pet", "Питомец", Pet.class, Pet.NONE),
        new Slot("BODY", "body", "Куртка", Body.class, Body.NONE),
        new Slot("LEGS", "legs", "Ноги", Legs.class, Legs.NONE),
        new Slot("WEAPON", "weapon", "Оружие", Weapon.class, Weapon.NONE),
        new Slot("CHARACTER", "character", "Персонаж", Character.class, Character.NONE)
    };
    private static final SettingTypes.EnumSetting[] LOOKS = new SettingTypes.EnumSetting[SLOTS.length];
    private static FeatureRegistry registry;

    private DaamkyWardrobe() {
    }

    private static final class Row extends Feature {
        Row(FeatureDescriptor descriptor) {
            super(descriptor);
        }
    }

    public static void install(FeatureRegistry featureRegistry, ConfigManager config) {
        names0();
        names1();
        names2();
        names3();
        names4();
        for (int i = 0; i < SLOTS.length; i++) {
            Slot slot = SLOTS[i];
            String id = "cosmetic.daamky_" + slot.key();
            Translations.DAAMKY.put("qjangle.wardrobe.slot.daamky_" + slot.key(), slot.ru());
            Translations.DAAMKY.put("qjangle.feature." + id, "Daamky " + slot.key());
            featureRegistry.a(new Row(FeatureDescriptor.b(id).a(FeatureCategory.COSMETICS).a("dot").a(0, 0).b(false)
                    .c(slot.key()).a(true).a()));
            LOOKS[i] = (SettingTypes.EnumSetting) config.a_method105(
                    new SettingTypes.EnumSetting(id + ".style", slot.type(), slot.none()));

            // the store is the truth at start-up
            String worn = WardrobeStore.equipped(CosmeticCatalog.Slot.valueOf(slot.catalog()));
            Enum<?> value = slot.none();
            for (Enum<?> option : slot.type().getEnumConstants()) {
                if (option.name().equals(worn)) value = option;
            }
            LOOKS[i].a_method80(value);
            featureRegistry.g(id, true);
        }
        registry = featureRegistry;
    }

    /** Every client tick: what the wardrobe shows is what is worn. */
    public static void mirror() {
        if (registry == null) return;
        for (int i = 0; i < SLOTS.length; i++) {
            Object value = LOOKS[i].a();
            String id = value instanceof Enum<?> e && !e.name().equals("NONE")
                    && registry.l("cosmetic.daamky_" + SLOTS[i].key()) ? e.name() : null;
            WardrobeStore.set(CosmeticCatalog.Slot.valueOf(SLOTS[i].catalog()), id);
        }
    }

    /** The one wardrobe for every GUI style. */
    public static void open(Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            mc.setScreen(new WardrobeScreen(parent));
        }
    }

    private static void names0() {
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_winter_parka", "Красная парка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_puffer_vest", "Зимний жилет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_penguin", "Пингвин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_yeti_cub", "Детёныш йети");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_star_bunny", "Звёздный зайчик");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_frost", "Морозный плащ");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_aurora", "Полярное сияние");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_crystal_shards", "Плащ из кристалов");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_journey_scarf", "Шарф-плащ «Путь»");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_ermine", "Горностаевая мантия");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_pelisse", "Парадная шинель");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_jarl_fur", "Меховой плащ ярла");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_wolf_pelt", "Волчья шкура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_parade", "Парадный плащ");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_ice_tiara", "Ледяная тиаро");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_jester_cap", "Колпак шута");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_propeller_beanie", "Шапка с пропеллером");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_ice_crystal_wings", "Кристальные крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_lantern_yoke", "Коромысло с фонарями");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_balloon_bundle", "Связка шаров");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_frost_greaves", "Морозные поножи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_pulse_wings", "Крылья импульса");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_dark_wings", "Тёмные крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_ghoul_wings", "Крылья гуля");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_rocker_wings", "Крылья рокера");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_wota_wings", "Крылья Wota");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_easter_wings", "Пасхальные крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_angel_wings", "Крылья ангела");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_baby_dragon_wings", "Крылья маленького дракона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_blue_dragon_wings", "Синие крылья дракона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_vulcano_wings", "Вулканические крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_pulse_katana", "Катана за спиной");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_frog_backpack", "Рюкзак-лягушка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_5", "Рюкзак 5");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_6", "Рюкзак 6");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_7", "Рюкзак 7");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_8", "Рюкзак 8");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_4", "Рюкзак 4");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_9", "Рюкзак 9");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_3", "Рюкзак 3");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_2", "Рюкзак 2");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_backpack_1", "Рюкзак 1");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_pulse_4", "Питомец: Импульс 4");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_pulse_3", "Питомец: Импульс 3");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_pulse_2", "Питомец: Импульс 2");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_pulse_1", "Питомец: Импульс 1");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_cake", "Питомец: Тортик");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_flower_bee", "Питомец: Пчёлка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_duck", "Питомец: Уточка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_flower_namaz", "Питомец: Намазлык");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_radish", "Питомец: Редиска");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_flower_demon", "Питомец: Демонёнок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_flower_angel", "Питомец: Ангелочек");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_nimb", "Нимб");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_leaf_hat", "Шляпа из листьев");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_flower_frog_hat", "Шапка-лягушка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_bro9i_mask", "Маска bro9i");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_penguin_hat", "Шапка-пингвин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_kishlak_hat", "Тюбетейка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_bear_hat", "Шапка-медведь");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_armadillo_hat", "Шапка-броненосец");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_camel_hat", "Шапка-верблюд");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_chicken_hat", "Шапка-курица");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_flower_frog_mob_hat", "Шапка-жаба");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_sheep_hat", "Шапка-овечка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_ember_fox", "Питомец: Изумрудный лис");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_jetpack_comet", "Аксессуар на спину: Реактивный ранец комета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_samurai_wanderer", "Персонаж: Самурай странник");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_wanderer_katana", "Оружие: Странник катана");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_mini_dragon", "Питомец: Маленький дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_firefly_spirit", "Питомец: Светлячок дух");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_robot_ball", "Питомец: Робот шар");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_ghost_cat", "Питомец: Призрачный кот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_crystal_turtle", "Питомец: Кристальный черепаха");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_cloud_sheep", "Питомец: Облачный баран");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_mushroom_buddy", "Питомец: Грибной дружок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_mech_owl", "Питомец: Механическая сова");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_slime", "Питомец: Слизень");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_shadow_raven", "Питомец: Теневой ворон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_sea_octopus", "Питомец: Морской осьминог");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_golem_pup", "Питомец: Голем щенок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_pumpkin_lantern", "Питомец: Тыквенный фонарь");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_teddy_bear", "Питомец: Плюшевый медведь");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_gentleman_tophat", "Головной убор: Джентльмен цилиндр");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_gentleman_tailcoat", "Куртка: Джентльмен фрак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_gentleman_trousers", "Штаны: Джентльмен брюки");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_gentleman_umbrella", "Аксессуар на спину: Джентльмен зонт");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_cyber_visor", "Головной убор: Кибер визор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_cyber_jacket", "Куртка: Кибер куртка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_cyber_pants", "Штаны: Кибер штаны");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_cyber_pack", "Аксессуар на спину: Кибер рюкзак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_knight_helm", "Головной убор: Рыцарский шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_knight_armor", "Куртка: Рыцарский броня");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_knight_greaves", "Штаны: Рыцарский поножи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_knight_shield", "Аксессуар на спину: Рыцарский щит");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_pirate_tricorne", "Головной убор: Пиратский треуголка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_pirate_coat", "Куртка: Пиратский пальто");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_pirate_boots", "Штаны: Пиратский сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_pirate_parrot", "Аксессуар на спину: Пиратский попугай");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_ninja_hood", "Головной убор: Ниндзя капюшон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_ninja_garb", "Куртка: Ниндзя одеяние");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_ninja_tabi", "Штаны: Ниндзя таби");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_ninja_blades", "Аксессуар на спину: Ниндзя клинки");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_royal_crown", "Головной убор: Королевский корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_neon_headphones", "Головной убор: Неоновый наушники");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_oni_mask", "Головной убор: Они маска");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_wizard_hat", "Головной убор: Волшебник шляпа");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_viking_helm", "Головной убор: Викинг шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_bomber_jacket", "Куртка: Бомбер куртка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_tactical_vest", "Куртка: Тактический жилет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_arcane_robe", "Куртка: Тайная мантия");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_varsity_hoodie", "Куртка: Варсити худи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_cargo_pants", "Штаны: Карго штаны");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_ripped_jeans", "Штаны: Рваные джинсы");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_cowboy_chaps", "Штаны: Ковбойский чапы");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_moon_boots", "Штаны: Лунный сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_angel_wings", "Аксессуар на спину: Ангельские крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_dragon_wings", "Аксессуар на спину: Дракон крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_explorer_pack", "Аксессуар на спину: Исследовательский рюкзак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_hunter_quiver", "Аксессуар на спину: Охотничий колчан");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_magical_girl", "Персонаж: Волшебная девочка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_space_hunter", "Персонаж: Космический охотничий");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_necromancer", "Персонаж: Некромант");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_cyber_ninja", "Персонаж: Кибер ниндзя");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_pirate_captain", "Персонаж: Пиратский каптаин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_paladin", "Персонаж: Паладин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_vampire_aristocrat", "Персонаж: Вампир аристократ");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_steampunk_mechanic", "Персонаж: Стеампунк мекханик");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_forest_elf", "Персонаж: Лесной эльф");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_demon_berserker", "Персонаж: Демонический берсеркер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_elemental_lord", "Персонаж: Элементальный повелитель");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_suit_agent", "Персонаж: Костюм агент");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_rock_star", "Персонаж: Рокк звёздный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_mech_pilot", "Персонаж: Механическая пилот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_ice_witch", "Персонаж: Ледяной ведьма");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_desert_nomad", "Персонаж: Пустынный номад");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_deep_sea_diver", "Персонаж: Дееп морской дивер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_plague_doctor", "Персонаж: Чумной доктор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_astronaut", "Персонаж: Астронаут");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_gladiator", "Персонаж: Гладиатор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_druid", "Персонаж: Друид");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_clockwork_android", "Персонаж: Клоккворк андроид");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_abyss_knight", "Персонаж: Бездна рыцарский");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_shaolin_monk", "Персонаж: Схаолин монах");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_knight_longsword", "Оружие: Рыцарский лонгсворд");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_cyber_blade", "Оружие: Кибер клинок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_pirate_cutlass", "Оружие: Пиратский кутласс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_frost_brand", "Оружие: Морозный бранд");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_viking_axe", "Оружие: Викинг топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_berserker_axe", "Оружие: Берсеркер топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_gear_axe", "Оружие: Геар топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_elven_hatchet", "Оружие: Елвен хаткхет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_magma_axe", "Оружие: Магма топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_elven_longbow", "Оружие: Елвен лонгбов");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_hunter_recurve", "Оружие: Охотничий рекурве");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_crystal_bow", "Оружие: Кристальный лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_dragon_bow", "Оружие: Дракон лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_cyber_bow", "Оружие: Кибер лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_paladin_hammer", "Оружие: Паладин молот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_morning_star", "Оружие: Морнинг звёздный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_crystal_scepter", "Оружие: Кристальный скептер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_skull_mace", "Оружие: Скулл булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_storm_maul", "Оружие: Шторм молот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_tidal_trident", "Оружие: Тидал трезубец");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_dragon_lance", "Оружие: Дракон копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_phoenix_spear", "Оружие: Феникс копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_knight_halberd", "Оружие: Рыцарский алебарда");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_cyber_pike", "Оружие: Кибер пике");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_royal", "Плащ: Королевский");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_shadow", "Плащ: Теневой");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_dragon", "Плащ: Дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_phoenix", "Плащ: Феникс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_galaxy", "Плащ: Галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_emerald", "Плащ: Изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_knight", "Плащ: Рыцарский");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_vampire", "Плащ: Вампир");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_angel", "Плащ: Ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_toxic", "Плащ: Токсик");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_neon", "Плащ: Неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_rolex_submariner", "Часы: Ролекс субмаринер");
    }

    private static void names1() {
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_rolex_hulk", "Часы: Ролекс халк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_rolex_gmt_pepsi", "Часы: Ролекс гмт пепси");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_rolex_daytona", "Часы: Ролекс даитона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_rolex_day_date", "Часы: Ролекс даи дате");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_rolex_datejust", "Часы: Ролекс датеджуст");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_patek_nautilus", "Часы: Патек наутилус");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_patek_aquanaut", "Часы: Патек акуанаут");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_patek_calatrava", "Часы: Патек калатрава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_ap_royal_oak", "Часы: Ап королевский оак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_ap_offshore", "Часы: Ап оффсхоре");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_richard_mille", "Часы: Рикхард милле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_piaget_polo", "Часы: Пиагет поло");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_cartier_santos", "Часы: Картиер сантос");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_hublot_big_bang", "Часы: Хублот биг банг");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_gold_cuban", "Ожерелье: Золотой кубан");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_diamond_drop", "Ожерелье: Алмазный дроп");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_ruby_heart", "Ожерелье: Рубиновый хеарт");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_pearl_choker", "Ожерелье: Жемчужное колье");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_cross_silver", "Ожерелье: Кросс серебряный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_emerald_lux", "Ожерелье: Изумрудный лукс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_fang_tribal", "Ожерелье: Фанг трибал");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_amethyst", "Ожерелье: Аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_dog_tags", "Ожерелье: Дог тагс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_sapphire_double", "Ожерелье: Сапфировый доубле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_gold_coin", "Ожерелье: Золотой монета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_neon_pulse", "Ожерелье: Неоновый пулсе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_obsidian_shard", "Ожерелье: Обсидиановый осколок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_choker_velvet", "Ожерелье: Колье велвет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_infinity_gold", "Ожерелье: Инфинити золотой");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_putin", "Политик: Путин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_zelensky", "Политик: Зеленский");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_trump", "Политик: Трамп");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_obama", "Политик: Обама");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_lukashenko", "Политик: Лукасхенко");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_medvedev", "Политик: Медведев");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_zhirinovsky", "Политик: Жириновский");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_kadyrov", "Политик: Кадыров");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_nazarbayev", "Политик: Назарбаиев");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_tokayev", "Политик: Токаиев");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.pol_lavrov", "Политик: Лавров");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_axolotl", "Питомец: Аксолотл");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_red_panda", "Питомец: Красный панда");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_corgi", "Питомец: Корги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_capybara", "Питомец: Капибара");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_baby_phoenix", "Питомец: Баби феникс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_jellyfish", "Питомец: Джеллифисх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_bumble_bee", "Питомец: Бумбле бее");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_hedgehog", "Питомец: Хедгехог");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_frog_prince", "Питомец: Фрог принц");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_koi_spirit", "Питомец: Кои дух");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_dino_hatchling", "Питомец: Дино хаткхлинг");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_panda_cub", "Питомец: Панда куб");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_pet.style.pet_ufo_drone", "Питомец: Уфо дроне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_street_bucket_hat", "Головной убор: Стреет буккет шляпа");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_samurai_kabuto", "Головной убор: Самурай кабуто");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_astro_helmet", "Головной убор: Астро шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_kitty_headphones", "Головной убор: Китти наушники");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_biker_jacket", "Куртка: Бикер куртка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_sakura_kimono", "Куртка: Сакура кимоно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_detective_trench", "Куртка: Детектив тренкх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_track_pants", "Штаны: Тракк штаны");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_samurai_hakama", "Штаны: Самурай хакама");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_skater_shorts", "Штаны: Скатер шорты");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_highland_kilt", "Штаны: Хигхланд килт");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_guitar_gigbag", "Аксессуар на спину: Гуитар гигбаг");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_fairy_wings", "Аксессуар на спину: Сказочные крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_mech_tentacles", "Аксессуар на спину: Механическая тентаклес");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_pilgrim", "Плащ: Пилгрим");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_raven", "Плащ: Ворон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_swallowtail", "Плащ: Свалловтаил");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_wayfarer", "Плащ: Ваифарер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_jinbaori", "Плащ: Джинбаори");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_war_banner", "Плащ: Вар баннер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_cathedral", "Плащ: Катхедрал");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_lava", "Плащ: Лава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_sakura", "Плащ: Сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_hologram", "Плащ: Холограм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_nomad", "Плащ: Номад");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_patchwork", "Плащ: Паткхворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_omega_speedmaster", "Часы: Омега спидмастер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_casio_gshock", "Часы: Касио гсхокк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_apple_ultra", "Часы: Яблоко ултра");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tag_monaco", "Часы: Таг монако");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_breitling_navitimer", "Часы: Бреитлинг навитимер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_jacob_astronomia", "Часы: Джакоб астрономиа");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_jacob_godfather", "Часы: Джакоб годфатхер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_bracelet", "Часы: Теннис браслет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_emerald", "Часы: Теннис изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_sapphire", "Часы: Теннис сапфировый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_ruby", "Часы: Теннис рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_rainbow", "Часы: Теннис радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_double", "Часы: Теннис доубле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.watch_tennis_black", "Часы: Теннис чёрный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_iced_cuban", "Ожерелье: Икед кубан");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_rosary", "Ожерелье: Росари");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_name_plate", "Ожерелье: Наме плате");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_usekh", "Ожерелье: Усекх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_magatama", "Ожерелье: Магатама");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_locket", "Ожерелье: Локкет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_claw_chain", "Ожерелье: Клав цепочка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.neck_pearl_bow", "Ожерелье: Жемчужное лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_cowboy_gunslinger", "Персонаж: Ковбойский гунслингер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_viking_jarl", "Персонаж: Викинг ярл");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_egyptian_pharaoh", "Персонаж: Египтиан пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_arctic_explorer", "Персонаж: Арктический исследовательский");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_mad_scientist", "Персонаж: Мад скиентист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_jester_harlequin", "Персонаж: Шут харлекуин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_netrunner", "Персонаж: Нетруннер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_templar_crusader", "Персонаж: Темплар крусадер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_jaguar_warrior", "Персонаж: Джагуар воин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_ghost_bride", "Персонаж: Призрачный бриде");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_lava_golem", "Персонаж: Лава голем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_beekeeper", "Персонаж: Беекеепер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_fallen_angel", "Персонаж: Падший ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_idol_singer", "Персонаж: Идол сингер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_character.style.char_firefighter", "Персонаж: Фирефигхтер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_crossguard_saber", "Оружие: Кроссгуард сабля");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_obsidian_greatsword", "Оружие: Обсидиановый греатсворд");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_sakura_wakizashi", "Оружие: Сакура вакизасхи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_labrys", "Оружие: Лабрис");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_glacier_axe", "Оружие: Ледник топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_chainsaw_axe", "Оружие: Кхаинсав топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bone_bow", "Оружие: Боне лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_solar_bow", "Оружие: Солнечный лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_compound_bow", "Оружие: Компоунд лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_meteor_flail", "Оружие: Метеор цеп");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_rune_warhammer", "Оружие: Руна вархаммер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_jester_mace", "Оружие: Шут булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_naginata", "Оружие: Нагината");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_lightning_javelin", "Оружие: Лигхтнинг джавелин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bamboo_spear", "Оружие: Бамбоо копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_bogatyr_shelom", "Головной убор: Богатир схелом");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_bogatyr_kolchuga", "Куртка: Богатир колкхуга");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_bogatyr_sapogi", "Штаны: Богатир сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_pharaoh_nemes", "Головной убор: Пхараох немес");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_pharaoh_usekh", "Куртка: Пхараох усекх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_pharaoh_shendyt", "Штаны: Пхараох схендит");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_steam_aviator", "Головной убор: Стеам авиатор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_steam_greatcoat", "Куртка: Стеам греаткоат");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_steam_boots", "Штаны: Стеам сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_steam_boiler", "Аксессуар на спину: Стеам боилер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_plague_beak", "Головной убор: Чумной беак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_plague_coat", "Куртка: Чумной пальто");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_plague_boots", "Штаны: Чумной сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_plague_satchel", "Аксессуар на спину: Чумной сумка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_hoplite_corinthian", "Головной убор: Гоплит коринтхиан");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_hoplite_cuirass", "Куртка: Гоплит куирасс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_hoplite_greaves", "Штаны: Гоплит поножи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_hoplite_aspis", "Аксессуар на спину: Гоплит аспис");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_tuareg_tagelmust", "Головной убор: Туарег тагелмуст");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_tuareg_robe", "Куртка: Туарег мантия");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_tuareg_sirwal", "Штаны: Туарег сирвал");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_racer_helmet", "Головной убор: Ракер шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_racer_suit", "Куртка: Ракер костюм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_racer_boots", "Штаны: Ракер сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_mecha_helm", "Головной убор: Мекха шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_mecha_chest", "Куртка: Мекха кхест");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_mecha_legs", "Штаны: Мекха Штаны");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_mecha_thrusters", "Аксессуар на спину: Мекха тхрустерс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_diver_helmet", "Головной убор: Дивер шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_diver_suit", "Куртка: Дивер костюм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_diver_boots", "Штаны: Дивер сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_diver_tanks", "Аксессуар на спину: Дивер танкс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_hawaiian_shirt", "Куртка: Хаваииан рубашка");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_bard_doublet", "Куртка: Бард доублет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_yellow_raincoat", "Куртка: Жёлтый раинкоат");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_body.style.body_lab_coat", "Куртка: Лаб пальто");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_muay_thai", "Штаны: Муаи тхаи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_goth_platforms", "Штаны: Готх платформс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_ballet_tutu", "Штаны: Баллет туту");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_rocket_boots", "Штаны: Роккет сапоги");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_legs.style.legs_roller_skates", "Штаны: Роллер скатес");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_sashimono_banner", "Аксессуар на спину: Сасхимоно баннер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_coffin", "Аксессуар на спину: Коффин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_holo_halo", "Аксессуар на спину: Холо хало");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_sapling_pot", "Аксессуар на спину: Саплинг пот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_scroll_case", "Аксессуар на спину: Свиток касе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_void_tendrils", "Аксессуар на спину: Пустота тендрилс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_boombox", "Аксессуар на спину: Боомбокс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_gladius", "Оружие: Гладиус");
    }

    private static void names2() {
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_zweihander", "Оружие: Звеихандер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_sultan_scimitar", "Оружие: Султан ятаган");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_musketeer_rapier", "Оружие: Мускетеер рапира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_highland_claymore", "Оружие: Хигхланд клаиморе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_khopesh", "Оружие: Кхопесх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_flamberge", "Оружие: Фламберге");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_void_runeblade", "Оружие: Пустота рунебладе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_buster_sword", "Оружие: Бустер меч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_leaf_blade", "Оружие: Леаф клинок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bone_sword", "Оружие: Боне меч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_jade_dao", "Оружие: Джаде дао");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_holy_avenger", "Оружие: Холи авенгер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_prism_sword", "Оружие: Присм меч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_shotel", "Оружие: Схотел");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_gunblade", "Оружие: Гунбладе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_candy_cane_sword", "Оружие: Конфета кане меч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_coral_blade", "Оружие: Корал клинок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_thunder_nodachi", "Оружие: Гром нодакхи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bokken", "Оружие: Боккен");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_serpent_kris", "Оружие: Серпент крис");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_moonlight_greatsword", "Оружие: Моонлигхт греатсворд");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bloodthirster", "Оружие: Блоодтхирстер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_pixel_sword", "Оружие: Пиксел меч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_clockwork_blade", "Оружие: Клоккворк клинок");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_yumi", "Оружие: Иуми");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_mongol_bow", "Оружие: Монгол лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_yew_longbow", "Оружие: Иев лонгбов");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_vine_bow", "Оружие: Вине лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_shadow_bow", "Оружие: Теневой лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_storm_bow", "Оружие: Шторм лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_cupid_bow", "Оружие: Купид лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_tidal_bow", "Оружие: Тидал лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_ember_bow", "Оружие: Изумрудный лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_scythian_bow", "Оружие: Скитхиан лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_steampunk_bow", "Оружие: Стеампунк лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_void_bow", "Оружие: Пустота лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_moon_bow", "Оружие: Лунный лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bamboo_bow", "Оружие: Бамбоо лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_antler_bow", "Оружие: Антлер лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_serpent_bow", "Оружие: Серпент лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_rainbow_bow", "Оружие: Радужное лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_royal_bow", "Оружие: Королевский лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_spider_bow", "Оружие: Спидер лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_sakura_bow", "Оружие: Сакура лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_demon_bow", "Оружие: Демонический лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_constellation_bow", "Оружие: Констеллатион лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_wind_bow", "Оружие: Ветер лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_obsidian_bow", "Оружие: Обсидиановый лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_harp_bow", "Оружие: Харп лук");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_shestoper", "Оружие: Схестопер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_hetman_bulava", "Оружие: Хетман булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_kanabo", "Оружие: Канабо");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_macuahuitl", "Оружие: Макуахуитл");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_caveman_club", "Оружие: Кавеман клуб");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_judge_gavel", "Оружие: Джудге гавел");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_sledgehammer", "Оружие: Следгехаммер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_forge_hammer", "Оружие: Форге молот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_holy_censer", "Оружие: Холи кенсер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_solar_mace", "Оружие: Солнечный булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_lollipop_mace", "Оружие: Лоллипоп булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_anchor_mace", "Оружие: Якорь булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bell_mace", "Оружие: Колокольчик булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_geode_mace", "Оружие: Геоде булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_gravity_hammer", "Оружие: Гравити молот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_triple_flail", "Оружие: Трипле цеп");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_tiki_club", "Оружие: Тики клуб");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_void_scepter", "Оружие: Пустота скептер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_dragon_skull_maul", "Оружие: Дракон скулл молот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bone_club", "Оружие: Боне клуб");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_royal_scepter", "Оружие: Королевский скептер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_urchin_mace", "Оружие: Уркхин булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_clock_hammer", "Оружие: Клокк молот");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_mushroom_mace", "Оружие: Грибной булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_brazier_mace", "Оружие: Бразиер булава");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_artist_beret", "Головной убор: Артист берет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_chef_toque", "Головной убор: Повар токуе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_firefighter_helmet", "Головной убор: Фирефигхтер шлем");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_pumpkin_lantern", "Головной убор: Тыквенный фонарь");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_frog_hat", "Головной убор: Фрог шляпа");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_mariachi_sombrero", "Головной убор: Мариакхи сомбреро");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_seraph_halo", "Головной убор: Серапх хало");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_deerstalker", "Головной убор: Деерсталкер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_kitsune_mask", "Головной убор: Кицунэ маска");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_maharaja_turban", "Головной убор: Махараджа турбан");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_amanita_cap", "Головной убор: Аманита колпак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_head.style.head_graduation_cap", "Головной убор: Градуатион колпак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_monarch_wings", "Аксессуар на спину: Монаркх крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_teddy_backpack", "Аксессуар на спину: Плюшевый рюкзак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_turtle_shell", "Аксессуар на спину: Черепаха схелл");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_skateboard", "Аксессуар на спину: Скатебоард");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_surfboard", "Аксессуар на спину: Сурфбоард");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_greatsword_sheath", "Аксессуар на спину: Греатсворд схеатх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_clockwork_key", "Аксессуар на спину: Клоккворк кеи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_phoenix_wings", "Аксессуар на спину: Феникс крылья");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.back_flower_basket", "Аксессуар на спину: Фловер баскет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_capelet", "Плащ: Капелет");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_ranger_hood", "Плащ: Следопыт капюшон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_tattered_wraith", "Плащ: Таттеред призрак");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_quetzal", "Плащ: Куетзал");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_hero", "Плащ: Херо");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_matador", "Плащ: Матадор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_opera", "Плащ: Опера");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_mino", "Плащ: Мино");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_stained_glass", "Плащ: Стаинед гласс");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_waterfall", "Плащ: Ватерфалл");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_ghillie", "Плащ: Гхиллие");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_lamellar", "Плащ: Ламеллар");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_bat", "Плащ: Бат");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_kasaya", "Плащ: Касаиа");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_origami", "Плащ: Оригами");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_jellyfish", "Плащ: Джеллифисх");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_sail", "Плащ: Саил");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_highwayman", "Плащ: Хигхваиман");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_horo", "Плащ: Хоро");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_cape.style.cape_cloud", "Плащ: Облачный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_tomahawk", "Оружие: Томахавк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_executioner_axe", "Оружие: Ексекутионер топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_fire_axe", "Оружие: Огненный топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_dwarven_axe", "Оружие: Дварвен топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_crescent_axe", "Оружие: Крескент топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bardiche", "Оружие: Бардикхе");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_butcher_cleaver", "Оружие: Буткхер клеавер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_shark_tooth_axe", "Оружие: Схарк тоотх топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_stone_axe", "Оружие: Стоне топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_stormbreaker", "Оружие: Стормбреакер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_lumberjack_axe", "Оружие: Лумберджакк топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_jade_dragon_axe", "Оружие: Джаде дракон топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_amethyst_axe", "Оружие: Аметхист топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_soul_reaver", "Оружие: Соул реавер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_epsilon_axe", "Оружие: Епсилон топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_plasma_axe", "Оружие: Пласма топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_guitar_axe", "Оружие: Гуитар топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_sunforge_axe", "Оружие: Сунфорге топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bat_wing_axe", "Оружие: Бат винг топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_celtic_axe", "Оружие: Келтик топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_root_axe", "Оружие: Роот топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_pumpkin_axe", "Оружие: Тыквенный топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_masakari", "Оружие: Масакари");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_rift_axe", "Оружие: Рифт топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_ice_axe", "Оружие: Ледяной топор");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_dory", "Оружие: Дори");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_assegai", "Оружие: Ассегаи");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_guandao", "Оружие: Гуандао");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_glaive", "Оружие: Глефа");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_partisan", "Оружие: Партисан");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_hades_bident", "Оружие: Хадес бидент");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_war_scythe", "Оружие: Вар коса");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_jumonji_yari", "Оружие: Джумонджи иари");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_harpoon", "Оружие: Харпоон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_pitchfork", "Оружие: Питкхфорк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_gungnir", "Оружие: Гунгнир");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_holy_lance", "Оружие: Холи копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_glacier_spike", "Оружие: Ледник спике");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_plasma_lance", "Оружие: Пласма копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_bone_spear", "Оружие: Боне копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_serpent_spear", "Оружие: Серпент копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_lotus_spear", "Оружие: Лотус копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_feather_spear", "Оружие: Феатхер копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_void_spear", "Оружие: Пустота копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_banner_spear", "Оружие: Баннер копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_demon_trident", "Оружие: Демонический трезубец");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_moon_halberd", "Оружие: Лунный алебарда");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_lantern_spear", "Оружие: Фонарь копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_crystal_spire", "Оружие: Кристальный спире");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_drill_lance", "Оружие: Дрилл копьё");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_inferno", "Оружие: Арбалет инферно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_frost", "Оружие: Арбалет морозный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_void", "Оружие: Арбалет пустота");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_crown", "Оружие: Арбалет корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_emerald", "Оружие: Арбалет изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_amethyst", "Оружие: Арбалет аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_storm", "Оружие: Арбалет шторм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_abyss", "Оружие: Арбалет бездна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_sakura", "Оружие: Арбалет сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_neon", "Оружие: Арбалет неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_cogwork", "Оружие: Арбалет когворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_bone", "Оружие: Арбалет боне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_blood", "Оружие: Арбалет блоод");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_sun", "Оружие: Арбалет солнечное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_moon", "Оружие: Арбалет лунный");
    }

    private static void names3() {
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_nether", "Оружие: Арбалет нижнего мира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_ender", "Оружие: Арбалет эндер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_candy", "Оружие: Арбалет конфета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_toxin", "Оружие: Арбалет токсин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_jungle", "Оружие: Арбалет джунгле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_pharaoh", "Оружие: Арбалет пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_rune", "Оружие: Арбалет руна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_galaxy", "Оружие: Арбалет галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_obsidian", "Оружие: Арбалет обсидиановый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_prismarine", "Оружие: Арбалет присмарине");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_dragon", "Оружие: Арбалет дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_angel", "Оружие: Арбалет ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_demon", "Оружие: Арбалет демонический");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_ruby", "Оружие: Арбалет рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_sapphire", "Оружие: Арбалет сапфировый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_copper", "Оружие: Арбалет медное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_glitch", "Оружие: Арбалет глитч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_weapon.style.weapon_xbow_rainbow", "Оружие: Арбалет радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_inferno", "Предмет: Золотое яблоко инферно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_frost", "Предмет: Золотое яблоко морозный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_void", "Предмет: Золотое яблоко пустота");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_crown", "Предмет: Золотое яблоко корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_emerald", "Предмет: Золотое яблоко изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_amethyst", "Предмет: Золотое яблоко аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_storm", "Предмет: Золотое яблоко шторм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_abyss", "Предмет: Золотое яблоко бездна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_sakura", "Предмет: Золотое яблоко сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_neon", "Предмет: Золотое яблоко неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_cogwork", "Предмет: Золотое яблоко когворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_bone", "Предмет: Золотое яблоко боне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_blood", "Предмет: Золотое яблоко блоод");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_sun", "Предмет: Золотое яблоко солнечное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_moon", "Предмет: Золотое яблоко лунный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_nether", "Предмет: Золотое яблоко нижнего мира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_ender", "Предмет: Золотое яблоко эндер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_candy", "Предмет: Золотое яблоко конфета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_toxin", "Предмет: Золотое яблоко токсин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_jungle", "Предмет: Золотое яблоко джунгле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_pharaoh", "Предмет: Золотое яблоко пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_rune", "Предмет: Золотое яблоко руна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_galaxy", "Предмет: Золотое яблоко галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_obsidian", "Предмет: Золотое яблоко обсидиановый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_prismarine", "Предмет: Золотое яблоко присмарине");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_dragon", "Предмет: Золотое яблоко дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_angel", "Предмет: Золотое яблоко ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_demon", "Предмет: Золотое яблоко демонический");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_ruby", "Предмет: Золотое яблоко рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_sapphire", "Предмет: Золотое яблоко сапфировый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_copper", "Предмет: Золотое яблоко медное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_glitch", "Предмет: Золотое яблоко глитч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_gapple_rainbow", "Предмет: Золотое яблоко радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_inferno", "Предмет: Зачарованное яблоко инферно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_frost", "Предмет: Зачарованное яблоко морозный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_void", "Предмет: Зачарованное яблоко пустота");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_crown", "Предмет: Зачарованное яблоко корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_emerald", "Предмет: Зачарованное яблоко изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_amethyst", "Предмет: Зачарованное яблоко аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_storm", "Предмет: Зачарованное яблоко шторм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_abyss", "Предмет: Зачарованное яблоко бездна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_sakura", "Предмет: Зачарованное яблоко сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_neon", "Предмет: Зачарованное яблоко неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_cogwork", "Предмет: Зачарованное яблоко когворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_bone", "Предмет: Зачарованное яблоко боне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_blood", "Предмет: Зачарованное яблоко блоод");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_sun", "Предмет: Зачарованное яблоко солнечное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_moon", "Предмет: Зачарованное яблоко лунный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_nether", "Предмет: Зачарованное яблоко нижнего мира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_ender", "Предмет: Зачарованное яблоко эндер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_candy", "Предмет: Зачарованное яблоко конфета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_toxin", "Предмет: Зачарованное яблоко токсин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_jungle", "Предмет: Зачарованное яблоко джунгле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_pharaoh", "Предмет: Зачарованное яблоко пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_rune", "Предмет: Зачарованное яблоко руна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_galaxy", "Предмет: Зачарованное яблоко галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_obsidian", "Предмет: Зачарованное яблоко обсидиановый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_prismarine", "Предмет: Зачарованное яблоко присмарине");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_dragon", "Предмет: Зачарованное яблоко дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_angel", "Предмет: Зачарованное яблоко ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_demon", "Предмет: Зачарованное яблоко демонический");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_ruby", "Предмет: Зачарованное яблоко рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_sapphire", "Предмет: Зачарованное яблоко сапфировый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_copper", "Предмет: Зачарованное яблоко медное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_glitch", "Предмет: Зачарованное яблоко глитч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_egapple_rainbow", "Предмет: Зачарованное яблоко радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_inferno", "Предмет: Тотем инферно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_frost", "Предмет: Тотем морозный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_void", "Предмет: Тотем пустота");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_crown", "Предмет: Тотем корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_emerald", "Предмет: Тотем изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_amethyst", "Предмет: Тотем аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_storm", "Предмет: Тотем шторм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_abyss", "Предмет: Тотем бездна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_sakura", "Предмет: Тотем сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_neon", "Предмет: Тотем неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_cogwork", "Предмет: Тотем когворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_bone", "Предмет: Тотем боне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_blood", "Предмет: Тотем блоод");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_sun", "Предмет: Тотем солнечное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_moon", "Предмет: Тотем лунный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_nether", "Предмет: Тотем нижнего мира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_ender", "Предмет: Тотем эндер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_candy", "Предмет: Тотем конфета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_toxin", "Предмет: Тотем токсин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_jungle", "Предмет: Тотем джунгле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_pharaoh", "Предмет: Тотем пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_rune", "Предмет: Тотем руна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_galaxy", "Предмет: Тотем галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_obsidian", "Предмет: Тотем обсидиановый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_prismarine", "Предмет: Тотем присмарине");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_dragon", "Предмет: Тотем дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_angel", "Предмет: Тотем ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_demon", "Предмет: Тотем демонический");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_ruby", "Предмет: Тотем рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_sapphire", "Предмет: Тотем сапфировый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_copper", "Предмет: Тотем медное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_glitch", "Предмет: Тотем глитч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_rainbow", "Предмет: Тотем радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_inferno", "Предмет: Якорь инферно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_frost", "Предмет: Якорь морозный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_void", "Предмет: Якорь пустота");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_crown", "Предмет: Якорь корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_emerald", "Предмет: Якорь изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_amethyst", "Предмет: Якорь аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_storm", "Предмет: Якорь шторм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_abyss", "Предмет: Якорь бездна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_sakura", "Предмет: Якорь сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_neon", "Предмет: Якорь неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_cogwork", "Предмет: Якорь когворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_bone", "Предмет: Якорь боне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_blood", "Предмет: Якорь блоод");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_sun", "Предмет: Якорь солнечное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_moon", "Предмет: Якорь лунный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_nether", "Предмет: Якорь нижнего мира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_ender", "Предмет: Якорь эндер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_candy", "Предмет: Якорь конфета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_toxin", "Предмет: Якорь токсин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_jungle", "Предмет: Якорь джунгле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_pharaoh", "Предмет: Якорь пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_rune", "Предмет: Якорь руна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_galaxy", "Предмет: Якорь галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_obsidian", "Предмет: Якорь обсидиановый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_prismarine", "Предмет: Якорь присмарине");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_dragon", "Предмет: Якорь дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_angel", "Предмет: Якорь ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_demon", "Предмет: Якорь демонический");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_ruby", "Предмет: Якорь рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_sapphire", "Предмет: Якорь сапфировый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_copper", "Предмет: Якорь медное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_glitch", "Предмет: Якорь глитч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_anchor_rainbow", "Предмет: Якорь радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_inferno", "Предмет: Кристальный инферно");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_frost", "Предмет: Кристальный морозный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_void", "Предмет: Кристальный пустота");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_crown", "Предмет: Кристальный корона");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_emerald", "Предмет: Кристальный изумрудный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_amethyst", "Предмет: Кристальный аметхист");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_storm", "Предмет: Кристальный шторм");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_abyss", "Предмет: Кристальный бездна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_sakura", "Предмет: Кристальный сакура");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_neon", "Предмет: Кристальный неоновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_cogwork", "Предмет: Кристальный когворк");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_bone", "Предмет: Кристальный боне");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_blood", "Предмет: Кристальный блоод");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_sun", "Предмет: Кристальный солнечное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_moon", "Предмет: Кристальный лунный");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_nether", "Предмет: Кристальный нижнего мира");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_ender", "Предмет: Кристальный эндер");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_candy", "Предмет: Кристальный конфета");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_toxin", "Предмет: Кристальный токсин");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_jungle", "Предмет: Кристальный джунгле");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_pharaoh", "Предмет: Кристальный пхараох");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_rune", "Предмет: Кристальный руна");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_galaxy", "Предмет: Кристальный галактика");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_obsidian", "Предмет: Кристальный обсидиановый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_prismarine", "Предмет: Кристальный присмарине");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_dragon", "Предмет: Кристальный дракон");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_angel", "Предмет: Кристальный ангельские");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_demon", "Предмет: Кристальный демонический");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_ruby", "Предмет: Кристальный рубиновый");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_sapphire", "Предмет: Кристальный сапфировый");
    }

    private static void names4() {
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_copper", "Предмет: Кристальный медное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_glitch", "Предмет: Кристальный глитч");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_crystal_rainbow", "Предмет: Кристальный радужное");
        Translations.DAAMKY.put("qjangle.setting.cosmetic.daamky_back.style.item_totem_putin", "Предмет: Тотем путин");
    }
}
