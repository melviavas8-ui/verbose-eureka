package daamky.ua.newyear;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class CosmeticCatalog {
    private static final List<Item> ITEMS = new ArrayList<Item>();
    /* Only the seasonal New Year collection is paid. Everything else in the
       catalog is free, so the shop stays usable without grinding coins. */
    private static final Set<String> NEW_YEAR = new HashSet<String>();

    static {
        Collections.addAll(NEW_YEAR,
                "body_winter_parka", "body_puffer_vest", "pet_penguin", "pet_yeti_cub",
                "pet_star_bunny", "cape_frost", "cape_aurora", "cape_crystal_shards",
                "cape_journey_scarf", "cape_ermine", "cape_pelisse", "cape_jarl_fur",
                "cape_wolf_pelt", "cape_parade", "head_ice_tiara", "head_jester_cap",
                "head_propeller_beanie", "back_ice_crystal_wings", "back_lantern_yoke",
                "back_balloon_bundle", "legs_frost_greaves");
    }

    private static void add(String id, String name, String description, Slot slot, Rarity rarity, String model) {
        ITEMS.add(new Item(id, name, description, slot, rarity, model));
    }

    private CosmeticCatalog() {
    }

    public static List<Item> items() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static Item byId(String id) {
        if (id == null) {
            return null;
        }
        for (Item item : ITEMS) {
            if (!item.id.equals(id)) continue;
            return item;
        }
        return null;
    }

    public static List<Item> bySlot(Slot slot) {
        ArrayList<Item> out = new ArrayList<Item>();
        for (Item item : ITEMS) {
            if (slot != null && item.slot != slot) continue;
            out.add(item);
        }
        return out;
    }

    public static String slotKey(Slot slot) {
        return slot.name().toLowerCase(Locale.ROOT);
    }

    static {
        CosmeticCatalog.add("body_winter_parka", "Красная парка", "Тёплая куртка с меховой опушкой — как у Деда Мороза.", Slot.BODY, Rarity.COMMON, "clothing/winter_parka");
        CosmeticCatalog.add("body_puffer_vest", "Зимний жилет", "Пуховик без рукавов для морозных прогулок.", Slot.BODY, Rarity.COMMON, "clothing/puffer_vest");
        CosmeticCatalog.add("pet_penguin", "Пингвин", "Маленький зимний спутник, который всегда рядом.", Slot.PET, Rarity.COMMON, "pets/penguin");
        CosmeticCatalog.add("pet_yeti_cub", "Детёныш йети", "Пушистый снежный малыш с большим сердцем.", Slot.PET, Rarity.EPIC, "pets/yeti_cub");
        CosmeticCatalog.add("pet_star_bunny", "Звёздный зайчик", "Прыгает по сугробам и оставляет звёздный след.", Slot.PET, Rarity.MYTHIC, "pets/star_bunny");
        CosmeticCatalog.add("cape_frost", "Морозный плащ", "Голубой плащ, будто сотканный из инея.", Slot.CAPE, Rarity.EPIC, "capes/frost");
        CosmeticCatalog.add("cape_aurora", "Полярное сияние", "Тёмный плащ со звёздами и переливом авроры.", Slot.CAPE, Rarity.MYTHIC, "capes/aurora");
        CosmeticCatalog.add("cape_crystal_shards", "Плащ из кристалов", "Осколки льда вместо ткани. Сияет на ходу.", Slot.CAPE, Rarity.MYTHIC, "capes/crystal_shards");
        CosmeticCatalog.add("cape_journey_scarf", "Шарф-плащ «Путь»", "Длинный тёплый шарф, развевающийся на ветру.", Slot.CAPE, Rarity.LEGENDARY, "capes/journey_scarf");
        CosmeticCatalog.add("cape_ermine", "Горностаевая мантия", "Белая мантия с фиолетово-золотой отделкой.", Slot.CAPE, Rarity.LEGENDARY, "capes/ermine");
        CosmeticCatalog.add("cape_pelisse", "Парадная шинель", "Военная шинель с меховым воротником.", Slot.CAPE, Rarity.EPIC, "capes/pelisse");
        CosmeticCatalog.add("cape_jarl_fur", "Меховой плащ ярла", "Тяжёлый плащ северного вождя.", Slot.CAPE, Rarity.EPIC, "capes/jarl_fur");
        CosmeticCatalog.add("cape_wolf_pelt", "Волчья шкура", "Согревает даже в самую лютую стужу.", Slot.CAPE, Rarity.EPIC, "capes/wolf_pelt");
        CosmeticCatalog.add("cape_parade", "Парадный плащ", "Золотые эполеты и красная подкладка.", Slot.CAPE, Rarity.RARE, "capes/parade");
        CosmeticCatalog.add("head_ice_tiara", "Ледяная тиаро", "Корона из прозрачного льда с парящими кристаллами.", Slot.HEAD, Rarity.LEGENDARY, "clothing/ice_tiara");
        CosmeticCatalog.add("head_jester_cap", "Колпак шута", "Праздничный колпак с бубенцами.", Slot.HEAD, Rarity.RARE, "clothing/jester_cap");
        CosmeticCatalog.add("head_propeller_beanie", "Шапка с пропеллером", "Весёлая шапка, которая крутится при движении.", Slot.HEAD, Rarity.COMMON, "clothing/propeller_beanie");
        CosmeticCatalog.add("back_ice_crystal_wings", "Кристальные крылья", "Ледяные крылья за спиной. Эффект снежинок.", Slot.BACK, Rarity.LEGENDARY, "clothing/ice_crystal_wings");
        CosmeticCatalog.add("back_lantern_yoke", "Коромысло с фонарями", "Тёплый свет двух фонариков за спиной.", Slot.BACK, Rarity.RARE, "clothing/lantern_yoke");
        CosmeticCatalog.add("back_balloon_bundle", "Связка шаров", "Праздничные шары со звёздами.", Slot.BACK, Rarity.RARE, "clothing/balloon_bundle");
        CosmeticCatalog.add("legs_frost_greaves", "Морозные поножи", "Ледяная броня для ног.", Slot.LEGS, Rarity.LEGENDARY, "clothing/frost_greaves");
        /* flowercosmetics import (44 items: wings, backpacks, pets, hats). */
        CosmeticCatalog.add("back_pulse_wings", "Крылья импульса", "Лёгкие крылья, сотканные из энергии движения.", Slot.BACK, Rarity.RARE, "clothing/flower_pulse_wings");
        CosmeticCatalog.add("back_dark_wings", "Тёмные крылья", "Крылья из сгустков тьмы за спиной.", Slot.BACK, Rarity.EPIC, "clothing/flower_dark_wings");
        CosmeticCatalog.add("back_ghoul_wings", "Крылья гуля", "Зловещие крылья, расправленные за спиной.", Slot.BACK, Rarity.EPIC, "clothing/flower_ghoul_wings");
        CosmeticCatalog.add("back_rocker_wings", "Крылья рокера", "Массивные крылья с цепями и шипами.", Slot.BACK, Rarity.LEGENDARY, "clothing/flower_rocker_wings");
        CosmeticCatalog.add("back_wota_wings", "Крылья Wota", "Сияющие крылья с яркими переливами.", Slot.BACK, Rarity.LEGENDARY, "clothing/flower_wota_wings");
        CosmeticCatalog.add("back_easter_wings", "Пасхальные крылья", "Праздничные крылья с разноцветными узорами.", Slot.BACK, Rarity.LEGENDARY, "clothing/flower_easter_wings");
        CosmeticCatalog.add("back_flower_angel_wings", "Крылья ангела", "Белоснежные ангельские крылья с алыми перьями.", Slot.BACK, Rarity.MYTHIC, "clothing/flower_angel_wings");
        CosmeticCatalog.add("back_baby_dragon_wings", "Крылья маленького дракона", "Небольшие крылышки юного дракона.", Slot.BACK, Rarity.RARE, "clothing/flower_baby_dragon_wings");
        CosmeticCatalog.add("back_blue_dragon_wings", "Синие крылья дракона", "Мощные синие крылья с длинным хвостом.", Slot.BACK, Rarity.LEGENDARY, "clothing/flower_dragon_wings_blue");
        CosmeticCatalog.add("back_vulcano_wings", "Вулканические крылья", "Крылья, выкованные из огня и магмы.", Slot.BACK, Rarity.LEGENDARY, "clothing/flower_vulcano_wings");
        CosmeticCatalog.add("back_pulse_katana", "Катана за спиной", "Катана в ножнах, закреплённая за спиной.", Slot.BACK, Rarity.EPIC, "clothing/flower_katana_back");
        CosmeticCatalog.add("back_frog_backpack", "Рюкзак-лягушка", "Весёлый зелёный рюкзак в виде лягушки.", Slot.BACK, Rarity.EPIC, "clothing/flower_frog_backpack");
        CosmeticCatalog.add("back_flower_backpack_5", "Рюкзак 5", "Удобный рюкзак для дальних походов.", Slot.BACK, Rarity.RARE, "clothing/flower_backpack_5");
        CosmeticCatalog.add("back_flower_backpack_6", "Рюкзак 6", "Удобный рюкзак для дальних походов.", Slot.BACK, Rarity.RARE, "clothing/flower_backpack_6");
        CosmeticCatalog.add("back_flower_backpack_7", "Рюкзак 7", "Удобный рюкзак для дальних походов.", Slot.BACK, Rarity.RARE, "clothing/flower_backpack_7");
        CosmeticCatalog.add("back_flower_backpack_8", "Рюкзак 8", "Вместительный рюкзак для дальних походов.", Slot.BACK, Rarity.EPIC, "clothing/flower_backpack_8");
        CosmeticCatalog.add("back_flower_backpack_4", "Рюкзак 4", "Удобный рюкзак для дальних походов.", Slot.BACK, Rarity.RARE, "clothing/flower_backpack_4");
        CosmeticCatalog.add("back_flower_backpack_9", "Рюкзак 9", "Роскошный рюкзак с множеством деталей.", Slot.BACK, Rarity.LEGENDARY, "clothing/flower_backpack_9");
        CosmeticCatalog.add("back_flower_backpack_3", "Рюкзак 3", "Удобный рюкзак для дальних походов.", Slot.BACK, Rarity.RARE, "clothing/flower_backpack_3");
        CosmeticCatalog.add("back_flower_backpack_2", "Рюкзак 2", "Удобный рюкзак для дальних походов.", Slot.BACK, Rarity.RARE, "clothing/flower_backpack_2");
        CosmeticCatalog.add("back_flower_backpack_1", "Рюкзак 1", "Классический походный рюкзак.", Slot.BACK, Rarity.EPIC, "clothing/flower_backpack_1");
        CosmeticCatalog.add("pet_pulse_4", "Питомец: Импульс 4", "Маленький питомец, который всегда рядом.", Slot.PET, Rarity.RARE, "pets/flower_pulse_pet_4");
        CosmeticCatalog.add("pet_pulse_3", "Питомец: Импульс 3", "Верный спутник в приключениях.", Slot.PET, Rarity.LEGENDARY, "pets/flower_pulse_pet_3");
        CosmeticCatalog.add("pet_pulse_2", "Питомец: Импульс 2", "Верный спутник в приключениях.", Slot.PET, Rarity.LEGENDARY, "pets/flower_pulse_pet_2");
        CosmeticCatalog.add("pet_pulse_1", "Питомец: Импульс 1", "Забавный зверёк, который следует за вами.", Slot.PET, Rarity.EPIC, "pets/flower_pulse_pet_1");
        CosmeticCatalog.add("pet_cake", "Питомец: Тортик", "Праздничный питомец-торт.", Slot.PET, Rarity.RARE, "pets/flower_cake_pet");
        CosmeticCatalog.add("pet_flower_bee", "Питомец: Пчёлка", "Полосатая пчёлка с прозрачными крыльями.", Slot.PET, Rarity.RARE, "pets/flower_bee");
        CosmeticCatalog.add("pet_duck", "Питомец: Уточка", "Жёлтая уточка, которая не отстаёт ни на шаг.", Slot.PET, Rarity.RARE, "pets/flower_duck");
        CosmeticCatalog.add("pet_flower_namaz", "Питомец: Намазлык", "Маленький коврик-спутник.", Slot.PET, Rarity.EPIC, "pets/flower_namaz_pet");
        CosmeticCatalog.add("pet_radish", "Питомец: Редиска", "Очаровательная редиска с глазками.", Slot.PET, Rarity.RARE, "pets/flower_radish_pet");
        CosmeticCatalog.add("pet_flower_demon", "Питомец: Демонёнок", "Маленький демон с рожками и хвостом.", Slot.PET, Rarity.LEGENDARY, "pets/flower_demon_pet");
        CosmeticCatalog.add("pet_flower_angel", "Питомец: Ангелочек", "Маленький ангел с крыльями и нимбом.", Slot.PET, Rarity.LEGENDARY, "pets/flower_angel_pet");
        CosmeticCatalog.add("head_nimb", "Нимб", "Сияющий нимб, парящий над головой.", Slot.HEAD, Rarity.EPIC, "clothing/flower_nimb");
        CosmeticCatalog.add("head_leaf_hat", "Шляпа из листьев", "Забавная шляпа-листок с пропеллером.", Slot.HEAD, Rarity.EPIC, "clothing/flower_leaf_hat");
        CosmeticCatalog.add("head_flower_frog_hat", "Шапка-лягушка", "Мягкая шапка в виде лягушки.", Slot.HEAD, Rarity.RARE, "clothing/flower_frog_hat");
        CosmeticCatalog.add("head_bro9i_mask", "Маска bro9i", "Стильная маска с забавным лицом.", Slot.HEAD, Rarity.EPIC, "clothing/flower_bro9i_mask");
        CosmeticCatalog.add("head_penguin_hat", "Шапка-пингвин", "Шапка с очаровательным пингвином.", Slot.HEAD, Rarity.RARE, "clothing/flower_penguin_hat");
        CosmeticCatalog.add("head_kishlak_hat", "Тюбетейка", "Восточный головной убор с узорами.", Slot.HEAD, Rarity.RARE, "clothing/flower_kishlak_hat");
        CosmeticCatalog.add("head_bear_hat", "Шапка-медведь", "Тёплая шапка в виде бурого медведя.", Slot.HEAD, Rarity.EPIC, "clothing/flower_bear_hat");
        CosmeticCatalog.add("head_armadillo_hat", "Шапка-броненосец", "Шапка в виде броненосца.", Slot.HEAD, Rarity.EPIC, "clothing/flower_armadillo_hat");
        CosmeticCatalog.add("head_camel_hat", "Шапка-верблюд", "Шапка в виде верблюда.", Slot.HEAD, Rarity.EPIC, "clothing/flower_camel_hat");
        CosmeticCatalog.add("head_chicken_hat", "Шапка-курица", "Шапка в виде курицы.", Slot.HEAD, Rarity.RARE, "clothing/flower_chicken_hat");
        CosmeticCatalog.add("head_flower_frog_mob_hat", "Шапка-жаба", "Шапка в виде большой жабы.", Slot.HEAD, Rarity.RARE, "clothing/flower_frog_mob_hat");
        CosmeticCatalog.add("head_sheep_hat", "Шапка-овечка", "Шапка в виде овечки.", Slot.HEAD, Rarity.RARE, "clothing/flower_sheep_hat");
        CosmeticCatalog.add("pet_ember_fox", "Питомец: Изумрудный лис", "Питомец для вашего образа. Легендарная редкость.", Slot.PET, Rarity.LEGENDARY, "pets/ember_fox");
        CosmeticCatalog.add("back_jetpack_comet", "Аксессуар на спину: Реактивный ранец комета", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/jetpack_comet");
        CosmeticCatalog.add("char_samurai_wanderer", "Персонаж: Самурай странник", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/samurai_wanderer");
        CosmeticCatalog.add("weapon_wanderer_katana", "Оружие: Странник катана", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/wanderer_katana");
        CosmeticCatalog.add("pet_mini_dragon", "Питомец: Маленький дракон", "Питомец для вашего образа. Легендарная редкость.", Slot.PET, Rarity.LEGENDARY, "pets/mini_dragon");
        CosmeticCatalog.add("pet_firefly_spirit", "Питомец: Светлячок дух", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/firefly_spirit");
        CosmeticCatalog.add("pet_robot_ball", "Питомец: Робот шар", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/robot_ball");
        CosmeticCatalog.add("pet_ghost_cat", "Питомец: Призрачный кот", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/ghost_cat");
        CosmeticCatalog.add("pet_crystal_turtle", "Питомец: Кристальный черепаха", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/crystal_turtle");
        CosmeticCatalog.add("pet_cloud_sheep", "Питомец: Облачный баран", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/cloud_sheep");
        CosmeticCatalog.add("pet_mushroom_buddy", "Питомец: Грибной дружок", "Питомец для вашего образа. Обычная редкость.", Slot.PET, Rarity.COMMON, "pets/mushroom_buddy");
        CosmeticCatalog.add("pet_mech_owl", "Питомец: Механическая сова", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/mech_owl");
        CosmeticCatalog.add("pet_slime", "Питомец: Слизень", "Питомец для вашего образа. Обычная редкость.", Slot.PET, Rarity.COMMON, "pets/slime");
        CosmeticCatalog.add("pet_shadow_raven", "Питомец: Теневой ворон", "Питомец для вашего образа. Легендарная редкость.", Slot.PET, Rarity.LEGENDARY, "pets/shadow_raven");
        CosmeticCatalog.add("pet_sea_octopus", "Питомец: Морской осьминог", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/sea_octopus");
        CosmeticCatalog.add("pet_golem_pup", "Питомец: Голем щенок", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/golem_pup");
        CosmeticCatalog.add("pet_pumpkin_lantern", "Питомец: Тыквенный фонарь", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/pumpkin_lantern");
        CosmeticCatalog.add("pet_teddy_bear", "Питомец: Плюшевый медведь", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/teddy_bear");
        CosmeticCatalog.add("head_gentleman_tophat", "Головной убор: Джентльмен цилиндр", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/gentleman_tophat");
        CosmeticCatalog.add("body_gentleman_tailcoat", "Куртка: Джентльмен фрак", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/gentleman_tailcoat");
        CosmeticCatalog.add("legs_gentleman_trousers", "Штаны: Джентльмен брюки", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/gentleman_trousers");
        CosmeticCatalog.add("back_gentleman_umbrella", "Аксессуар на спину: Джентльмен зонт", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/gentleman_umbrella");
        CosmeticCatalog.add("head_cyber_visor", "Головной убор: Кибер визор", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/cyber_visor");
        CosmeticCatalog.add("body_cyber_jacket", "Куртка: Кибер куртка", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/cyber_jacket");
        CosmeticCatalog.add("legs_cyber_pants", "Штаны: Кибер штаны", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/cyber_pants");
        CosmeticCatalog.add("back_cyber_pack", "Аксессуар на спину: Кибер рюкзак", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/cyber_pack");
        CosmeticCatalog.add("head_knight_helm", "Головной убор: Рыцарский шлем", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/knight_helm");
        CosmeticCatalog.add("body_knight_armor", "Куртка: Рыцарский броня", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/knight_armor");
        CosmeticCatalog.add("legs_knight_greaves", "Штаны: Рыцарский поножи", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/knight_greaves");
        CosmeticCatalog.add("back_knight_shield", "Аксессуар на спину: Рыцарский щит", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/knight_shield");
        CosmeticCatalog.add("head_pirate_tricorne", "Головной убор: Пиратский треуголка", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/pirate_tricorne");
        CosmeticCatalog.add("body_pirate_coat", "Куртка: Пиратский пальто", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/pirate_coat");
        CosmeticCatalog.add("legs_pirate_boots", "Штаны: Пиратский сапоги", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/pirate_boots");
        CosmeticCatalog.add("back_pirate_parrot", "Аксессуар на спину: Пиратский попугай", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/pirate_parrot");
        CosmeticCatalog.add("head_ninja_hood", "Головной убор: Ниндзя капюшон", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/ninja_hood");
        CosmeticCatalog.add("body_ninja_garb", "Куртка: Ниндзя одеяние", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/ninja_garb");
        CosmeticCatalog.add("legs_ninja_tabi", "Штаны: Ниндзя таби", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/ninja_tabi");
        CosmeticCatalog.add("back_ninja_blades", "Аксессуар на спину: Ниндзя клинки", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/ninja_blades");
        CosmeticCatalog.add("head_royal_crown", "Головной убор: Королевский корона", "Головной аксессуар для вашего образа. Мифическая редкость.", Slot.HEAD, Rarity.MYTHIC, "clothing/royal_crown");
        CosmeticCatalog.add("head_neon_headphones", "Головной убор: Неоновый наушники", "Головной аксессуар для вашего образа. Редкая редкость.", Slot.HEAD, Rarity.RARE, "clothing/neon_headphones");
        CosmeticCatalog.add("head_oni_mask", "Головной убор: Они маска", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/oni_mask");
        CosmeticCatalog.add("head_wizard_hat", "Головной убор: Волшебник шляпа", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/wizard_hat");
        CosmeticCatalog.add("head_viking_helm", "Головной убор: Викинг шлем", "Головной аксессуар для вашего образа. Редкая редкость.", Slot.HEAD, Rarity.RARE, "clothing/viking_helm");
        CosmeticCatalog.add("body_bomber_jacket", "Куртка: Бомбер куртка", "Куртка для вашего образа. Редкая редкость.", Slot.BODY, Rarity.RARE, "clothing/bomber_jacket");
        CosmeticCatalog.add("body_tactical_vest", "Куртка: Тактический жилет", "Куртка для вашего образа. Редкая редкость.", Slot.BODY, Rarity.RARE, "clothing/tactical_vest");
        CosmeticCatalog.add("body_arcane_robe", "Куртка: Тайная мантия", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/arcane_robe");
        CosmeticCatalog.add("body_varsity_hoodie", "Куртка: Варсити худи", "Куртка для вашего образа. Обычная редкость.", Slot.BODY, Rarity.COMMON, "clothing/varsity_hoodie");
        CosmeticCatalog.add("legs_cargo_pants", "Штаны: Карго штаны", "Штаны для вашего образа. Обычная редкость.", Slot.LEGS, Rarity.COMMON, "clothing/cargo_pants");
        CosmeticCatalog.add("legs_ripped_jeans", "Штаны: Рваные джинсы", "Штаны для вашего образа. Обычная редкость.", Slot.LEGS, Rarity.COMMON, "clothing/ripped_jeans");
        CosmeticCatalog.add("legs_cowboy_chaps", "Штаны: Ковбойский чапы", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/cowboy_chaps");
        CosmeticCatalog.add("legs_moon_boots", "Штаны: Лунный сапоги", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/moon_boots");
        CosmeticCatalog.add("back_angel_wings", "Аксессуар на спину: Ангельские крылья", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "clothing/angel_wings");
        CosmeticCatalog.add("back_dragon_wings", "Аксессуар на спину: Дракон крылья", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/dragon_wings");
        CosmeticCatalog.add("back_explorer_pack", "Аксессуар на спину: Исследовательский рюкзак", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/explorer_pack");
        CosmeticCatalog.add("back_hunter_quiver", "Аксессуар на спину: Охотничий колчан", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "clothing/hunter_quiver");
        CosmeticCatalog.add("char_magical_girl", "Персонаж: Волшебная девочка", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/magical_girl");
        CosmeticCatalog.add("char_space_hunter", "Персонаж: Космический охотничий", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/space_hunter");
        CosmeticCatalog.add("char_necromancer", "Персонаж: Некромант", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/necromancer");
        CosmeticCatalog.add("char_cyber_ninja", "Персонаж: Кибер ниндзя", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/cyber_ninja");
        CosmeticCatalog.add("char_pirate_captain", "Персонаж: Пиратский каптаин", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/pirate_captain");
        CosmeticCatalog.add("char_paladin", "Персонаж: Паладин", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/paladin");
        CosmeticCatalog.add("char_vampire_aristocrat", "Персонаж: Вампир аристократ", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/vampire_aristocrat");
        CosmeticCatalog.add("char_steampunk_mechanic", "Персонаж: Стеампунк мекханик", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/steampunk_mechanic");
        CosmeticCatalog.add("char_forest_elf", "Персонаж: Лесной эльф", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/forest_elf");
        CosmeticCatalog.add("char_demon_berserker", "Персонаж: Демонический берсеркер", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/demon_berserker");
        CosmeticCatalog.add("char_elemental_lord", "Персонаж: Элементальный повелитель", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/elemental_lord");
        CosmeticCatalog.add("char_suit_agent", "Персонаж: Костюм агент", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/suit_agent");
        CosmeticCatalog.add("char_rock_star", "Персонаж: Рокк звёздный", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/rock_star");
        CosmeticCatalog.add("char_mech_pilot", "Персонаж: Механическая пилот", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/mech_pilot");
        CosmeticCatalog.add("char_ice_witch", "Персонаж: Ледяной ведьма", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/ice_witch");
        CosmeticCatalog.add("char_desert_nomad", "Персонаж: Пустынный номад", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/desert_nomad");
        CosmeticCatalog.add("char_deep_sea_diver", "Персонаж: Дееп морской дивер", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/deep_sea_diver");
        CosmeticCatalog.add("char_plague_doctor", "Персонаж: Чумной доктор", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/plague_doctor");
        CosmeticCatalog.add("char_astronaut", "Персонаж: Астронаут", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/astronaut");
        CosmeticCatalog.add("char_gladiator", "Персонаж: Гладиатор", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/gladiator");
        CosmeticCatalog.add("char_druid", "Персонаж: Друид", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/druid");
        CosmeticCatalog.add("char_clockwork_android", "Персонаж: Клоккворк андроид", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/clockwork_android");
        CosmeticCatalog.add("char_abyss_knight", "Персонаж: Бездна рыцарский", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/abyss_knight");
        CosmeticCatalog.add("char_shaolin_monk", "Персонаж: Схаолин монах", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/shaolin_monk");
        CosmeticCatalog.add("weapon_knight_longsword", "Оружие: Рыцарский лонгсворд", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/knight_longsword");
        CosmeticCatalog.add("weapon_cyber_blade", "Оружие: Кибер клинок", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/cyber_blade");
        CosmeticCatalog.add("weapon_pirate_cutlass", "Оружие: Пиратский кутласс", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/pirate_cutlass");
        CosmeticCatalog.add("weapon_frost_brand", "Оружие: Морозный бранд", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/frost_brand");
        CosmeticCatalog.add("weapon_viking_axe", "Оружие: Викинг топор", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/viking_axe");
        CosmeticCatalog.add("weapon_berserker_axe", "Оружие: Берсеркер топор", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/berserker_axe");
        CosmeticCatalog.add("weapon_gear_axe", "Оружие: Геар топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/gear_axe");
        CosmeticCatalog.add("weapon_elven_hatchet", "Оружие: Елвен хаткхет", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/elven_hatchet");
        CosmeticCatalog.add("weapon_magma_axe", "Оружие: Магма топор", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/magma_axe");
        CosmeticCatalog.add("weapon_elven_longbow", "Оружие: Елвен лонгбов", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/elven_longbow");
        CosmeticCatalog.add("weapon_hunter_recurve", "Оружие: Охотничий рекурве", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/hunter_recurve");
        CosmeticCatalog.add("weapon_crystal_bow", "Оружие: Кристальный лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/crystal_bow");
        CosmeticCatalog.add("weapon_dragon_bow", "Оружие: Дракон лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/dragon_bow");
        CosmeticCatalog.add("weapon_cyber_bow", "Оружие: Кибер лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/cyber_bow");
        CosmeticCatalog.add("weapon_paladin_hammer", "Оружие: Паладин молот", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/paladin_hammer");
        CosmeticCatalog.add("weapon_morning_star", "Оружие: Морнинг звёздный", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/morning_star");
        CosmeticCatalog.add("weapon_crystal_scepter", "Оружие: Кристальный скептер", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/crystal_scepter");
        CosmeticCatalog.add("weapon_skull_mace", "Оружие: Скулл булава", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/skull_mace");
        CosmeticCatalog.add("weapon_storm_maul", "Оружие: Шторм молот", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/storm_maul");
        CosmeticCatalog.add("weapon_tidal_trident", "Оружие: Тидал трезубец", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/tidal_trident");
        CosmeticCatalog.add("weapon_dragon_lance", "Оружие: Дракон копьё", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/dragon_lance");
        CosmeticCatalog.add("weapon_phoenix_spear", "Оружие: Феникс копьё", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/phoenix_spear");
        CosmeticCatalog.add("weapon_knight_halberd", "Оружие: Рыцарский алебарда", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/knight_halberd");
        CosmeticCatalog.add("weapon_cyber_pike", "Оружие: Кибер пике", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/cyber_pike");
        CosmeticCatalog.add("cape_royal", "Плащ: Королевский", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/royal");
        CosmeticCatalog.add("cape_shadow", "Плащ: Теневой", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/shadow");
        CosmeticCatalog.add("cape_dragon", "Плащ: Дракон", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/dragon");
        CosmeticCatalog.add("cape_phoenix", "Плащ: Феникс", "Плащ для вашего образа. Мифическая редкость.", Slot.CAPE, Rarity.MYTHIC, "capes/phoenix");
        CosmeticCatalog.add("cape_galaxy", "Плащ: Галактика", "Плащ для вашего образа. Мифическая редкость.", Slot.CAPE, Rarity.MYTHIC, "capes/galaxy");
        CosmeticCatalog.add("cape_emerald", "Плащ: Изумрудный", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/emerald");
        CosmeticCatalog.add("cape_knight", "Плащ: Рыцарский", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/knight_cloak");
        CosmeticCatalog.add("cape_vampire", "Плащ: Вампир", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/vampire");
        CosmeticCatalog.add("cape_angel", "Плащ: Ангельские", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/angel");
        CosmeticCatalog.add("cape_toxic", "Плащ: Токсик", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/toxic");
        CosmeticCatalog.add("cape_neon", "Плащ: Неоновый", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/neon");
        CosmeticCatalog.add("watch_rolex_submariner", "Часы: Ролекс субмаринер", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/rolex_submariner");
        CosmeticCatalog.add("watch_rolex_hulk", "Часы: Ролекс халк", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/rolex_hulk");
        CosmeticCatalog.add("watch_rolex_gmt_pepsi", "Часы: Ролекс гмт пепси", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/rolex_gmt_pepsi");
        CosmeticCatalog.add("watch_rolex_daytona", "Часы: Ролекс даитона", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/rolex_daytona");
        CosmeticCatalog.add("watch_rolex_day_date", "Часы: Ролекс даи дате", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/rolex_day_date");
        CosmeticCatalog.add("watch_rolex_datejust", "Часы: Ролекс датеджуст", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "watches/rolex_datejust");
        CosmeticCatalog.add("watch_patek_nautilus", "Часы: Патек наутилус", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/patek_nautilus");
        CosmeticCatalog.add("watch_patek_aquanaut", "Часы: Патек акуанаут", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "watches/patek_aquanaut");
        CosmeticCatalog.add("watch_patek_calatrava", "Часы: Патек калатрава", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "watches/patek_calatrava");
        CosmeticCatalog.add("watch_ap_royal_oak", "Часы: Ап королевский оак", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/ap_royal_oak");
        CosmeticCatalog.add("watch_ap_offshore", "Часы: Ап оффсхоре", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/ap_offshore");
        CosmeticCatalog.add("watch_richard_mille", "Часы: Рикхард милле", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/richard_mille");
        CosmeticCatalog.add("watch_piaget_polo", "Часы: Пиагет поло", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/piaget_polo");
        CosmeticCatalog.add("watch_cartier_santos", "Часы: Картиер сантос", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "watches/cartier_santos");
        CosmeticCatalog.add("watch_hublot_big_bang", "Часы: Хублот биг банг", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "watches/hublot_big_bang");
        CosmeticCatalog.add("neck_gold_cuban", "Ожерелье: Золотой кубан", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/gold_cuban");
        CosmeticCatalog.add("neck_diamond_drop", "Ожерелье: Алмазный дроп", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "necklaces/diamond_drop");
        CosmeticCatalog.add("neck_ruby_heart", "Ожерелье: Рубиновый хеарт", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "necklaces/ruby_heart");
        CosmeticCatalog.add("neck_pearl_choker", "Ожерелье: Жемчужное колье", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/pearl_choker");
        CosmeticCatalog.add("neck_cross_silver", "Ожерелье: Кросс серебряный", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "necklaces/cross_silver");
        CosmeticCatalog.add("neck_emerald_lux", "Ожерелье: Изумрудный лукс", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "necklaces/emerald_lux");
        CosmeticCatalog.add("neck_fang_tribal", "Ожерелье: Фанг трибал", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "necklaces/fang_tribal");
        CosmeticCatalog.add("neck_amethyst", "Ожерелье: Аметхист", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/amethyst");
        CosmeticCatalog.add("neck_dog_tags", "Ожерелье: Дог тагс", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "necklaces/dog_tags");
        CosmeticCatalog.add("neck_sapphire_double", "Ожерелье: Сапфировый доубле", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "necklaces/sapphire_double");
        CosmeticCatalog.add("neck_gold_coin", "Ожерелье: Золотой монета", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "necklaces/gold_coin");
        CosmeticCatalog.add("neck_neon_pulse", "Ожерелье: Неоновый пулсе", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/neon_pulse");
        CosmeticCatalog.add("neck_obsidian_shard", "Ожерелье: Обсидиановый осколок", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/obsidian_shard");
        CosmeticCatalog.add("neck_choker_velvet", "Ожерелье: Колье велвет", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "necklaces/choker_velvet");
        CosmeticCatalog.add("neck_infinity_gold", "Ожерелье: Инфинити золотой", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "necklaces/infinity_gold");
        CosmeticCatalog.add("pol_putin", "Политик: Путин", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "politicians/putin");
        CosmeticCatalog.add("pol_zelensky", "Политик: Зеленский", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "politicians/zelensky");
        CosmeticCatalog.add("pol_trump", "Политик: Трамп", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "politicians/trump");
        CosmeticCatalog.add("pol_obama", "Политик: Обама", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "politicians/obama");
        CosmeticCatalog.add("pol_lukashenko", "Политик: Лукасхенко", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "politicians/lukashenko");
        CosmeticCatalog.add("pol_medvedev", "Политик: Медведев", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "politicians/medvedev");
        CosmeticCatalog.add("pol_zhirinovsky", "Политик: Жириновский", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "politicians/zhirinovsky");
        CosmeticCatalog.add("pol_kadyrov", "Политик: Кадыров", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "politicians/kadyrov");
        CosmeticCatalog.add("pol_nazarbayev", "Политик: Назарбаиев", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "politicians/nazarbayev");
        CosmeticCatalog.add("pol_tokayev", "Политик: Токаиев", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "politicians/tokayev");
        CosmeticCatalog.add("pol_lavrov", "Политик: Лавров", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "politicians/lavrov");
        CosmeticCatalog.add("pet_axolotl", "Питомец: Аксолотл", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/axolotl");
        CosmeticCatalog.add("pet_red_panda", "Питомец: Красный панда", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/red_panda");
        CosmeticCatalog.add("pet_corgi", "Питомец: Корги", "Питомец для вашего образа. Обычная редкость.", Slot.PET, Rarity.COMMON, "pets/corgi");
        CosmeticCatalog.add("pet_capybara", "Питомец: Капибара", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/capybara");
        CosmeticCatalog.add("pet_baby_phoenix", "Питомец: Баби феникс", "Питомец для вашего образа. Мифическая редкость.", Slot.PET, Rarity.MYTHIC, "pets/baby_phoenix");
        CosmeticCatalog.add("pet_jellyfish", "Питомец: Джеллифисх", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/jellyfish");
        CosmeticCatalog.add("pet_bumble_bee", "Питомец: Бумбле бее", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/bumble_bee");
        CosmeticCatalog.add("pet_hedgehog", "Питомец: Хедгехог", "Питомец для вашего образа. Обычная редкость.", Slot.PET, Rarity.COMMON, "pets/hedgehog");
        CosmeticCatalog.add("pet_frog_prince", "Питомец: Фрог принц", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/frog_prince");
        CosmeticCatalog.add("pet_koi_spirit", "Питомец: Кои дух", "Питомец для вашего образа. Легендарная редкость.", Slot.PET, Rarity.LEGENDARY, "pets/koi_spirit");
        CosmeticCatalog.add("pet_dino_hatchling", "Питомец: Дино хаткхлинг", "Питомец для вашего образа. Редкая редкость.", Slot.PET, Rarity.RARE, "pets/dino_hatchling");
        CosmeticCatalog.add("pet_panda_cub", "Питомец: Панда куб", "Питомец для вашего образа. Эпическая редкость.", Slot.PET, Rarity.EPIC, "pets/panda_cub");
        CosmeticCatalog.add("pet_ufo_drone", "Питомец: Уфо дроне", "Питомец для вашего образа. Легендарная редкость.", Slot.PET, Rarity.LEGENDARY, "pets/ufo_drone");
        CosmeticCatalog.add("head_street_bucket_hat", "Головной убор: Стреет буккет шляпа", "Головной аксессуар для вашего образа. Обычная редкость.", Slot.HEAD, Rarity.COMMON, "clothing/street_bucket_hat");
        CosmeticCatalog.add("head_samurai_kabuto", "Головной убор: Самурай кабуто", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/samurai_kabuto");
        CosmeticCatalog.add("head_astro_helmet", "Головной убор: Астро шлем", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/astro_helmet");
        CosmeticCatalog.add("head_kitty_headphones", "Головной убор: Китти наушники", "Головной аксессуар для вашего образа. Редкая редкость.", Slot.HEAD, Rarity.RARE, "clothing/kitty_headphones");
        CosmeticCatalog.add("body_biker_jacket", "Куртка: Бикер куртка", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/biker_jacket");
        CosmeticCatalog.add("body_sakura_kimono", "Куртка: Сакура кимоно", "Куртка для вашего образа. Мифическая редкость.", Slot.BODY, Rarity.MYTHIC, "clothing/sakura_kimono");
        CosmeticCatalog.add("body_detective_trench", "Куртка: Детектив тренкх", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/detective_trench");
        CosmeticCatalog.add("legs_track_pants", "Штаны: Тракк штаны", "Штаны для вашего образа. Обычная редкость.", Slot.LEGS, Rarity.COMMON, "clothing/track_pants");
        CosmeticCatalog.add("legs_samurai_hakama", "Штаны: Самурай хакама", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/samurai_hakama");
        CosmeticCatalog.add("legs_skater_shorts", "Штаны: Скатер шорты", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/skater_shorts");
        CosmeticCatalog.add("legs_highland_kilt", "Штаны: Хигхланд килт", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/highland_kilt");
        CosmeticCatalog.add("back_guitar_gigbag", "Аксессуар на спину: Гуитар гигбаг", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/guitar_gigbag");
        CosmeticCatalog.add("back_fairy_wings", "Аксессуар на спину: Сказочные крылья", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "clothing/fairy_wings");
        CosmeticCatalog.add("back_mech_tentacles", "Аксессуар на спину: Механическая тентаклес", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/mech_tentacles");
        CosmeticCatalog.add("cape_pilgrim", "Плащ: Пилгрим", "Плащ для вашего образа. Обычная редкость.", Slot.CAPE, Rarity.COMMON, "capes/pilgrim");
        CosmeticCatalog.add("cape_raven", "Плащ: Ворон", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/raven");
        CosmeticCatalog.add("cape_swallowtail", "Плащ: Свалловтаил", "Плащ для вашего образа. Обычная редкость.", Slot.CAPE, Rarity.COMMON, "capes/swallowtail");
        CosmeticCatalog.add("cape_wayfarer", "Плащ: Ваифарер", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/wayfarer");
        CosmeticCatalog.add("cape_jinbaori", "Плащ: Джинбаори", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/jinbaori");
        CosmeticCatalog.add("cape_war_banner", "Плащ: Вар баннер", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/war_banner");
        CosmeticCatalog.add("cape_cathedral", "Плащ: Катхедрал", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/cathedral");
        CosmeticCatalog.add("cape_lava", "Плащ: Лава", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/lava");
        CosmeticCatalog.add("cape_sakura", "Плащ: Сакура", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/sakura");
        CosmeticCatalog.add("cape_hologram", "Плащ: Холограм", "Плащ для вашего образа. Мифическая редкость.", Slot.CAPE, Rarity.MYTHIC, "capes/hologram");
        CosmeticCatalog.add("cape_nomad", "Плащ: Номад", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/nomad");
        CosmeticCatalog.add("cape_patchwork", "Плащ: Паткхворк", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/patchwork");
        CosmeticCatalog.add("watch_omega_speedmaster", "Часы: Омега спидмастер", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/omega_speedmaster");
        CosmeticCatalog.add("watch_casio_gshock", "Часы: Касио гсхокк", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "watches/casio_gshock");
        CosmeticCatalog.add("watch_apple_ultra", "Часы: Яблоко ултра", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "watches/apple_ultra");
        CosmeticCatalog.add("watch_tag_monaco", "Часы: Таг монако", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "watches/tag_monaco");
        CosmeticCatalog.add("watch_breitling_navitimer", "Часы: Бреитлинг навитимер", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/breitling_navitimer");
        CosmeticCatalog.add("watch_jacob_astronomia", "Часы: Джакоб астрономиа", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/jacob_astronomia");
        CosmeticCatalog.add("watch_jacob_godfather", "Часы: Джакоб годфатхер", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/jacob_godfather");
        CosmeticCatalog.add("watch_tennis_bracelet", "Часы: Теннис браслет", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/tennis_bracelet");
        CosmeticCatalog.add("watch_tennis_emerald", "Часы: Теннис изумрудный", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/tennis_emerald");
        CosmeticCatalog.add("watch_tennis_sapphire", "Часы: Теннис сапфировый", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/tennis_sapphire");
        CosmeticCatalog.add("watch_tennis_ruby", "Часы: Теннис рубиновый", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "watches/tennis_ruby");
        CosmeticCatalog.add("watch_tennis_rainbow", "Часы: Теннис радужное", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/tennis_rainbow");
        CosmeticCatalog.add("watch_tennis_double", "Часы: Теннис доубле", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "watches/tennis_double");
        CosmeticCatalog.add("watch_tennis_black", "Часы: Теннис чёрный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "watches/tennis_black");
        CosmeticCatalog.add("neck_iced_cuban", "Ожерелье: Икед кубан", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "necklaces/iced_cuban");
        CosmeticCatalog.add("neck_rosary", "Ожерелье: Росари", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "necklaces/rosary");
        CosmeticCatalog.add("neck_name_plate", "Ожерелье: Наме плате", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/name_plate");
        CosmeticCatalog.add("neck_usekh", "Ожерелье: Усекх", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "necklaces/usekh");
        CosmeticCatalog.add("neck_magatama", "Ожерелье: Магатама", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "necklaces/magatama");
        CosmeticCatalog.add("neck_locket", "Ожерелье: Локкет", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/locket");
        CosmeticCatalog.add("neck_claw_chain", "Ожерелье: Клав цепочка", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "necklaces/claw_chain");
        CosmeticCatalog.add("neck_pearl_bow", "Ожерелье: Жемчужное лук", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "necklaces/pearl_bow");
        CosmeticCatalog.add("char_cowboy_gunslinger", "Персонаж: Ковбойский гунслингер", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/cowboy_gunslinger");
        CosmeticCatalog.add("char_viking_jarl", "Персонаж: Викинг ярл", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/viking_jarl");
        CosmeticCatalog.add("char_egyptian_pharaoh", "Персонаж: Египтиан пхараох", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/egyptian_pharaoh");
        CosmeticCatalog.add("char_arctic_explorer", "Персонаж: Арктический исследовательский", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/arctic_explorer");
        CosmeticCatalog.add("char_mad_scientist", "Персонаж: Мад скиентист", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/mad_scientist");
        CosmeticCatalog.add("char_jester_harlequin", "Персонаж: Шут харлекуин", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/jester_harlequin");
        CosmeticCatalog.add("char_netrunner", "Персонаж: Нетруннер", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/netrunner");
        CosmeticCatalog.add("char_templar_crusader", "Персонаж: Темплар крусадер", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/templar_crusader");
        CosmeticCatalog.add("char_jaguar_warrior", "Персонаж: Джагуар воин", "Персонаж для вашего образа. Легендарная редкость.", Slot.CHARACTER, Rarity.LEGENDARY, "characters/jaguar_warrior");
        CosmeticCatalog.add("char_ghost_bride", "Персонаж: Призрачный бриде", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/ghost_bride");
        CosmeticCatalog.add("char_lava_golem", "Персонаж: Лава голем", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/lava_golem");
        CosmeticCatalog.add("char_beekeeper", "Персонаж: Беекеепер", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/beekeeper");
        CosmeticCatalog.add("char_fallen_angel", "Персонаж: Падший ангельские", "Персонаж для вашего образа. Мифическая редкость.", Slot.CHARACTER, Rarity.MYTHIC, "characters/fallen_angel");
        CosmeticCatalog.add("char_idol_singer", "Персонаж: Идол сингер", "Персонаж для вашего образа. Эпическая редкость.", Slot.CHARACTER, Rarity.EPIC, "characters/idol_singer");
        CosmeticCatalog.add("char_firefighter", "Персонаж: Фирефигхтер", "Персонаж для вашего образа. Редкая редкость.", Slot.CHARACTER, Rarity.RARE, "characters/firefighter");
        CosmeticCatalog.add("weapon_crossguard_saber", "Оружие: Кроссгуард сабля", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/crossguard_saber");
        CosmeticCatalog.add("weapon_obsidian_greatsword", "Оружие: Обсидиановый греатсворд", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/obsidian_greatsword");
        CosmeticCatalog.add("weapon_sakura_wakizashi", "Оружие: Сакура вакизасхи", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/sakura_wakizashi");
        CosmeticCatalog.add("weapon_labrys", "Оружие: Лабрис", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/labrys");
        CosmeticCatalog.add("weapon_glacier_axe", "Оружие: Ледник топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/glacier_axe");
        CosmeticCatalog.add("weapon_chainsaw_axe", "Оружие: Кхаинсав топор", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/chainsaw_axe");
        CosmeticCatalog.add("weapon_bone_bow", "Оружие: Боне лук", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bone_bow");
        CosmeticCatalog.add("weapon_solar_bow", "Оружие: Солнечный лук", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/solar_bow");
        CosmeticCatalog.add("weapon_compound_bow", "Оружие: Компоунд лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/compound_bow");
        CosmeticCatalog.add("weapon_meteor_flail", "Оружие: Метеор цеп", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/meteor_flail");
        CosmeticCatalog.add("weapon_rune_warhammer", "Оружие: Руна вархаммер", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/rune_warhammer");
        CosmeticCatalog.add("weapon_jester_mace", "Оружие: Шут булава", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/jester_mace");
        CosmeticCatalog.add("weapon_naginata", "Оружие: Нагината", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/naginata");
        CosmeticCatalog.add("weapon_lightning_javelin", "Оружие: Лигхтнинг джавелин", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/lightning_javelin");
        CosmeticCatalog.add("weapon_bamboo_spear", "Оружие: Бамбоо копьё", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bamboo_spear");
        CosmeticCatalog.add("head_bogatyr_shelom", "Головной убор: Богатир схелом", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/bogatyr_shelom");
        CosmeticCatalog.add("body_bogatyr_kolchuga", "Куртка: Богатир колкхуга", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/bogatyr_kolchuga");
        CosmeticCatalog.add("legs_bogatyr_sapogi", "Штаны: Богатир сапоги", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/bogatyr_sapogi");
        CosmeticCatalog.add("head_pharaoh_nemes", "Головной убор: Пхараох немес", "Головной аксессуар для вашего образа. Мифическая редкость.", Slot.HEAD, Rarity.MYTHIC, "clothing/pharaoh_nemes");
        CosmeticCatalog.add("body_pharaoh_usekh", "Куртка: Пхараох усекх", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/pharaoh_usekh");
        CosmeticCatalog.add("legs_pharaoh_shendyt", "Штаны: Пхараох схендит", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/pharaoh_shendyt");
        CosmeticCatalog.add("head_steam_aviator", "Головной убор: Стеам авиатор", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/steam_aviator");
        CosmeticCatalog.add("body_steam_greatcoat", "Куртка: Стеам греаткоат", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/steam_greatcoat");
        CosmeticCatalog.add("legs_steam_boots", "Штаны: Стеам сапоги", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/steam_boots");
        CosmeticCatalog.add("back_steam_boiler", "Аксессуар на спину: Стеам боилер", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "clothing/steam_boiler");
        CosmeticCatalog.add("head_plague_beak", "Головной убор: Чумной беак", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/plague_beak");
        CosmeticCatalog.add("body_plague_coat", "Куртка: Чумной пальто", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/plague_coat");
        CosmeticCatalog.add("legs_plague_boots", "Штаны: Чумной сапоги", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/plague_boots");
        CosmeticCatalog.add("back_plague_satchel", "Аксессуар на спину: Чумной сумка", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/plague_satchel");
        CosmeticCatalog.add("head_hoplite_corinthian", "Головной убор: Гоплит коринтхиан", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/hoplite_corinthian");
        CosmeticCatalog.add("body_hoplite_cuirass", "Куртка: Гоплит куирасс", "Куртка для вашего образа. Легендарная редкость.", Slot.BODY, Rarity.LEGENDARY, "clothing/hoplite_cuirass");
        CosmeticCatalog.add("legs_hoplite_greaves", "Штаны: Гоплит поножи", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/hoplite_greaves");
        CosmeticCatalog.add("back_hoplite_aspis", "Аксессуар на спину: Гоплит аспис", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/hoplite_aspis");
        CosmeticCatalog.add("head_tuareg_tagelmust", "Головной убор: Туарег тагелмуст", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/tuareg_tagelmust");
        CosmeticCatalog.add("body_tuareg_robe", "Куртка: Туарег мантия", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/tuareg_robe");
        CosmeticCatalog.add("legs_tuareg_sirwal", "Штаны: Туарег сирвал", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/tuareg_sirwal");
        CosmeticCatalog.add("head_racer_helmet", "Головной убор: Ракер шлем", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/racer_helmet");
        CosmeticCatalog.add("body_racer_suit", "Куртка: Ракер костюм", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/racer_suit");
        CosmeticCatalog.add("legs_racer_boots", "Штаны: Ракер сапоги", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/racer_boots");
        CosmeticCatalog.add("head_mecha_helm", "Головной убор: Мекха шлем", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/mecha_helm");
        CosmeticCatalog.add("body_mecha_chest", "Куртка: Мекха кхест", "Куртка для вашего образа. Мифическая редкость.", Slot.BODY, Rarity.MYTHIC, "clothing/mecha_chest");
        CosmeticCatalog.add("legs_mecha_legs", "Штаны: Мекха Штаны", "Штаны для вашего образа. Легендарная редкость.", Slot.LEGS, Rarity.LEGENDARY, "clothing/mecha_legs");
        CosmeticCatalog.add("back_mecha_thrusters", "Аксессуар на спину: Мекха тхрустерс", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "clothing/mecha_thrusters");
        CosmeticCatalog.add("head_diver_helmet", "Головной убор: Дивер шлем", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/diver_helmet");
        CosmeticCatalog.add("body_diver_suit", "Куртка: Дивер костюм", "Куртка для вашего образа. Эпическая редкость.", Slot.BODY, Rarity.EPIC, "clothing/diver_suit");
        CosmeticCatalog.add("legs_diver_boots", "Штаны: Дивер сапоги", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/diver_boots");
        CosmeticCatalog.add("back_diver_tanks", "Аксессуар на спину: Дивер танкс", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/diver_tanks");
        CosmeticCatalog.add("body_hawaiian_shirt", "Куртка: Хаваииан рубашка", "Куртка для вашего образа. Обычная редкость.", Slot.BODY, Rarity.COMMON, "clothing/hawaiian_shirt");
        CosmeticCatalog.add("body_bard_doublet", "Куртка: Бард доублет", "Куртка для вашего образа. Редкая редкость.", Slot.BODY, Rarity.RARE, "clothing/bard_doublet");
        CosmeticCatalog.add("body_yellow_raincoat", "Куртка: Жёлтый раинкоат", "Куртка для вашего образа. Обычная редкость.", Slot.BODY, Rarity.COMMON, "clothing/yellow_raincoat");
        CosmeticCatalog.add("body_lab_coat", "Куртка: Лаб пальто", "Куртка для вашего образа. Редкая редкость.", Slot.BODY, Rarity.RARE, "clothing/lab_coat");
        CosmeticCatalog.add("legs_muay_thai", "Штаны: Муаи тхаи", "Штаны для вашего образа. Обычная редкость.", Slot.LEGS, Rarity.COMMON, "clothing/muay_thai");
        CosmeticCatalog.add("legs_goth_platforms", "Штаны: Готх платформс", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/goth_platforms");
        CosmeticCatalog.add("legs_ballet_tutu", "Штаны: Баллет туту", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/ballet_tutu");
        CosmeticCatalog.add("legs_rocket_boots", "Штаны: Роккет сапоги", "Штаны для вашего образа. Эпическая редкость.", Slot.LEGS, Rarity.EPIC, "clothing/rocket_boots");
        CosmeticCatalog.add("legs_roller_skates", "Штаны: Роллер скатес", "Штаны для вашего образа. Редкая редкость.", Slot.LEGS, Rarity.RARE, "clothing/roller_skates");
        CosmeticCatalog.add("back_sashimono_banner", "Аксессуар на спину: Сасхимоно баннер", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/sashimono_banner");
        CosmeticCatalog.add("back_coffin", "Аксессуар на спину: Коффин", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/coffin");
        CosmeticCatalog.add("back_holo_halo", "Аксессуар на спину: Холо хало", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/holo_halo");
        CosmeticCatalog.add("back_sapling_pot", "Аксессуар на спину: Саплинг пот", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/sapling_pot");
        CosmeticCatalog.add("back_scroll_case", "Аксессуар на спину: Свиток касе", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "clothing/scroll_case");
        CosmeticCatalog.add("back_void_tendrils", "Аксессуар на спину: Пустота тендрилс", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "clothing/void_tendrils");
        CosmeticCatalog.add("back_boombox", "Аксессуар на спину: Боомбокс", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/boombox");
        CosmeticCatalog.add("weapon_gladius", "Оружие: Гладиус", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/gladius");
        CosmeticCatalog.add("weapon_zweihander", "Оружие: Звеихандер", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/zweihander");
        CosmeticCatalog.add("weapon_sultan_scimitar", "Оружие: Султан ятаган", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/sultan_scimitar");
        CosmeticCatalog.add("weapon_musketeer_rapier", "Оружие: Мускетеер рапира", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/musketeer_rapier");
        CosmeticCatalog.add("weapon_highland_claymore", "Оружие: Хигхланд клаиморе", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/highland_claymore");
        CosmeticCatalog.add("weapon_khopesh", "Оружие: Кхопесх", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/khopesh");
        CosmeticCatalog.add("weapon_flamberge", "Оружие: Фламберге", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/flamberge");
        CosmeticCatalog.add("weapon_void_runeblade", "Оружие: Пустота рунебладе", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/void_runeblade");
        CosmeticCatalog.add("weapon_buster_sword", "Оружие: Бустер меч", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/buster_sword");
        CosmeticCatalog.add("weapon_leaf_blade", "Оружие: Леаф клинок", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/leaf_blade");
        CosmeticCatalog.add("weapon_bone_sword", "Оружие: Боне меч", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bone_sword");
        CosmeticCatalog.add("weapon_jade_dao", "Оружие: Джаде дао", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/jade_dao");
        CosmeticCatalog.add("weapon_holy_avenger", "Оружие: Холи авенгер", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/holy_avenger");
        CosmeticCatalog.add("weapon_prism_sword", "Оружие: Присм меч", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/prism_sword");
        CosmeticCatalog.add("weapon_shotel", "Оружие: Схотел", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/shotel");
        CosmeticCatalog.add("weapon_gunblade", "Оружие: Гунбладе", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/gunblade");
        CosmeticCatalog.add("weapon_candy_cane_sword", "Оружие: Конфета кане меч", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/candy_cane_sword");
        CosmeticCatalog.add("weapon_coral_blade", "Оружие: Корал клинок", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/coral_blade");
        CosmeticCatalog.add("weapon_thunder_nodachi", "Оружие: Гром нодакхи", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/thunder_nodachi");
        CosmeticCatalog.add("weapon_bokken", "Оружие: Боккен", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bokken");
        CosmeticCatalog.add("weapon_serpent_kris", "Оружие: Серпент крис", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/serpent_kris");
        CosmeticCatalog.add("weapon_moonlight_greatsword", "Оружие: Моонлигхт греатсворд", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/moonlight_greatsword");
        CosmeticCatalog.add("weapon_bloodthirster", "Оружие: Блоодтхирстер", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/bloodthirster");
        CosmeticCatalog.add("weapon_pixel_sword", "Оружие: Пиксел меч", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/pixel_sword");
        CosmeticCatalog.add("weapon_clockwork_blade", "Оружие: Клоккворк клинок", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/clockwork_blade");
        CosmeticCatalog.add("weapon_yumi", "Оружие: Иуми", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/yumi");
        CosmeticCatalog.add("weapon_mongol_bow", "Оружие: Монгол лук", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/mongol_bow");
        CosmeticCatalog.add("weapon_yew_longbow", "Оружие: Иев лонгбов", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/yew_longbow");
        CosmeticCatalog.add("weapon_vine_bow", "Оружие: Вине лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/vine_bow");
        CosmeticCatalog.add("weapon_shadow_bow", "Оружие: Теневой лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/shadow_bow");
        CosmeticCatalog.add("weapon_storm_bow", "Оружие: Шторм лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/storm_bow");
        CosmeticCatalog.add("weapon_cupid_bow", "Оружие: Купид лук", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/cupid_bow");
        CosmeticCatalog.add("weapon_tidal_bow", "Оружие: Тидал лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/tidal_bow");
        CosmeticCatalog.add("weapon_ember_bow", "Оружие: Изумрудный лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/ember_bow");
        CosmeticCatalog.add("weapon_scythian_bow", "Оружие: Скитхиан лук", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/scythian_bow");
        CosmeticCatalog.add("weapon_steampunk_bow", "Оружие: Стеампунк лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/steampunk_bow");
        CosmeticCatalog.add("weapon_void_bow", "Оружие: Пустота лук", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/void_bow");
        CosmeticCatalog.add("weapon_moon_bow", "Оружие: Лунный лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/moon_bow");
        CosmeticCatalog.add("weapon_bamboo_bow", "Оружие: Бамбоо лук", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bamboo_bow");
        CosmeticCatalog.add("weapon_antler_bow", "Оружие: Антлер лук", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/antler_bow");
        CosmeticCatalog.add("weapon_serpent_bow", "Оружие: Серпент лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/serpent_bow");
        CosmeticCatalog.add("weapon_rainbow_bow", "Оружие: Радужное лук", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/rainbow_bow");
        CosmeticCatalog.add("weapon_royal_bow", "Оружие: Королевский лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/royal_bow");
        CosmeticCatalog.add("weapon_spider_bow", "Оружие: Спидер лук", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/spider_bow");
        CosmeticCatalog.add("weapon_sakura_bow", "Оружие: Сакура лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/sakura_bow");
        CosmeticCatalog.add("weapon_demon_bow", "Оружие: Демонический лук", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/demon_bow");
        CosmeticCatalog.add("weapon_constellation_bow", "Оружие: Констеллатион лук", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/constellation_bow");
        CosmeticCatalog.add("weapon_wind_bow", "Оружие: Ветер лук", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/wind_bow");
        CosmeticCatalog.add("weapon_obsidian_bow", "Оружие: Обсидиановый лук", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/obsidian_bow");
        CosmeticCatalog.add("weapon_harp_bow", "Оружие: Харп лук", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/harp_bow");
        CosmeticCatalog.add("weapon_shestoper", "Оружие: Схестопер", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/shestoper");
        CosmeticCatalog.add("weapon_hetman_bulava", "Оружие: Хетман булава", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/hetman_bulava");
        CosmeticCatalog.add("weapon_kanabo", "Оружие: Канабо", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/kanabo");
        CosmeticCatalog.add("weapon_macuahuitl", "Оружие: Макуахуитл", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/macuahuitl");
        CosmeticCatalog.add("weapon_caveman_club", "Оружие: Кавеман клуб", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/caveman_club");
        CosmeticCatalog.add("weapon_judge_gavel", "Оружие: Джудге гавел", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/judge_gavel");
        CosmeticCatalog.add("weapon_sledgehammer", "Оружие: Следгехаммер", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/sledgehammer");
        CosmeticCatalog.add("weapon_forge_hammer", "Оружие: Форге молот", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/forge_hammer");
        CosmeticCatalog.add("weapon_holy_censer", "Оружие: Холи кенсер", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/holy_censer");
        CosmeticCatalog.add("weapon_solar_mace", "Оружие: Солнечный булава", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/solar_mace");
        CosmeticCatalog.add("weapon_lollipop_mace", "Оружие: Лоллипоп булава", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/lollipop_mace");
        CosmeticCatalog.add("weapon_anchor_mace", "Оружие: Якорь булава", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/anchor_mace");
        CosmeticCatalog.add("weapon_bell_mace", "Оружие: Колокольчик булава", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/bell_mace");
        CosmeticCatalog.add("weapon_geode_mace", "Оружие: Геоде булава", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/geode_mace");
        CosmeticCatalog.add("weapon_gravity_hammer", "Оружие: Гравити молот", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/gravity_hammer");
        CosmeticCatalog.add("weapon_triple_flail", "Оружие: Трипле цеп", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/triple_flail");
        CosmeticCatalog.add("weapon_tiki_club", "Оружие: Тики клуб", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/tiki_club");
        CosmeticCatalog.add("weapon_void_scepter", "Оружие: Пустота скептер", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/void_scepter");
        CosmeticCatalog.add("weapon_dragon_skull_maul", "Оружие: Дракон скулл молот", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/dragon_skull_maul");
        CosmeticCatalog.add("weapon_bone_club", "Оружие: Боне клуб", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bone_club");
        CosmeticCatalog.add("weapon_royal_scepter", "Оружие: Королевский скептер", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/royal_scepter");
        CosmeticCatalog.add("weapon_urchin_mace", "Оружие: Уркхин булава", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/urchin_mace");
        CosmeticCatalog.add("weapon_clock_hammer", "Оружие: Клокк молот", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/clock_hammer");
        CosmeticCatalog.add("weapon_mushroom_mace", "Оружие: Грибной булава", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/mushroom_mace");
        CosmeticCatalog.add("weapon_brazier_mace", "Оружие: Бразиер булава", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/brazier_mace");
        CosmeticCatalog.add("head_artist_beret", "Головной убор: Артист берет", "Головной аксессуар для вашего образа. Обычная редкость.", Slot.HEAD, Rarity.COMMON, "clothing/artist_beret");
        CosmeticCatalog.add("head_chef_toque", "Головной убор: Повар токуе", "Головной аксессуар для вашего образа. Обычная редкость.", Slot.HEAD, Rarity.COMMON, "clothing/chef_toque");
        CosmeticCatalog.add("head_firefighter_helmet", "Головной убор: Фирефигхтер шлем", "Головной аксессуар для вашего образа. Редкая редкость.", Slot.HEAD, Rarity.RARE, "clothing/firefighter_helmet");
        CosmeticCatalog.add("head_pumpkin_lantern", "Головной убор: Тыквенный фонарь", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/pumpkin_lantern");
        CosmeticCatalog.add("head_frog_hat", "Головной убор: Фрог шляпа", "Головной аксессуар для вашего образа. Обычная редкость.", Slot.HEAD, Rarity.COMMON, "clothing/frog_hat");
        CosmeticCatalog.add("head_mariachi_sombrero", "Головной убор: Мариакхи сомбреро", "Головной аксессуар для вашего образа. Редкая редкость.", Slot.HEAD, Rarity.RARE, "clothing/mariachi_sombrero");
        CosmeticCatalog.add("head_seraph_halo", "Головной убор: Серапх хало", "Головной аксессуар для вашего образа. Мифическая редкость.", Slot.HEAD, Rarity.MYTHIC, "clothing/seraph_halo");
        CosmeticCatalog.add("head_deerstalker", "Головной убор: Деерсталкер", "Головной аксессуар для вашего образа. Обычная редкость.", Slot.HEAD, Rarity.COMMON, "clothing/deerstalker");
        CosmeticCatalog.add("head_kitsune_mask", "Головной убор: Кицунэ маска", "Головной аксессуар для вашего образа. Эпическая редкость.", Slot.HEAD, Rarity.EPIC, "clothing/kitsune_mask");
        CosmeticCatalog.add("head_maharaja_turban", "Головной убор: Махараджа турбан", "Головной аксессуар для вашего образа. Легендарная редкость.", Slot.HEAD, Rarity.LEGENDARY, "clothing/maharaja_turban");
        CosmeticCatalog.add("head_amanita_cap", "Головной убор: Аманита колпак", "Головной аксессуар для вашего образа. Редкая редкость.", Slot.HEAD, Rarity.RARE, "clothing/amanita_cap");
        CosmeticCatalog.add("head_graduation_cap", "Головной убор: Градуатион колпак", "Головной аксессуар для вашего образа. Обычная редкость.", Slot.HEAD, Rarity.COMMON, "clothing/graduation_cap");
        CosmeticCatalog.add("back_monarch_wings", "Аксессуар на спину: Монаркх крылья", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/monarch_wings");
        CosmeticCatalog.add("back_teddy_backpack", "Аксессуар на спину: Плюшевый рюкзак", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "clothing/teddy_backpack");
        CosmeticCatalog.add("back_turtle_shell", "Аксессуар на спину: Черепаха схелл", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/turtle_shell");
        CosmeticCatalog.add("back_skateboard", "Аксессуар на спину: Скатебоард", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "clothing/skateboard");
        CosmeticCatalog.add("back_surfboard", "Аксессуар на спину: Сурфбоард", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "clothing/surfboard");
        CosmeticCatalog.add("back_greatsword_sheath", "Аксессуар на спину: Греатсворд схеатх", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "clothing/greatsword_sheath");
        CosmeticCatalog.add("back_clockwork_key", "Аксессуар на спину: Клоккворк кеи", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/clockwork_key");
        CosmeticCatalog.add("back_phoenix_wings", "Аксессуар на спину: Феникс крылья", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "clothing/phoenix_wings");
        CosmeticCatalog.add("back_flower_basket", "Аксессуар на спину: Фловер баскет", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "clothing/flower_basket");
        CosmeticCatalog.add("cape_capelet", "Плащ: Капелет", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/capelet");
        CosmeticCatalog.add("cape_ranger_hood", "Плащ: Следопыт капюшон", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/ranger_hood");
        CosmeticCatalog.add("cape_tattered_wraith", "Плащ: Таттеред призрак", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/tattered_wraith");
        CosmeticCatalog.add("cape_quetzal", "Плащ: Куетзал", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/quetzal");
        CosmeticCatalog.add("cape_hero", "Плащ: Херо", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/hero");
        CosmeticCatalog.add("cape_matador", "Плащ: Матадор", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/matador");
        CosmeticCatalog.add("cape_opera", "Плащ: Опера", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/opera");
        CosmeticCatalog.add("cape_mino", "Плащ: Мино", "Плащ для вашего образа. Обычная редкость.", Slot.CAPE, Rarity.COMMON, "capes/mino");
        CosmeticCatalog.add("cape_stained_glass", "Плащ: Стаинед гласс", "Плащ для вашего образа. Мифическая редкость.", Slot.CAPE, Rarity.MYTHIC, "capes/stained_glass");
        CosmeticCatalog.add("cape_waterfall", "Плащ: Ватерфалл", "Плащ для вашего образа. Мифическая редкость.", Slot.CAPE, Rarity.MYTHIC, "capes/waterfall");
        CosmeticCatalog.add("cape_ghillie", "Плащ: Гхиллие", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/ghillie");
        CosmeticCatalog.add("cape_lamellar", "Плащ: Ламеллар", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/lamellar");
        CosmeticCatalog.add("cape_bat", "Плащ: Бат", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/bat");
        CosmeticCatalog.add("cape_kasaya", "Плащ: Касаиа", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/kasaya");
        CosmeticCatalog.add("cape_origami", "Плащ: Оригами", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/origami");
        CosmeticCatalog.add("cape_jellyfish", "Плащ: Джеллифисх", "Плащ для вашего образа. Мифическая редкость.", Slot.CAPE, Rarity.MYTHIC, "capes/jellyfish");
        CosmeticCatalog.add("cape_sail", "Плащ: Саил", "Плащ для вашего образа. Редкая редкость.", Slot.CAPE, Rarity.RARE, "capes/sail");
        CosmeticCatalog.add("cape_highwayman", "Плащ: Хигхваиман", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/highwayman");
        CosmeticCatalog.add("cape_horo", "Плащ: Хоро", "Плащ для вашего образа. Легендарная редкость.", Slot.CAPE, Rarity.LEGENDARY, "capes/horo");
        CosmeticCatalog.add("cape_cloud", "Плащ: Облачный", "Плащ для вашего образа. Эпическая редкость.", Slot.CAPE, Rarity.EPIC, "capes/cloud");
        CosmeticCatalog.add("weapon_tomahawk", "Оружие: Томахавк", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/tomahawk");
        CosmeticCatalog.add("weapon_executioner_axe", "Оружие: Ексекутионер топор", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/executioner_axe");
        CosmeticCatalog.add("weapon_fire_axe", "Оружие: Огненный топор", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/fire_axe");
        CosmeticCatalog.add("weapon_dwarven_axe", "Оружие: Дварвен топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/dwarven_axe");
        CosmeticCatalog.add("weapon_crescent_axe", "Оружие: Крескент топор", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/crescent_axe");
        CosmeticCatalog.add("weapon_bardiche", "Оружие: Бардикхе", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/bardiche");
        CosmeticCatalog.add("weapon_butcher_cleaver", "Оружие: Буткхер клеавер", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/butcher_cleaver");
        CosmeticCatalog.add("weapon_shark_tooth_axe", "Оружие: Схарк тоотх топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/shark_tooth_axe");
        CosmeticCatalog.add("weapon_stone_axe", "Оружие: Стоне топор", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/stone_axe");
        CosmeticCatalog.add("weapon_stormbreaker", "Оружие: Стормбреакер", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/stormbreaker");
        CosmeticCatalog.add("weapon_lumberjack_axe", "Оружие: Лумберджакк топор", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/lumberjack_axe");
        CosmeticCatalog.add("weapon_jade_dragon_axe", "Оружие: Джаде дракон топор", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/jade_dragon_axe");
        CosmeticCatalog.add("weapon_amethyst_axe", "Оружие: Аметхист топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/amethyst_axe");
        CosmeticCatalog.add("weapon_soul_reaver", "Оружие: Соул реавер", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/soul_reaver");
        CosmeticCatalog.add("weapon_epsilon_axe", "Оружие: Епсилон топор", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/epsilon_axe");
        CosmeticCatalog.add("weapon_plasma_axe", "Оружие: Пласма топор", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/plasma_axe");
        CosmeticCatalog.add("weapon_guitar_axe", "Оружие: Гуитар топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/guitar_axe");
        CosmeticCatalog.add("weapon_sunforge_axe", "Оружие: Сунфорге топор", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/sunforge_axe");
        CosmeticCatalog.add("weapon_bat_wing_axe", "Оружие: Бат винг топор", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/bat_wing_axe");
        CosmeticCatalog.add("weapon_celtic_axe", "Оружие: Келтик топор", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/celtic_axe");
        CosmeticCatalog.add("weapon_root_axe", "Оружие: Роот топор", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/root_axe");
        CosmeticCatalog.add("weapon_pumpkin_axe", "Оружие: Тыквенный топор", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/pumpkin_axe");
        CosmeticCatalog.add("weapon_masakari", "Оружие: Масакари", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/masakari");
        CosmeticCatalog.add("weapon_rift_axe", "Оружие: Рифт топор", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/rift_axe");
        CosmeticCatalog.add("weapon_ice_axe", "Оружие: Ледяной топор", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/ice_axe");
        CosmeticCatalog.add("weapon_dory", "Оружие: Дори", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/dory");
        CosmeticCatalog.add("weapon_assegai", "Оружие: Ассегаи", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/assegai");
        CosmeticCatalog.add("weapon_guandao", "Оружие: Гуандао", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/guandao");
        CosmeticCatalog.add("weapon_glaive", "Оружие: Глефа", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/glaive");
        CosmeticCatalog.add("weapon_partisan", "Оружие: Партисан", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/partisan");
        CosmeticCatalog.add("weapon_hades_bident", "Оружие: Хадес бидент", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/hades_bident");
        CosmeticCatalog.add("weapon_war_scythe", "Оружие: Вар коса", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/war_scythe");
        CosmeticCatalog.add("weapon_jumonji_yari", "Оружие: Джумонджи иари", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/jumonji_yari");
        CosmeticCatalog.add("weapon_harpoon", "Оружие: Харпоон", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/harpoon");
        CosmeticCatalog.add("weapon_pitchfork", "Оружие: Питкхфорк", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/pitchfork");
        CosmeticCatalog.add("weapon_gungnir", "Оружие: Гунгнир", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/gungnir");
        CosmeticCatalog.add("weapon_holy_lance", "Оружие: Холи копьё", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/holy_lance");
        CosmeticCatalog.add("weapon_glacier_spike", "Оружие: Ледник спике", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/glacier_spike");
        CosmeticCatalog.add("weapon_plasma_lance", "Оружие: Пласма копьё", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/plasma_lance");
        CosmeticCatalog.add("weapon_bone_spear", "Оружие: Боне копьё", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/bone_spear");
        CosmeticCatalog.add("weapon_serpent_spear", "Оружие: Серпент копьё", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/serpent_spear");
        CosmeticCatalog.add("weapon_lotus_spear", "Оружие: Лотус копьё", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/lotus_spear");
        CosmeticCatalog.add("weapon_feather_spear", "Оружие: Феатхер копьё", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/feather_spear");
        CosmeticCatalog.add("weapon_void_spear", "Оружие: Пустота копьё", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/void_spear");
        CosmeticCatalog.add("weapon_banner_spear", "Оружие: Баннер копьё", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/banner_spear");
        CosmeticCatalog.add("weapon_demon_trident", "Оружие: Демонический трезубец", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/demon_trident");
        CosmeticCatalog.add("weapon_moon_halberd", "Оружие: Лунный алебарда", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/moon_halberd");
        CosmeticCatalog.add("weapon_lantern_spear", "Оружие: Фонарь копьё", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/lantern_spear");
        CosmeticCatalog.add("weapon_crystal_spire", "Оружие: Кристальный спире", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/crystal_spire");
        CosmeticCatalog.add("weapon_drill_lance", "Оружие: Дрилл копьё", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/drill_lance");
        CosmeticCatalog.add("weapon_xbow_inferno", "Оружие: Арбалет инферно", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_inferno");
        CosmeticCatalog.add("weapon_xbow_frost", "Оружие: Арбалет морозный", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_frost");
        CosmeticCatalog.add("weapon_xbow_void", "Оружие: Арбалет пустота", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/xbow_void");
        CosmeticCatalog.add("weapon_xbow_crown", "Оружие: Арбалет корона", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_crown");
        CosmeticCatalog.add("weapon_xbow_emerald", "Оружие: Арбалет изумрудный", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_emerald");
        CosmeticCatalog.add("weapon_xbow_amethyst", "Оружие: Арбалет аметхист", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_amethyst");
        CosmeticCatalog.add("weapon_xbow_storm", "Оружие: Арбалет шторм", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_storm");
        CosmeticCatalog.add("weapon_xbow_abyss", "Оружие: Арбалет бездна", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_abyss");
        CosmeticCatalog.add("weapon_xbow_sakura", "Оружие: Арбалет сакура", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_sakura");
        CosmeticCatalog.add("weapon_xbow_neon", "Оружие: Арбалет неоновый", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_neon");
        CosmeticCatalog.add("weapon_xbow_cogwork", "Оружие: Арбалет когворк", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_cogwork");
        CosmeticCatalog.add("weapon_xbow_bone", "Оружие: Арбалет боне", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_bone");
        CosmeticCatalog.add("weapon_xbow_blood", "Оружие: Арбалет блоод", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_blood");
        CosmeticCatalog.add("weapon_xbow_sun", "Оружие: Арбалет солнечное", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_sun");
        CosmeticCatalog.add("weapon_xbow_moon", "Оружие: Арбалет лунный", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_moon");
        CosmeticCatalog.add("weapon_xbow_nether", "Оружие: Арбалет нижнего мира", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_nether");
        CosmeticCatalog.add("weapon_xbow_ender", "Оружие: Арбалет эндер", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_ender");
        CosmeticCatalog.add("weapon_xbow_candy", "Оружие: Арбалет конфета", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_candy");
        CosmeticCatalog.add("weapon_xbow_toxin", "Оружие: Арбалет токсин", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_toxin");
        CosmeticCatalog.add("weapon_xbow_jungle", "Оружие: Арбалет джунгле", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/xbow_jungle");
        CosmeticCatalog.add("weapon_xbow_pharaoh", "Оружие: Арбалет пхараох", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_pharaoh");
        CosmeticCatalog.add("weapon_xbow_rune", "Оружие: Арбалет руна", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_rune");
        CosmeticCatalog.add("weapon_xbow_galaxy", "Оружие: Арбалет галактика", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/xbow_galaxy");
        CosmeticCatalog.add("weapon_xbow_obsidian", "Оружие: Арбалет обсидиановый", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_obsidian");
        CosmeticCatalog.add("weapon_xbow_prismarine", "Оружие: Арбалет присмарине", "Оружие для вашего образа. Редкая редкость.", Slot.WEAPON, Rarity.RARE, "weapons/xbow_prismarine");
        CosmeticCatalog.add("weapon_xbow_dragon", "Оружие: Арбалет дракон", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/xbow_dragon");
        CosmeticCatalog.add("weapon_xbow_angel", "Оружие: Арбалет ангельские", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_angel");
        CosmeticCatalog.add("weapon_xbow_demon", "Оружие: Арбалет демонический", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_demon");
        CosmeticCatalog.add("weapon_xbow_ruby", "Оружие: Арбалет рубиновый", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_ruby");
        CosmeticCatalog.add("weapon_xbow_sapphire", "Оружие: Арбалет сапфировый", "Оружие для вашего образа. Эпическая редкость.", Slot.WEAPON, Rarity.EPIC, "weapons/xbow_sapphire");
        CosmeticCatalog.add("weapon_xbow_copper", "Оружие: Арбалет медное", "Оружие для вашего образа. Обычная редкость.", Slot.WEAPON, Rarity.COMMON, "weapons/xbow_copper");
        CosmeticCatalog.add("weapon_xbow_glitch", "Оружие: Арбалет глитч", "Оружие для вашего образа. Мифическая редкость.", Slot.WEAPON, Rarity.MYTHIC, "weapons/xbow_glitch");
        CosmeticCatalog.add("weapon_xbow_rainbow", "Оружие: Арбалет радужное", "Оружие для вашего образа. Легендарная редкость.", Slot.WEAPON, Rarity.LEGENDARY, "weapons/xbow_rainbow");
        CosmeticCatalog.add("item_gapple_inferno", "Предмет: Золотое яблоко инферно", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_inferno");
        CosmeticCatalog.add("item_gapple_frost", "Предмет: Золотое яблоко морозный", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_frost");
        CosmeticCatalog.add("item_gapple_void", "Предмет: Золотое яблоко пустота", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/gapple_void");
        CosmeticCatalog.add("item_gapple_crown", "Предмет: Золотое яблоко корона", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_crown");
        CosmeticCatalog.add("item_gapple_emerald", "Предмет: Золотое яблоко изумрудный", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_emerald");
        CosmeticCatalog.add("item_gapple_amethyst", "Предмет: Золотое яблоко аметхист", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_amethyst");
        CosmeticCatalog.add("item_gapple_storm", "Предмет: Золотое яблоко шторм", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_storm");
        CosmeticCatalog.add("item_gapple_abyss", "Предмет: Золотое яблоко бездна", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_abyss");
        CosmeticCatalog.add("item_gapple_sakura", "Предмет: Золотое яблоко сакура", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_sakura");
        CosmeticCatalog.add("item_gapple_neon", "Предмет: Золотое яблоко неоновый", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_neon");
        CosmeticCatalog.add("item_gapple_cogwork", "Предмет: Золотое яблоко когворк", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_cogwork");
        CosmeticCatalog.add("item_gapple_bone", "Предмет: Золотое яблоко боне", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_bone");
        CosmeticCatalog.add("item_gapple_blood", "Предмет: Золотое яблоко блоод", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_blood");
        CosmeticCatalog.add("item_gapple_sun", "Предмет: Золотое яблоко солнечное", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_sun");
        CosmeticCatalog.add("item_gapple_moon", "Предмет: Золотое яблоко лунный", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_moon");
        CosmeticCatalog.add("item_gapple_nether", "Предмет: Золотое яблоко нижнего мира", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_nether");
        CosmeticCatalog.add("item_gapple_ender", "Предмет: Золотое яблоко эндер", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_ender");
        CosmeticCatalog.add("item_gapple_candy", "Предмет: Золотое яблоко конфета", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_candy");
        CosmeticCatalog.add("item_gapple_toxin", "Предмет: Золотое яблоко токсин", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_toxin");
        CosmeticCatalog.add("item_gapple_jungle", "Предмет: Золотое яблоко джунгле", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_jungle");
        CosmeticCatalog.add("item_gapple_pharaoh", "Предмет: Золотое яблоко пхараох", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_pharaoh");
        CosmeticCatalog.add("item_gapple_rune", "Предмет: Золотое яблоко руна", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_rune");
        CosmeticCatalog.add("item_gapple_galaxy", "Предмет: Золотое яблоко галактика", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/gapple_galaxy");
        CosmeticCatalog.add("item_gapple_obsidian", "Предмет: Золотое яблоко обсидиановый", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_obsidian");
        CosmeticCatalog.add("item_gapple_prismarine", "Предмет: Золотое яблоко присмарине", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_prismarine");
        CosmeticCatalog.add("item_gapple_dragon", "Предмет: Золотое яблоко дракон", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/gapple_dragon");
        CosmeticCatalog.add("item_gapple_angel", "Предмет: Золотое яблоко ангельские", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_angel");
        CosmeticCatalog.add("item_gapple_demon", "Предмет: Золотое яблоко демонический", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_demon");
        CosmeticCatalog.add("item_gapple_ruby", "Предмет: Золотое яблоко рубиновый", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_ruby");
        CosmeticCatalog.add("item_gapple_sapphire", "Предмет: Золотое яблоко сапфировый", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/gapple_sapphire");
        CosmeticCatalog.add("item_gapple_copper", "Предмет: Золотое яблоко медное", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/gapple_copper");
        CosmeticCatalog.add("item_gapple_glitch", "Предмет: Золотое яблоко глитч", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/gapple_glitch");
        CosmeticCatalog.add("item_gapple_rainbow", "Предмет: Золотое яблоко радужное", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/gapple_rainbow");
        CosmeticCatalog.add("item_egapple_inferno", "Предмет: Зачарованное яблоко инферно", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_inferno");
        CosmeticCatalog.add("item_egapple_frost", "Предмет: Зачарованное яблоко морозный", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_frost");
        CosmeticCatalog.add("item_egapple_void", "Предмет: Зачарованное яблоко пустота", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_void");
        CosmeticCatalog.add("item_egapple_crown", "Предмет: Зачарованное яблоко корона", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_crown");
        CosmeticCatalog.add("item_egapple_emerald", "Предмет: Зачарованное яблоко изумрудный", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_emerald");
        CosmeticCatalog.add("item_egapple_amethyst", "Предмет: Зачарованное яблоко аметхист", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_amethyst");
        CosmeticCatalog.add("item_egapple_storm", "Предмет: Зачарованное яблоко шторм", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_storm");
        CosmeticCatalog.add("item_egapple_abyss", "Предмет: Зачарованное яблоко бездна", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_abyss");
        CosmeticCatalog.add("item_egapple_sakura", "Предмет: Зачарованное яблоко сакура", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_sakura");
        CosmeticCatalog.add("item_egapple_neon", "Предмет: Зачарованное яблоко неоновый", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_neon");
        CosmeticCatalog.add("item_egapple_cogwork", "Предмет: Зачарованное яблоко когворк", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_cogwork");
        CosmeticCatalog.add("item_egapple_bone", "Предмет: Зачарованное яблоко боне", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_bone");
        CosmeticCatalog.add("item_egapple_blood", "Предмет: Зачарованное яблоко блоод", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_blood");
        CosmeticCatalog.add("item_egapple_sun", "Предмет: Зачарованное яблоко солнечное", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_sun");
        CosmeticCatalog.add("item_egapple_moon", "Предмет: Зачарованное яблоко лунный", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_moon");
        CosmeticCatalog.add("item_egapple_nether", "Предмет: Зачарованное яблоко нижнего мира", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_nether");
        CosmeticCatalog.add("item_egapple_ender", "Предмет: Зачарованное яблоко эндер", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_ender");
        CosmeticCatalog.add("item_egapple_candy", "Предмет: Зачарованное яблоко конфета", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_candy");
        CosmeticCatalog.add("item_egapple_toxin", "Предмет: Зачарованное яблоко токсин", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_toxin");
        CosmeticCatalog.add("item_egapple_jungle", "Предмет: Зачарованное яблоко джунгле", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/egapple_jungle");
        CosmeticCatalog.add("item_egapple_pharaoh", "Предмет: Зачарованное яблоко пхараох", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_pharaoh");
        CosmeticCatalog.add("item_egapple_rune", "Предмет: Зачарованное яблоко руна", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_rune");
        CosmeticCatalog.add("item_egapple_galaxy", "Предмет: Зачарованное яблоко галактика", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_galaxy");
        CosmeticCatalog.add("item_egapple_obsidian", "Предмет: Зачарованное яблоко обсидиановый", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_obsidian");
        CosmeticCatalog.add("item_egapple_prismarine", "Предмет: Зачарованное яблоко присмарине", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/egapple_prismarine");
        CosmeticCatalog.add("item_egapple_dragon", "Предмет: Зачарованное яблоко дракон", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_dragon");
        CosmeticCatalog.add("item_egapple_angel", "Предмет: Зачарованное яблоко ангельские", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_angel");
        CosmeticCatalog.add("item_egapple_demon", "Предмет: Зачарованное яблоко демонический", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_demon");
        CosmeticCatalog.add("item_egapple_ruby", "Предмет: Зачарованное яблоко рубиновый", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_ruby");
        CosmeticCatalog.add("item_egapple_sapphire", "Предмет: Зачарованное яблоко сапфировый", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/egapple_sapphire");
        CosmeticCatalog.add("item_egapple_copper", "Предмет: Зачарованное яблоко медное", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/egapple_copper");
        CosmeticCatalog.add("item_egapple_glitch", "Предмет: Зачарованное яблоко глитч", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_glitch");
        CosmeticCatalog.add("item_egapple_rainbow", "Предмет: Зачарованное яблоко радужное", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/egapple_rainbow");
        CosmeticCatalog.add("item_totem_inferno", "Предмет: Тотем инферно", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_inferno");
        CosmeticCatalog.add("item_totem_frost", "Предмет: Тотем морозный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_frost");
        CosmeticCatalog.add("item_totem_void", "Предмет: Тотем пустота", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/totem_void");
        CosmeticCatalog.add("item_totem_crown", "Предмет: Тотем корона", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_crown");
        CosmeticCatalog.add("item_totem_emerald", "Предмет: Тотем изумрудный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_emerald");
        CosmeticCatalog.add("item_totem_amethyst", "Предмет: Тотем аметхист", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_amethyst");
        CosmeticCatalog.add("item_totem_storm", "Предмет: Тотем шторм", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_storm");
        CosmeticCatalog.add("item_totem_abyss", "Предмет: Тотем бездна", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_abyss");
        CosmeticCatalog.add("item_totem_sakura", "Предмет: Тотем сакура", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_sakura");
        CosmeticCatalog.add("item_totem_neon", "Предмет: Тотем неоновый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_neon");
        CosmeticCatalog.add("item_totem_cogwork", "Предмет: Тотем когворк", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_cogwork");
        CosmeticCatalog.add("item_totem_bone", "Предмет: Тотем боне", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_bone");
        CosmeticCatalog.add("item_totem_blood", "Предмет: Тотем блоод", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_blood");
        CosmeticCatalog.add("item_totem_sun", "Предмет: Тотем солнечное", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_sun");
        CosmeticCatalog.add("item_totem_moon", "Предмет: Тотем лунный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_moon");
        CosmeticCatalog.add("item_totem_nether", "Предмет: Тотем нижнего мира", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_nether");
        CosmeticCatalog.add("item_totem_ender", "Предмет: Тотем эндер", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_ender");
        CosmeticCatalog.add("item_totem_candy", "Предмет: Тотем конфета", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_candy");
        CosmeticCatalog.add("item_totem_toxin", "Предмет: Тотем токсин", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_toxin");
        CosmeticCatalog.add("item_totem_jungle", "Предмет: Тотем джунгле", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/totem_jungle");
        CosmeticCatalog.add("item_totem_pharaoh", "Предмет: Тотем пхараох", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_pharaoh");
        CosmeticCatalog.add("item_totem_rune", "Предмет: Тотем руна", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_rune");
        CosmeticCatalog.add("item_totem_galaxy", "Предмет: Тотем галактика", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/totem_galaxy");
        CosmeticCatalog.add("item_totem_obsidian", "Предмет: Тотем обсидиановый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_obsidian");
        CosmeticCatalog.add("item_totem_prismarine", "Предмет: Тотем присмарине", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/totem_prismarine");
        CosmeticCatalog.add("item_totem_dragon", "Предмет: Тотем дракон", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/totem_dragon");
        CosmeticCatalog.add("item_totem_angel", "Предмет: Тотем ангельские", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_angel");
        CosmeticCatalog.add("item_totem_demon", "Предмет: Тотем демонический", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_demon");
        CosmeticCatalog.add("item_totem_ruby", "Предмет: Тотем рубиновый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_ruby");
        CosmeticCatalog.add("item_totem_sapphire", "Предмет: Тотем сапфировый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/totem_sapphire");
        CosmeticCatalog.add("item_totem_copper", "Предмет: Тотем медное", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/totem_copper");
        CosmeticCatalog.add("item_totem_glitch", "Предмет: Тотем глитч", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/totem_glitch");
        CosmeticCatalog.add("item_totem_rainbow", "Предмет: Тотем радужное", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_rainbow");
        CosmeticCatalog.add("item_anchor_inferno", "Предмет: Якорь инферно", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_inferno");
        CosmeticCatalog.add("item_anchor_frost", "Предмет: Якорь морозный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_frost");
        CosmeticCatalog.add("item_anchor_void", "Предмет: Якорь пустота", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/anchor_void");
        CosmeticCatalog.add("item_anchor_crown", "Предмет: Якорь корона", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_crown");
        CosmeticCatalog.add("item_anchor_emerald", "Предмет: Якорь изумрудный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_emerald");
        CosmeticCatalog.add("item_anchor_amethyst", "Предмет: Якорь аметхист", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_amethyst");
        CosmeticCatalog.add("item_anchor_storm", "Предмет: Якорь шторм", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_storm");
        CosmeticCatalog.add("item_anchor_abyss", "Предмет: Якорь бездна", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_abyss");
        CosmeticCatalog.add("item_anchor_sakura", "Предмет: Якорь сакура", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_sakura");
        CosmeticCatalog.add("item_anchor_neon", "Предмет: Якорь неоновый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_neon");
        CosmeticCatalog.add("item_anchor_cogwork", "Предмет: Якорь когворк", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_cogwork");
        CosmeticCatalog.add("item_anchor_bone", "Предмет: Якорь боне", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_bone");
        CosmeticCatalog.add("item_anchor_blood", "Предмет: Якорь блоод", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_blood");
        CosmeticCatalog.add("item_anchor_sun", "Предмет: Якорь солнечное", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_sun");
        CosmeticCatalog.add("item_anchor_moon", "Предмет: Якорь лунный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_moon");
        CosmeticCatalog.add("item_anchor_nether", "Предмет: Якорь нижнего мира", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_nether");
        CosmeticCatalog.add("item_anchor_ender", "Предмет: Якорь эндер", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_ender");
        CosmeticCatalog.add("item_anchor_candy", "Предмет: Якорь конфета", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_candy");
        CosmeticCatalog.add("item_anchor_toxin", "Предмет: Якорь токсин", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_toxin");
        CosmeticCatalog.add("item_anchor_jungle", "Предмет: Якорь джунгле", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/anchor_jungle");
        CosmeticCatalog.add("item_anchor_pharaoh", "Предмет: Якорь пхараох", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_pharaoh");
        CosmeticCatalog.add("item_anchor_rune", "Предмет: Якорь руна", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_rune");
        CosmeticCatalog.add("item_anchor_galaxy", "Предмет: Якорь галактика", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/anchor_galaxy");
        CosmeticCatalog.add("item_anchor_obsidian", "Предмет: Якорь обсидиановый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_obsidian");
        CosmeticCatalog.add("item_anchor_prismarine", "Предмет: Якорь присмарине", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/anchor_prismarine");
        CosmeticCatalog.add("item_anchor_dragon", "Предмет: Якорь дракон", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/anchor_dragon");
        CosmeticCatalog.add("item_anchor_angel", "Предмет: Якорь ангельские", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_angel");
        CosmeticCatalog.add("item_anchor_demon", "Предмет: Якорь демонический", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_demon");
        CosmeticCatalog.add("item_anchor_ruby", "Предмет: Якорь рубиновый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_ruby");
        CosmeticCatalog.add("item_anchor_sapphire", "Предмет: Якорь сапфировый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/anchor_sapphire");
        CosmeticCatalog.add("item_anchor_copper", "Предмет: Якорь медное", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/anchor_copper");
        CosmeticCatalog.add("item_anchor_glitch", "Предмет: Якорь глитч", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/anchor_glitch");
        CosmeticCatalog.add("item_anchor_rainbow", "Предмет: Якорь радужное", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/anchor_rainbow");
        CosmeticCatalog.add("item_crystal_inferno", "Предмет: Кристальный инферно", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_inferno");
        CosmeticCatalog.add("item_crystal_frost", "Предмет: Кристальный морозный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_frost");
        CosmeticCatalog.add("item_crystal_void", "Предмет: Кристальный пустота", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/crystal_void");
        CosmeticCatalog.add("item_crystal_crown", "Предмет: Кристальный корона", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_crown");
        CosmeticCatalog.add("item_crystal_emerald", "Предмет: Кристальный изумрудный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_emerald");
        CosmeticCatalog.add("item_crystal_amethyst", "Предмет: Кристальный аметхист", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_amethyst");
        CosmeticCatalog.add("item_crystal_storm", "Предмет: Кристальный шторм", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_storm");
        CosmeticCatalog.add("item_crystal_abyss", "Предмет: Кристальный бездна", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_abyss");
        CosmeticCatalog.add("item_crystal_sakura", "Предмет: Кристальный сакура", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_sakura");
        CosmeticCatalog.add("item_crystal_neon", "Предмет: Кристальный неоновый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_neon");
        CosmeticCatalog.add("item_crystal_cogwork", "Предмет: Кристальный когворк", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_cogwork");
        CosmeticCatalog.add("item_crystal_bone", "Предмет: Кристальный боне", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_bone");
        CosmeticCatalog.add("item_crystal_blood", "Предмет: Кристальный блоод", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_blood");
        CosmeticCatalog.add("item_crystal_sun", "Предмет: Кристальный солнечное", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_sun");
        CosmeticCatalog.add("item_crystal_moon", "Предмет: Кристальный лунный", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_moon");
        CosmeticCatalog.add("item_crystal_nether", "Предмет: Кристальный нижнего мира", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_nether");
        CosmeticCatalog.add("item_crystal_ender", "Предмет: Кристальный эндер", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_ender");
        CosmeticCatalog.add("item_crystal_candy", "Предмет: Кристальный конфета", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_candy");
        CosmeticCatalog.add("item_crystal_toxin", "Предмет: Кристальный токсин", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_toxin");
        CosmeticCatalog.add("item_crystal_jungle", "Предмет: Кристальный джунгле", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/crystal_jungle");
        CosmeticCatalog.add("item_crystal_pharaoh", "Предмет: Кристальный пхараох", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_pharaoh");
        CosmeticCatalog.add("item_crystal_rune", "Предмет: Кристальный руна", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_rune");
        CosmeticCatalog.add("item_crystal_galaxy", "Предмет: Кристальный галактика", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/crystal_galaxy");
        CosmeticCatalog.add("item_crystal_obsidian", "Предмет: Кристальный обсидиановый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_obsidian");
        CosmeticCatalog.add("item_crystal_prismarine", "Предмет: Кристальный присмарине", "Аксессуар на спину для вашего образа. Редкая редкость.", Slot.BACK, Rarity.RARE, "items/crystal_prismarine");
        CosmeticCatalog.add("item_crystal_dragon", "Предмет: Кристальный дракон", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/crystal_dragon");
        CosmeticCatalog.add("item_crystal_angel", "Предмет: Кристальный ангельские", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_angel");
        CosmeticCatalog.add("item_crystal_demon", "Предмет: Кристальный демонический", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_demon");
        CosmeticCatalog.add("item_crystal_ruby", "Предмет: Кристальный рубиновый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_ruby");
        CosmeticCatalog.add("item_crystal_sapphire", "Предмет: Кристальный сапфировый", "Аксессуар на спину для вашего образа. Эпическая редкость.", Slot.BACK, Rarity.EPIC, "items/crystal_sapphire");
        CosmeticCatalog.add("item_crystal_copper", "Предмет: Кристальный медное", "Аксессуар на спину для вашего образа. Обычная редкость.", Slot.BACK, Rarity.COMMON, "items/crystal_copper");
        CosmeticCatalog.add("item_crystal_glitch", "Предмет: Кристальный глитч", "Аксессуар на спину для вашего образа. Мифическая редкость.", Slot.BACK, Rarity.MYTHIC, "items/crystal_glitch");
        CosmeticCatalog.add("item_crystal_rainbow", "Предмет: Кристальный радужное", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/crystal_rainbow");
        CosmeticCatalog.add("item_totem_putin", "Предмет: Тотем путин", "Аксессуар на спину для вашего образа. Легендарная редкость.", Slot.BACK, Rarity.LEGENDARY, "items/totem_putin");
    }

    public static final class Item {
        public final String id;
        public final String name;
        public final String description;
        public final Slot slot;
        public final Rarity rarity;
        public final String model;

        Item(String id, String name, String description, Slot slot, Rarity rarity, String model) {
            this.id = id;
            this.name = name;
            this.description = description;
            Slot resolved = slot;
            if (id != null && id.startsWith("weapon_")) {
                resolved = Slot.WEAPON;
            } else if (id != null && id.startsWith("char_")) {
                resolved = Slot.CHARACTER;
            }
            this.slot = resolved;
            this.rarity = rarity;
            this.model = model == null || model.isEmpty() ? id : model;
        }

        public int price() {
            return CosmeticCatalog.NEW_YEAR.contains(this.id) ? this.rarity.price : 0;
        }

        public boolean isNewYear() {
            return CosmeticCatalog.NEW_YEAR.contains(this.id);
        }

        public String modelPath() {
            return "/assets/daamky/cosmetics/models/" + this.model + ".json";
        }

        public String textureId() {
            return "daamky:textures/cosmetics/" + this.model + ".png";
        }

        public String thumbId() {
            return "daamky:textures/gui/cosmetics/" + this.id + ".png";
        }
    }

    public static enum Slot {
        HEAD("\u0413\u043e\u043b\u043e\u0432\u0430"),
        CAPE("\u041f\u043b\u0430\u0449"),
        BACK("\u0421\u043f\u0438\u043d\u0430"),
        PET("\u041f\u0438\u0442\u043e\u043c\u0435\u0446"),
        BODY("\u041a\u0443\u0440\u0442\u043a\u0430"),
        LEGS("\u041d\u043e\u0433\u0438"),
        WEAPON("\u041e\u0440\u0443\u0436\u0438\u0435"),
        CHARACTER("\u041f\u0435\u0440\u0441\u043e\u043d\u0430\u0436");

        public final String ru;

        private Slot(String ru) {
            this.ru = ru;
        }
    }

    public static enum Rarity {
        COMMON("\u041e\u0431\u044b\u0447\u043d\u0430\u044f", -4668204, 40),
        RARE("\u0420\u0435\u0434\u043a\u0430\u044f", -10967297, 60),
        EPIC("\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0430\u044f", -4948737, 80),
        LEGENDARY("\u041b\u0435\u0433\u0435\u043d\u0434\u0430\u0440\u043d\u0430\u044f", -19641, 100),
        MYTHIC("\u041c\u0438\u0444\u0438\u0447\u0435\u0441\u043a\u0430\u044f", -41846, 120);

        public final String ru;
        public final int color;
        public final int price;

        private Rarity(String ru, int color, int price) {
            this.ru = ru;
            this.color = color;
            this.price = price;
        }
    }
}