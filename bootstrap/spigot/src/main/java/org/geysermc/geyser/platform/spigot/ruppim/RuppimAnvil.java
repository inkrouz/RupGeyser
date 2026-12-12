package org.geysermc.geyser.platform.spigot.ruppim;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.geyser.util.InventoryEntityHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.UUID;

public final class RuppimAnvil implements Listener {
    private static final int FIRST = 10, SECOND = 12, RESULT = 15, HELP = 4;
    private final JavaPlugin plugin;
    private final Set<Menu> menus = Collections.newSetFromMap(new IdentityHashMap<>());

    public RuppimAnvil(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAnvil(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || event.useInteractedBlock() == Event.Result.DENY || player.isSneaking() || block == null) return;
        if (block.getType() != Material.ANVIL && block.getType() != Material.CHIPPED_ANVIL && block.getType() != Material.DAMAGED_ANVIL) return;
        event.setCancelled(true);
        open(player);
    }

    private void open(Player player) {
        open(player, false);
    }

    private void open(Player player, boolean potions) {
        Menu menu = new Menu(player.getUniqueId(), potions);
        menus.add(menu);
        if (player.openInventory(menu.inventory) == null) menus.remove(menu);
    }

    public boolean command(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Команда доступна игроку в игре.");
            return true;
        }
        if (command.getName().equals("potstack")) {
            open(player, true);
        } else if (command.getName().equals("rup-anvil")) {
            if (args.length != 0) return false;
            open(player);
        } else {
            if (args.length == 2) {
                try {
                    ItemStack book = RuppimRecipes.book(args[0], Integer.parseInt(args[1]));
                    if (book != null) {
                        give(player, book);
                        return true;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            sender.sendMessage("Чары: " + String.join(", ", RuppimRecipes.CHARMS.stream().map(RuppimRecipes.Charm::id).toList())
                    + "; повышенные уровни: protection, unbreaking, sharpness, efficiency, fortune.");
            return false;
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Menu menu)) return;
        int slot = event.getRawSlot();
        if (!(event.getWhoClicked() instanceof Player player) || !menu.owner.equals(player.getUniqueId()) || menu.closed
                || event.isShiftClick() || event.getClick() == ClickType.DOUBLE_CLICK || event.getAction() == InventoryAction.COLLECT_TO_CURSOR
                || event.getClick() == ClickType.CREATIVE || slot < 0) {
            event.setCancelled(true);
            return;
        }
        if (slot >= menu.inventory.getSize()) return;
        if ((slot == FIRST || slot == SECOND) && (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT)) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!menu.closed) menu.refresh();
            });
            return;
        }
        event.setCancelled(true);
        if (slot != RESULT || (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT)) return;
        var result = menu.recipe();
        if (result == null) return;
        if (!RuppimRecipes.canPay(player, result)) {
            player.sendMessage(result.levels() > 39 ? "Слишком дорого (больше 39 уровней)." : "Нужно уровней: " + result.levels());
            return;
        }
        // Resolve from current server slots and debit before handing out any output.
        menu.consume(FIRST, result.firstUsed());
        menu.consume(SECOND, result.secondUsed());
        menu.refresh();
        RuppimRecipes.pay(player, result);
        give(player, result.item());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Menu menu
                && (menu.closed || event.getRawSlots().stream().anyMatch(slot -> slot < menu.inventory.getSize()))) event.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player && event.getInventory().getHolder() instanceof Menu menu
                && menu.owner.equals(player.getUniqueId())) close(menu, player);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof Menu menu) || menu.closed || event.getKeepInventory()) return;
        menu.closed = true;
        menus.remove(menu);
        for (int slot : new int[]{FIRST, SECOND}) {
            ItemStack item = menu.inventory.getItem(slot);
            if (item != null && !item.isEmpty()) event.getDrops().add(item.clone());
        }
        menu.inventory.clear();
    }

    public void shutdown() {
        for (Menu menu : new ArrayList<>(menus)) {
            Player player = Bukkit.getPlayer(menu.owner);
            if (player != null) {
                close(menu, player);
                if (player.getOpenInventory().getTopInventory().getHolder() == menu) player.closeInventory();
            }
        }
        menus.clear();
    }

    private void close(Menu menu, Player player) {
        if (menu.closed) return;
        menu.closed = true;
        menus.remove(menu);
        ItemStack first = menu.inventory.getItem(FIRST);
        ItemStack second = menu.inventory.getItem(SECOND);
        menu.inventory.clear();
        give(player, first);
        give(player, second);
    }

    static void give(Player player, ItemStack item) {
        if (item == null || item.isEmpty()) return;
        player.getInventory().addItem(item.clone()).values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
    }

    private static ItemStack icon(Material material, String name) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> meta.setDisplayName(name));
        return item;
    }

    private static final class Menu implements InventoryHolder {
        final UUID owner;
        final Inventory inventory;
        boolean closed;

        Menu(UUID owner, boolean potions) {
            this.owner = owner;
            // /potstack открывается обычным фейк-сундуком за спиной, наковальня - через невидимую сущность
            inventory = Bukkit.createInventory(this, 27, potions ? "Наковальня зелий" : InventoryEntityHolder.MARKER + "Наковальня");
            inventory.setItem(HELP, icon(Material.NAME_TAG, potions ? "Положите по зелью в обе пустые ячейки, поровну" : "Сменить имя или открыть ванильную наковальню: Shift + ПКМ"));
            inventory.setItem(11, icon(Material.ANVIL, "+"));
            inventory.setItem(13, icon(Material.ARROW, "Результат →"));
        }

        @Override
        public Inventory getInventory() { return inventory; }

        RuppimRecipes.Result recipe() { return RuppimRecipes.compute(inventory.getItem(FIRST), inventory.getItem(SECOND)); }

        void consume(int slot, int count) {
            ItemStack item = inventory.getItem(slot);
            inventory.setItem(slot, item.getAmount() == count ? null : item.asQuantity(item.getAmount() - count));
        }

        void refresh() {
            var result = recipe();
            if (result == null) {
                inventory.setItem(RESULT, null);
                return;
            }
            ItemStack preview = result.item().clone();
            preview.editMeta(meta -> {
                var lore = meta.getLore() == null ? new ArrayList<String>() : new ArrayList<>(meta.getLore());
                lore.add("Стоимость: " + result.levels() + " ур. (нажмите, чтобы забрать)");
                meta.setLore(lore);
            });
            inventory.setItem(RESULT, preview);
        }
    }
}
