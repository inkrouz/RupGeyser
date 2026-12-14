package org.geysermc.geyser.rupgeyser;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.geysermc.geyser.inventory.item.Potion;

/**
 * Стакающиеся зелья: каждое зелье (по виду и типу) отправляется клиенту отдельным data-driven предметом с нужным
 * max_stack_size и иконкой из пака ruppim_icons.mcpack. На стороне Java это обычные зелья.
 */
public final class PotionVariants {
    /** 0 - обычное, 1 - взрывное, 2 - туманное */
    public static final String[] KINDS = {"potion", "splash_potion", "lingering_potion"};
    private static final String[] ICON_PREFIX = {"ruppim_p_", "ruppim_s_", "ruppim_l_"};
    private static final String[] BEDROCK_PREFIX = {"rupgeyser:potion_", "rupgeyser:splash_potion_", "rupgeyser:lingering_potion_"};

    private PotionVariants() {
    }

    public static int kindOf(String javaItemName) {
        return switch (javaItemName) {
            case "splash_potion" -> 1;
            case "lingering_potion" -> 2;
            default -> 0;
        };
    }

    public static int key(int kind, Potion potion) {
        return kind * 1000 + potion.ordinal();
    }

    public static Potion potionOfKey(int key) {
        if (key >= MIX_KEY) {
            return null; // смешанное зелье: его содержимое задаёт только сервер
        }
        int ordinal = key % 1000;
        return ordinal < Potion.VALUES.length ? Potion.VALUES[ordinal] : null;
    }

    /** Ключ зелья в lang Java (item.minecraft.potion.effect.&lt;ключ&gt;): у части зелий он не совпадает с именем enum. */
    public static String langKey(Potion potion) {
        return switch (potion) {
            case WIND_CHARGING -> "wind_charged";
            case INFESTATION -> "infested";
            default -> potion.name().toLowerCase(java.util.Locale.ROOT)
                    .replaceFirst("^(long|strong)_", ""); // в lang Java один ключ на обычное, длинное и сильное зелье
        };
    }

