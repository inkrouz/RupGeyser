package org.geysermc.geyser.rupgeyser;

import org.geysermc.geyser.GeyserImpl;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Настройки RupGeyser. Файл лежит в папке RupGeyser рядом с конфигом Geyser: RupGeyser/settings.yml.
 * Формат простой: «ключ: значение», строки с # - комментарии. Изменения применяются после перезапуска Geyser.
 */
public final class RupGeyserSettings {
    public static final int MAX_STACK = 64;

    private static final String DEFAULT_FILE = """
            # RupGeyser - настройки. После изменений перезапустите Geyser.

            # Стак зелий. Каждое зелье отправляется клиенту отдельным предметом, поэтому стакается.
            # false - зелья ведут себя как в ванили (стак 1).
            potions-stacking: true

            # Сколько зелий каждого вида стакается (1-64).
            # Фактический лимит всё равно задаёт Java-сервер: если там стак меньше, будет меньше.
            potion-stack-size: 64
            splash-potion-stack-size: 64
            lingering-potion-stack-size: 64

            # Стак зелий на самом Java-сервере (только Geyser-Spigot/Paper/Leaf/Purpur). Geyser сам задаёт зельям
            # на сервере тот же размер стака (см. выше), плагин стака зелий не нужен.
            # Выключите, если стак уже задаёт другой плагин.
            server-side-stacking: true

            # Автоматически копировать пак с иконками зелий в папку packs при запуске.
            # Без этого пака у стакающихся зелий не будет иконок.
            extract-icon-pack: true

            # Окно на невидимой сущности не привязано к позиции игрока, поэтому не склеивается
            # со слотами настоящих сундуков, шалкеров и бочек рядом. false - старое поведение.
            isolate-inventory-entity: true

            # Как доставлять чат Bedrock-игроков на Paper/Leaf/Purpur:
            # auto - через API сервера, только если включён enforce-secure-profile (иначе сервер отклоняет сообщения);
            # server - всегда через API сервера; packet - всегда обычными Java-пакетами.
            bedrock-chat: auto

            # Наковальня и кастомные чары Ruppim на Leaf/Paper (перезапуск сервера).
            ruppim-anvil: true
            """;

    private static volatile RupGeyserSettings instance = new RupGeyserSettings(Map.of());

    private final boolean potionsStacking;
    private final int potionStackSize;
    private final int splashStackSize;
    private final int lingeringStackSize;
    private final boolean serverSideStacking;
    private final boolean extractIconPack;
    private final boolean isolateInventoryEntity;
    private final boolean ruppimAnvil;
    private final String bedrockChat;

    private RupGeyserSettings(Map<String, String> values) {
        this.potionsStacking = bool(values, "potions-stacking", true);
        this.potionStackSize = size(values, "potion-stack-size");
        this.splashStackSize = size(values, "splash-potion-stack-size");
        this.lingeringStackSize = size(values, "lingering-potion-stack-size");
        this.serverSideStacking = bool(values, "server-side-stacking", true);
        this.extractIconPack = bool(values, "extract-icon-pack", true);
        this.isolateInventoryEntity = bool(values, "isolate-inventory-entity", true);
        this.ruppimAnvil = bool(values, "ruppim-anvil", true);
        this.bedrockChat = values.getOrDefault("bedrock-chat", "auto").toLowerCase(Locale.ROOT);
    }

    public String bedrockChat() {
        return bedrockChat;
    }

    public boolean ruppimAnvil() {
        return ruppimAnvil;
    }

    public static RupGeyserSettings get() {
        return instance;
    }

