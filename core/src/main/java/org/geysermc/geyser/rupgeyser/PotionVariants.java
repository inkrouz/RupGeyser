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

    /** Английское название зелья, как в Java: "Potion of Night Vision", "Splash Water Bottle" и т.д. */
    public static String displayName(int kind, Potion potion) {
        String key = langKey(potion).replace("long_", "").replace("strong_", "");
        String prefix = kind == 1 ? "Splash " : kind == 2 ? "Lingering " : "";
        return switch (key) {
            case "water" -> prefix + "Water Bottle";
            case "mundane" -> prefix + "Mundane Potion";
            case "thick" -> prefix + "Thick Potion";
            case "awkward" -> prefix + "Awkward Potion";
            default -> {
                StringBuilder sb = new StringBuilder(prefix).append("Potion of ");
                if (key.equals("turtle_master")) {
                    sb.append("the ");
                }
                boolean up = true;
                for (char c : key.toCharArray()) {
                    if (c == '_') {
                        sb.append(' ');
                        up = true;
                    } else {
                        sb.append(up ? Character.toUpperCase(c) : c);
                        up = false;
                    }
                }
                yield sb.toString();
            }
        };
    }

    public static ItemDefinition create(int runtimeId, int kind, Potion potion, int stackSize) {
        String identifier = identifier(kind, potion);
        boolean drinkable = kind == 0;

        NbtMapBuilder properties = NbtMap.builder()
                .putInt("max_stack_size", stackSize)
                .putBoolean("allow_off_hand", true)
                .putCompound("minecraft:icon", NbtMap.builder()
                        .putCompound("textures", NbtMap.builder()
                                .putString("default", ICON_PREFIX[kind] + potion.getBedrockId())
                                .build())
                        .build());

        NbtMapBuilder components = NbtMap.builder()
                .putCompound("minecraft:max_stack_size", NbtMap.builder().putByte("value", (byte) stackSize).build());

        if (drinkable) {
            properties.putInt("use_duration", 32);
            properties.putInt("use_animation", 2);
            components.putCompound("minecraft:use_animation", NbtMap.builder().putString("value", "drink").build());
            // без use_modifiers клиент Bedrock сам прерывает питьё (ITEM_RELEASE), и Java-сервер не применяет эффект
            components.putCompound("minecraft:use_modifiers", NbtMap.builder()
                    .putFloat("movement_modifier", 0.2f)
                    .putFloat("use_duration", 1.6f)
                    .build());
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
        components.putCompound("minecraft:display_name", NbtMap.builder().putString("value", displayName(kind, potion)).build());

        NbtMap data = NbtMap.builder()
                .putString("name", identifier)
                .putInt("id", runtimeId)
                .putCompound("components", components.build())
                .build();
        return new SimpleItemDefinition(identifier, runtimeId, ItemVersion.DATA_DRIVEN, true, data);
    }
}
