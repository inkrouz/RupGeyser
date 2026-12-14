package org.geysermc.geyser.registry.populator;

import org.cloudburstmc.nbt.NbtMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Подбор замены для состояний блоков, которых нет в палитре старого клиента (1.21.70 - 26.50).
 * Палитры Geyser рассчитаны на самые новые версии, поэтому новые блоки заменяются похожими или камнем.
 */
final class LegacyBlockFallback {
    private static final Set<String> LEGACY_PALETTES = Set.of("1_21_50", "1_21_60", "1_21_70", "1_21_80", "1_21_90", "1_21_93", "1_21_100", "1_21_110", "1_21_120", "1_21_130",
        "26_0", "26_10", "26_20", "26_30", "26_40", "26_50");

    private final Set<NbtMap> all;
    private final Map<String, List<NbtMap>> byName = new HashMap<>();
    private final NbtMap placeholder;

    LegacyBlockFallback(List<NbtMap> palette) {
        this.all = new HashSet<>(palette);
        NbtMap stone = null;
        for (NbtMap state : palette) {
            this.byName.computeIfAbsent(state.getString("name"), k -> new ArrayList<>()).add(state);
            if (stone == null && "minecraft:stone".equals(state.getString("name"))) {
                stone = state;
            }
        }
        this.placeholder = stone != null ? stone : palette.get(0);
    }

    static boolean isLegacy(String paletteKey) {
        return LEGACY_PALETTES.contains(paletteKey);
    }

    NbtMap resolve(NbtMap tag) {
        if (all.contains(tag)) {
            return tag;
        }

        List<NbtMap> candidates = byName.get(tag.getString("name"));
        if (candidates == null) {
            // такого блока в старой версии нет
            return placeholder;
        }

        // блок есть, но набор свойств другой: берём состояние с наибольшим числом совпавших свойств
        NbtMap wanted = tag.getCompound("states");
        NbtMap best = candidates.get(0);
        int bestScore = -1;
        for (NbtMap candidate : candidates) {
            NbtMap states = candidate.getCompound("states");
            int score = 0;
            for (Map.Entry<String, Object> entry : wanted.entrySet()) {
                if (entry.getValue().equals(states.get(entry.getKey()))) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }
}