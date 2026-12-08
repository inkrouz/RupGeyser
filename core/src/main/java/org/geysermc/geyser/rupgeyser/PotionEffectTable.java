package org.geysermc.geyser.rupgeyser;

import org.geysermc.geyser.inventory.item.Potion;

import java.util.List;

/**
 * Эффекты ванильных зелий: на Java они неявные (в предмете только id зелья), а клиент Bedrock рисует их по aux.
 * У стакающихся вариантов aux нет, поэтому описание эффектов строим сами.
 */
public final class PotionEffectTable {
    /** @param effect ключ эффекта в lang Java (effect.minecraft.&lt;effect&gt;); @param ticks длительность, 0 - мгновенный */
    public record Entry(String effect, int amplifier, int ticks, boolean negative) {
    }

    private static final int M1_30 = 1800, M3 = 3600, M4 = 4800, M8 = 9600;

    private PotionEffectTable() {
    }

    public static List<Entry> of(Potion potion) {
        return switch (potion) {
            case NIGHT_VISION -> List.of(e("night_vision", 0, M3));
            case LONG_NIGHT_VISION -> List.of(e("night_vision", 0, M8));
            case INVISIBILITY -> List.of(e("invisibility", 0, M3));
            case LONG_INVISIBILITY -> List.of(e("invisibility", 0, M8));
            case LEAPING -> List.of(e("jump_boost", 0, M3));
            case LONG_LEAPING -> List.of(e("jump_boost", 0, M8));
            case STRONG_LEAPING -> List.of(e("jump_boost", 1, M1_30));
            case FIRE_RESISTANCE -> List.of(e("fire_resistance", 0, M3));
            case LONG_FIRE_RESISTANCE -> List.of(e("fire_resistance", 0, M8));
            case SWIFTNESS -> List.of(e("speed", 0, M3));
            case LONG_SWIFTNESS -> List.of(e("speed", 0, M8));
            case STRONG_SWIFTNESS -> List.of(e("speed", 1, M1_30));
            case SLOWNESS -> List.of(neg("slowness", 0, M1_30));
            case LONG_SLOWNESS -> List.of(neg("slowness", 0, M4));
            case STRONG_SLOWNESS -> List.of(neg("slowness", 3, 400));
            case TURTLE_MASTER -> List.of(neg("slowness", 3, 400), e("resistance", 2, 400));
            case LONG_TURTLE_MASTER -> List.of(neg("slowness", 3, 800), e("resistance", 2, 800));
            case STRONG_TURTLE_MASTER -> List.of(neg("slowness", 5, 400), e("resistance", 3, 400));
            case WATER_BREATHING -> List.of(e("water_breathing", 0, M3));
            case LONG_WATER_BREATHING -> List.of(e("water_breathing", 0, M8));
            case HEALING -> List.of(e("instant_health", 0, 0));
            case STRONG_HEALING -> List.of(e("instant_health", 1, 0));
            case HARMING -> List.of(neg("instant_damage", 0, 0));
            case STRONG_HARMING -> List.of(neg("instant_damage", 1, 0));
            case POISON -> List.of(neg("poison", 0, 900));
            case LONG_POISON -> List.of(neg("poison", 0, M1_30));
            case STRONG_POISON -> List.of(neg("poison", 1, 420));
            case REGENERATION -> List.of(e("regeneration", 0, 900));
            case LONG_REGENERATION -> List.of(e("regeneration", 0, M1_30));
            case STRONG_REGENERATION -> List.of(e("regeneration", 1, 440));
            case STRENGTH -> List.of(e("strength", 0, M3));
            case LONG_STRENGTH -> List.of(e("strength", 0, M8));
            case STRONG_STRENGTH -> List.of(e("strength", 1, M1_30));
            case WEAKNESS -> List.of(neg("weakness", 0, M1_30));
            case LONG_WEAKNESS -> List.of(neg("weakness", 0, M4));
            case LUCK -> List.of(e("luck", 0, 6000));
            case SLOW_FALLING -> List.of(e("slow_falling", 0, M1_30));
            case LONG_SLOW_FALLING -> List.of(e("slow_falling", 0, M4));
            case WIND_CHARGING -> List.of(e("wind_charged", 0, M3));
            case WEAVING -> List.of(e("weaving", 0, M3));
            case OOZING -> List.of(e("oozing", 0, M3));
            case INFESTATION -> List.of(e("infested", 0, M3));
            default -> List.of();
        };
    }

    private static Entry e(String effect, int amplifier, int ticks) {
        return new Entry(effect, amplifier, ticks, false);
    }

    private static Entry neg(String effect, int amplifier, int ticks) {
        return new Entry(effect, amplifier, ticks, true);
    }
}