    public static String identifier(int kind, Potion potion) {
        return BEDROCK_PREFIX[kind] + potion.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Английские названия эффектов: запасной вариант, если Java-локаль (en_us) не загрузилась. */
    private static final java.util.Map<String, String> EFFECT_EN = java.util.Map.ofEntries(
            java.util.Map.entry("night_vision", "Night Vision"), java.util.Map.entry("invisibility", "Invisibility"),
            java.util.Map.entry("jump_boost", "Jump Boost"), java.util.Map.entry("fire_resistance", "Fire Resistance"),
            java.util.Map.entry("speed", "Speed"), java.util.Map.entry("slowness", "Slowness"),
            java.util.Map.entry("resistance", "Resistance"), java.util.Map.entry("water_breathing", "Water Breathing"),
            java.util.Map.entry("instant_health", "Instant Health"), java.util.Map.entry("instant_damage", "Instant Damage"),
            java.util.Map.entry("poison", "Poison"), java.util.Map.entry("regeneration", "Regeneration"),
            java.util.Map.entry("strength", "Strength"), java.util.Map.entry("weakness", "Weakness"),
            java.util.Map.entry("luck", "Luck"), java.util.Map.entry("slow_falling", "Slow Falling"),
            java.util.Map.entry("wind_charged", "Wind Charged"), java.util.Map.entry("weaving", "Weaving"),
            java.util.Map.entry("oozing", "Oozing"), java.util.Map.entry("infested", "Infested"));

    public static String effectNameEn(String effect) {
        return EFFECT_EN.getOrDefault(effect, effect);
    }

    private static final String[] ROMAN = {"", "II", "III", "IV", "V", "VI"};

    public static String romanLevel(int amplifier) {
        return amplifier > 0 && amplifier < ROMAN.length ? ROMAN[amplifier] : "";
    }

    private static String potionOfRu(String key) {
        return switch (key) {
            case "night_vision" -> "ночного зрения";
            case "invisibility" -> "невидимости";
            case "leaping" -> "прыгучести";
            case "fire_resistance" -> "огнестойкости";
            case "swiftness" -> "скорости";
            case "slowness" -> "замедления";
            case "turtle_master" -> "черепашьего мастера";
            case "water_breathing" -> "подводного дыхания";
            case "healing" -> "исцеления";
            case "harming" -> "вреда";
            case "poison" -> "яда";
            case "regeneration" -> "регенерации";
            case "strength" -> "силы";
            case "weakness" -> "слабости";
            case "luck" -> "удачи";
            case "slow_falling" -> "медленного падения";
            case "wind_charged" -> "заряда ветра";
            case "weaving" -> "плетения";
            case "oozing" -> "сочения";
            case "infested" -> "заражения";
            default -> null;
        };
    }

    private static String effectNameRu(String effect) {
        return switch (effect) {
            case "night_vision" -> "Ночное зрение";
            case "invisibility" -> "Невидимость";
            case "jump_boost" -> "Прыгучесть";
            case "fire_resistance" -> "Огнестойкость";
            case "speed" -> "Скорость";
            case "slowness" -> "Замедление";
            case "resistance" -> "Сопротивление";
            case "water_breathing" -> "Подводное дыхание";
            case "instant_health" -> "Исцеление";
            case "instant_damage" -> "Мгновенный урон";
            case "poison" -> "Отравление";
            case "regeneration" -> "Регенерация";
            case "strength" -> "Сила";
            case "weakness" -> "Слабость";
            case "luck" -> "Удача";
            case "slow_falling" -> "Медленное падение";
            case "wind_charged" -> "Заряд ветра";
            case "weaving" -> "Плетение";
            case "oozing" -> "Сочение";
            case "infested" -> "Заражение";
            default -> effectNameEn(effect);
        };
    }

    /**
     * Название для креативного меню и запасное название: клиент рисует его сам, без нашего ItemTranslator,
     * поэтому строим полный текст (название + эффекты, как в ванильной подсказке). По-русски, как в Ruppim.
     */
    public static String displayName(int kind, Potion potion) {
        String key = langKey(potion);
        String prefix = kind == 1 ? "Взрывное " : kind == 2 ? "Туманное " : "";
        String title;
        switch (key) {
            case "water" -> title = kind == 1 ? "Взрывная бутылка с водой" : kind == 2 ? "Туманная бутылка с водой" : "Бутылка с водой";
            case "mundane" -> title = (kind == 0 ? "Невзрачное" : prefix + "невзрачное") + " зелье";
            case "thick" -> title = (kind == 0 ? "Густое" : prefix + "густое") + " зелье";
            case "awkward" -> title = (kind == 0 ? "Необычное" : prefix + "необычное") + " зелье";
            default -> {
                String of = potionOfRu(key);
                title = (kind == 0 ? "Зелье" : prefix + "зелье") + (of != null ? " " + of : "");
            }
        }
        StringBuilder sb = new StringBuilder("§r").append(title);
        StringBuilder attr = new StringBuilder();
        for (PotionEffectTable.Entry entry : PotionEffectTable.of(potion)) {
            int level = entry.amplifier() + 1;
            int ticks = kind == 2 ? entry.ticks() / 4 : entry.ticks();
            sb.append('\n').append(entry.negative() ? "§c" : "§9").append(effectNameRu(entry.effect()));
            if (level > 1) {
                sb.append(' ').append(level <= 6 ? ROMAN[level - 1] : String.valueOf(level));
            }
            if (ticks > 20) {
                int sec = ticks / 20;
                sb.append(" (").append(sec / 60).append(':').append(sec % 60 > 9 ? "" : "0").append(sec % 60).append(')');
            }
            switch (entry.effect()) {
                case "strength" -> attr.append("\n§9+").append(3 * level).append(" к урону атаки");
                case "weakness" -> attr.append("\n§c-").append(4 * level).append(" к урону атаки");
                case "speed" -> attr.append("\n§9+").append(20 * level).append("% к скорости");
                case "slowness" -> attr.append("\n§c-").append(15 * level).append("% к скорости");
                case "instant_health" -> attr.append("\n§9Лечит на ").append(4 << (level - 1)).append(" здоровья");
                case "instant_damage" -> attr.append("\n§cУрон ").append(6 << (level - 1)).append(" здоровья");
                case "regeneration" -> attr.append("\n§9+1 здоровья каждые ").append(level > 1 ? "1,2" : "2,5").append(" сек");
                case "poison" -> attr.append("\n§c-1 здоровья каждые ").append(level > 1 ? "0,6" : "1,2").append(" сек");
                default -> {
                }
            }
        }
        if (attr.length() > 0) {
            sb.append("\n§5При применении:").append(attr);
        }
        return sb.toString();
    }

    /** Ключи смешанных зелий (/potstack): MIX_KEY + первое * 15 + второе. */
    public static final int MIX_KEY = 3000;
    /** Порядок как в Ruppim: по нему названы иконки ruppim_mix_A_B в паке. */
    public static final java.util.List<String> MIX_KINDS = java.util.List.of("swiftness", "slowness", "strength",
            "healing", "harming", "leaping", "regeneration", "fire_resistance", "water_breathing", "invisibility",
            "night_vision", "weakness", "poison", "turtle_master", "slow_falling");

    /** @return ключ смешанного зелья по строке custom_model_data "ruppim_mix_A_B" или -1 */
    public static int mixKey(org.geysermc.mcprotocollib.protocol.data.game.item.component.CustomModelData data) {
        if (data == null || data.strings().isEmpty() || !data.strings().get(0).startsWith("ruppim_mix_")) {
            return -1;
        }
        String[] parts = data.strings().get(0).substring("ruppim_mix_".length()).split("_");
        try {
            int a = Integer.parseInt(parts[0]);
            int b = Integer.parseInt(parts[1]);
            return a >= 0 && a < MIX_KINDS.size() && b >= 0 && b < MIX_KINDS.size() && a != b
                    ? MIX_KEY + a * MIX_KINDS.size() + b : -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    public static ItemDefinition createMix(int runtimeId, int protocolVersion, int a, int b, int stackSize) {
        return build(runtimeId, protocolVersion, "rupgeyser:mix_" + a + "_" + b, "ruppim_mix_" + a + "_" + b,
                "§r§dСмешанное зелье", true, stackSize);
    }

    public static ItemDefinition create(int runtimeId, int protocolVersion, int kind, Potion potion, int stackSize) {
        return build(runtimeId, protocolVersion, identifier(kind, potion), ICON_PREFIX[kind] + potion.getBedrockId(),
                displayName(kind, potion), kind == 0, stackSize);
    }

    private static ItemDefinition build(int runtimeId, int protocolVersion, String identifier, String icon, String name,
                                        boolean drinkable, int stackSize) {

        NbtMapBuilder properties = NbtMap.builder()
                .putInt("max_stack_size", stackSize)
                .putBoolean("allow_off_hand", true)
                .putCompound("minecraft:icon", NbtMap.builder()
                        .putCompound("textures", NbtMap.builder()
                                .putString("default", icon)
                                .build())
                        .build());

        // клиенты 1.21.50-1.21.89: только item_properties.max_stack_size (как у обычных кастомных предметов Geyser);
        // отдельный компонент minecraft:max_stack_size и новые поля use_modifiers им не нужны
        boolean modern = protocolVersion >= 818; // 1.21.90+
        NbtMapBuilder components = NbtMap.builder();
        if (modern) {
            components.putCompound("minecraft:max_stack_size", NbtMap.builder().putByte("value", (byte) stackSize).build());
        }

        if (drinkable) {
            properties.putInt("use_duration", 32);
            properties.putInt("use_animation", 2);
            components.putCompound("minecraft:use_animation", NbtMap.builder().putString("value", "drink").build());
            // без use_modifiers клиент Bedrock сам прерывает питьё (ITEM_RELEASE), и Java-сервер не применяет эффект
            NbtMapBuilder useModifiers = NbtMap.builder()
                    .putFloat("movement_modifier", 0.35f)
                    .putFloat("use_duration", 1.6f);
            if (modern) {
                useModifiers.putBoolean("emit_vibrations", true);
            }
            components.putCompound("minecraft:use_modifiers", useModifiers.build());
            components.putCompound("minecraft:food", NbtMap.builder()
                    .putBoolean("can_always_eat", true)
                    .putInt("nutrition", 0)
                    .putFloat("saturation_modifier", 0f)
                    .putCompound("using_converts_to", NbtMap.EMPTY)
                    .build());
        } else {
            components.putCompound("minecraft:throwable", NbtMap.builder().putBoolean("do_swing_animation", true).build());
            components.putCompound("minecraft:projectile", NbtMap.builder().putString("projectile_entity", "minecraft:snowball").build());
        }
        components.putCompound("item_properties", properties.build());
        // запасное название (в основном для креатива); в инвентаре название ставит ItemTranslator
        components.putCompound("minecraft:display_name", NbtMap.builder().putString("value", name).build());

        NbtMap data = NbtMap.builder()
                .putString("name", identifier)
                .putInt("id", runtimeId)
                .putCompound("components", components.build())
                .build();
        return new SimpleItemDefinition(identifier, runtimeId, ItemVersion.DATA_DRIVEN, true, data);
    }
}
