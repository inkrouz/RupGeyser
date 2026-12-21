/*
 * Copyright (c) 2019-2022 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.platform.spigot;

import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.rupgeyser.RupGeyserSettings;

import java.util.List;

/**
 * RupGeyser: задаёт зельям на самом Java-сервере размер стака (компонент max_stack_size), чтобы не нужен был
 * отдельный плагин. Размер берётся из RupGeyser/settings.yml (potion-stack-size и т.д.).
 * Работает только на событиях, без периодических задач, поэтому подходит и для Folia.
 */
public final class GeyserSpigotPotionStackListener implements Listener {
    private final Plugin plugin;
    private boolean failed;
    /** Игроки, у которых проверка уже запланирована: не больше одного прохода по инвентарю за тик. */
    private final java.util.Set<java.util.UUID> pending = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public GeyserSpigotPotionStackListener(Plugin plugin) {
        this.plugin = plugin;
    }

    private static int kind(Material type) {
        return switch (type) {
            case POTION -> 0;
            case SPLASH_POTION -> 1;
            case LINGERING_POTION -> 2;
            default -> -1;
        };
    }

    /** @return true, если предмет изменён */
    private boolean fix(ItemStack item) {
        if (failed || item == null) {
            return false;
        }
        int kind = kind(item.getType());
        if (kind < 0) {
            return false;
        }
        int size = RupGeyserSettings.get().stackSize(kind);
        try {
            if (item.getMaxStackSize() == size) {
                return false;
            }
            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
                return false;
            }
            meta.setMaxStackSize(size);
            return item.setItemMeta(meta);
        } catch (NoSuchMethodError | UnsupportedOperationException e) {
            // старый API сервера (до 1.20.5) не умеет задавать размер стака предмету
            failed = true;
            GeyserImpl.getInstance().getLogger().warning("RupGeyser: этот сервер не позволяет задавать размер стака зельям, серверный стак отключён (" + e + ")");
            return false;
        }
    }

    private void fix(Inventory inventory) {
        if (inventory == null) {
            return;
        }
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (item != null && fix(item)) {
                inventory.setItem(i, item);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        fix(event.getPlayer().getInventory());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onOpen(InventoryOpenEvent event) {
        fix(event.getInventory());
        if (event.getPlayer() instanceof Player player) {
            fix(player.getInventory());
            // меню плагинов часто заполняются уже после открытия - проходим ещё раз на следующем тике
            fixNextTick(player);
        }
    }

    /** Любое изменение слота игрока: /give, киты, магазины и другие плагины. Только Paper и форки. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onSlotChange(PlayerInventorySlotChangeEvent event) {
        ItemStack item = event.getNewItemStack();
        if (kind(item.getType()) >= 0 && item.getMaxStackSize() != RupGeyserSettings.get().stackSize(kind(item.getType()))) {
            fixNextTick(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            fixNextTick(player);
        }
    }

    private void fixNextTick(Player player) {
        java.util.UUID id = player.getUniqueId();
        if (failed || !pending.add(id)) {
            return;
        }
        var scheduled = player.getScheduler().run(plugin, task -> {
            pending.remove(id);
            fix(player.getInventory());
            fix(player.getOpenInventory().getTopInventory());
            ItemStack cursor = player.getItemOnCursor();
            if (fix(cursor)) {
                player.setItemOnCursor(cursor);
            }
        }, () -> pending.remove(id));
        if (scheduled == null) {
            pending.remove(id);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(InventoryClickEvent event) {
        fix(event.getCurrentItem());
        fix(event.getCursor());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPickup(PlayerAttemptPickupItemEvent event) {
        fixDropped(event.getItem());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onItemSpawn(ItemSpawnEvent event) {
        fixDropped(event.getEntity());
    }

    private void fixDropped(Item entity) {
        ItemStack stack = entity.getItemStack();
        if (fix(stack)) {
            entity.setItemStack(stack);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBrew(BrewEvent event) {
        try {
            List<ItemStack> results = event.getResults();
            for (int i = 0; i < results.size(); i++) {
                ItemStack stack = results.get(i);
                if (fix(stack)) {
                    results.set(i, stack);
                }
            }
        } catch (UnsupportedOperationException ignored) {
            // список результатов только для чтения: зелье исправится при открытии/подборе
        }
    }
}