    /** Читает (или создаёт) RupGeyser/settings.yml и кладёт пак с иконками в packs. Вызывать до загрузки реестров. */
    public static void load(GeyserImpl geyser) {
        Path folder = geyser.configDirectory().resolve("RupGeyser");
        Path file = folder.resolve("settings.yml");
        Map<String, String> values = new HashMap<>();
        try {
            Files.createDirectories(folder);
            if (Files.notExists(file)) {
                Files.writeString(file, DEFAULT_FILE, StandardCharsets.UTF_8);
            }
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw;
                int hash = line.indexOf('#');
                if (hash >= 0) {
                    line = line.substring(0, hash);
                }
                int colon = line.indexOf(':');
                if (colon <= 0) {
                    continue;
                }
                values.put(line.substring(0, colon).trim().toLowerCase(Locale.ROOT), line.substring(colon + 1).trim());
            }
        } catch (Exception e) {
            geyser.getLogger().error("RupGeyser: не удалось прочитать settings.yml, используются значения по умолчанию", e);
        }

        instance = new RupGeyserSettings(values);
        geyser.getLogger().info("RupGeyser: настройки загружены из " + file + " (стак зелий: " + instance.potionsStacking
                + ", обычные/взрывные/туманные: " + instance.potionStackSize + "/" + instance.splashStackSize + "/" + instance.lingeringStackSize + ")");

        if (instance.ruppimAnvil) {
            Path target = geyser.packDirectory().resolve("InventoryUIResourcePack.mcpack");
            if (Files.notExists(target)) {
                try (InputStream in = RupGeyserSettings.class.getResourceAsStream("/rupgeyser/InventoryUIResourcePack.mcpack")) {
                    if (in == null) throw new java.io.IOException("bundled InventoryUI resource pack is missing");
                    Files.createDirectories(target.getParent());
                    Files.copy(in, target);
                } catch (java.io.IOException e) {
                    geyser.getLogger().error("RupGeyser: не удалось установить InventoryUI", e);
                }
            }
        }

        if (instance.potionsStacking && instance.extractIconPack) {
            try {
                Path packs = geyser.packDirectory();
                Files.createDirectories(packs);
                Path target = packs.resolve("ruppim_icons.mcpack");
                try (InputStream in = RupGeyserSettings.class.getResourceAsStream("/rupgeyser/ruppim_icons.mcpack")) {
                    if (in != null) {
                        // всегда перезаписываем: пак входит в сборку и должен совпадать с id предметов
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                        geyser.getLogger().info("RupGeyser: пак с иконками зелий скопирован в " + target);
                    } else {
                        geyser.getLogger().error("RupGeyser: пак ruppim_icons.mcpack не найден внутри jar - иконок у зелий не будет");
                    }
                }
            } catch (Exception e) {
                geyser.getLogger().error("RupGeyser: не удалось скопировать пак с иконками зелий", e);
            }
        }
    }

    private static boolean bool(Map<String, String> values, String key, boolean def) {
        String v = values.get(key);
        if (v == null) {
            return def;
        }
        return switch (v.toLowerCase(Locale.ROOT)) {
            case "true", "yes", "on" -> true;
            case "false", "no", "off" -> false;
            default -> def;
        };
    }

    private static int size(Map<String, String> values, String key) {
        String v = values.get(key);
        if (v == null) {
            return MAX_STACK;
        }
        try {
            return Math.max(1, Math.min(MAX_STACK, Integer.parseInt(v)));
        } catch (NumberFormatException e) {
            return MAX_STACK;
        }
    }

    public boolean potionsStacking() {
        return potionsStacking;
    }

    /** @param kind 0 - обычное, 1 - взрывное, 2 - туманное */
    /** Нужно ли задавать размер стака зельям на самом Java-сервере (имеет смысл только вместе со стаком зелий). */
    public boolean serverSideStacking() {
        return potionsStacking && serverSideStacking;
    }

    public int stackSize(int kind) {
        return switch (kind) {
            case 1 -> splashStackSize;
            case 2 -> lingeringStackSize;
            default -> potionStackSize;
        };
    }

    public boolean isolateInventoryEntity() {
        return isolateInventoryEntity;
    }
}
