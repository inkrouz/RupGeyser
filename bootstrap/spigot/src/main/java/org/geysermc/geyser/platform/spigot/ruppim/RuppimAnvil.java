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
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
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
        // по этой строке в консоли видно, что стоит новый jar
        plugin.getLogger().info("[Anvil] Наковальня Ruppim: без бирки, в меню зелий кнопка-наковальня открывает кастомную наковальню");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAnvil(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || event.useInteractedBlock() == Event.Result.DENY || block == null) return;
        if (block.getType() != Material.ANVIL && block.getType() != Material.CHIPPED_ANVIL && block.getType() != Material.DAMAGED_ANVIL) return;
        // Shift + ПКМ с предметом в руке - обычная постановка блока, как в ванили. Ванильное окно наковальни больше не открывается нигде.
        if (player.isSneaking() && (!player.getInventory().getItemInMainHand().isEmpty() || !player.getInventory().getItemInOffHand().isEmpty())) return;
        event.setCancelled(true);
        Menu menu = open(player, false);
        if (menu != null) menu.block = block.getLocation();
    }

    /** Кнопка-наковальня в меню зелий: предметы возвращаются игроку и открывается кастомная наковальня. */
    private void openCustom(Player player, Menu menu) {
        if (menu.switching) return;
        menu.switching = true;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline() || menu.closed) return;
            close(menu, player);
            player.closeInventory();
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && !player.isDead()) open(player, false);
            }, 4L);
        });
    }

    /** Кнопка-наковальня в кастомной наковальне: меню закрывается (предметы возвращаются игроку) и открывается обычная наковальня. */
    private void openVanilla(Player player, Menu menu) {
        if (menu.switching) return; // Bedrock на одно нажатие может прислать несколько кликов
        menu.switching = true;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline() || menu.closed) return;
            close(menu, player);
            player.closeInventory();
            // пауза, чтобы клиент успел закрыть окно на невидимой сущности
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline() || player.isDead()) return;
                // у блока - настоящая наковальня (изнашивается), через команду - без блока
                player.openAnvil(menu.block, menu.block == null);
            }, 4L);
        });
    }

    /** Ванильная наковальня не знает про кастомные чары и молча съела бы их вместе со вторым предметом. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareVanilla(org.bukkit.event.inventory.PrepareAnvilEvent event) {
        ItemStack second = event.getInventory().getItem(1);
        if (second == null || second.isEmpty()) return;
        for (var charm : RuppimRecipes.CHARMS) {
            if (RuppimRecipes.level(second, charm.id()) > 0) {
                event.setResult(null);
                return;
            }
        }
    }

    private Menu open(Player player, boolean potions) {
        Menu menu = new Menu(player.getUniqueId(), potions);
        menus.add(menu);
        if (player.openInventory(menu.inventory) == null) {
            menus.remove(menu);
            return null;
        }
        return menu;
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
            open(player, false);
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
        // Наковальня-кнопка: срабатывает от любого нажатия (в креативе и у Bedrock тип клика бывает не LEFT)
        if (slot == HELP && !menu.closed && event.getWhoClicked() instanceof Player clicker
                && menu.owner.equals(clicker.getUniqueId())) {
            event.setCancelled(true);
            if (menu.potions) openCustom(clicker, menu);
            else openVanilla(clicker, menu);
            return;
        }
        if (event.isShiftClick() && slot >= 0 && !menu.closed && event.getWhoClicked() instanceof Player shifter
                && menu.owner.equals(shifter.getUniqueId())) {
            event.setCancelled(true);
            quickMove(shifter, menu, event, slot);
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player) || !menu.owner.equals(player.getUniqueId()) || menu.closed
                || event.isShiftClick() || event.getClick() == ClickType.DOUBLE_CLICK || event.getAction() == InventoryAction.COLLECT_TO_CURSOR
                || event.getClick() == ClickType.CREATIVE || slot < 0) {
            event.setCancelled(true);
            return;
        }
        if (slot >= menu.inventory.getSize()) return;
        if (slot == FIRST || slot == SECOND) {
            // кладём ровно в тот слот, по которому нажали (не в первый пустой)
            event.setCancelled(true);
            if (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT) {
                place(player, menu, slot, event.getClick() == ClickType.RIGHT);
                menu.refresh();
            }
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
        // Результат остаётся на курсоре, как в ванили: игрок сам кладёт его в нужный слот, а не в первый пустой
        ItemStack cursor = player.getItemOnCursor();
        ItemStack output = result.item();
        boolean cursorEmpty = cursor == null || cursor.isEmpty();
        if (!cursorEmpty && (!cursor.isSimilar(output) || cursor.getAmount() + output.getAmount() > output.getMaxStackSize())) {
            player.sendMessage("Освободите курсор, чтобы забрать результат.");
            return;
        }
        // Resolve from current server slots and debit before handing out any output.
        menu.consume(FIRST, result.firstUsed());
        menu.consume(SECOND, result.secondUsed());
        menu.refresh();
        RuppimRecipes.pay(player, result);
        player.setItemOnCursor(cursorEmpty ? output : output.asQuantity(cursor.getAmount() + output.getAmount()));
    }

    /** Клик по слоту совмещения: предмет ложится ровно в этот слот, поведение как у обычного слота инвентаря. */
    private static void place(Player player, Menu menu, int slot, boolean right) {
        ItemStack cursor = player.getItemOnCursor();
        ItemStack current = menu.inventory.getItem(slot);
        boolean cursorEmpty = cursor == null || cursor.isEmpty();
        boolean slotEmpty = current == null || current.isEmpty();
        if (cursorEmpty && slotEmpty) return;
        if (cursorEmpty) {
            int take = right ? (current.getAmount() + 1) / 2 : current.getAmount();
            player.setItemOnCursor(current.asQuantity(take));
            menu.inventory.setItem(slot, take == current.getAmount() ? null : current.asQuantity(current.getAmount() - take));
        } else if (slotEmpty) {
            int put = right ? 1 : cursor.getAmount();
            menu.inventory.setItem(slot, cursor.asQuantity(put));
            player.setItemOnCursor(put == cursor.getAmount() ? null : cursor.asQuantity(cursor.getAmount() - put));
        } else if (cursor.isSimilar(current)) {
            int move = Math.min(current.getMaxStackSize() - current.getAmount(), right ? 1 : cursor.getAmount());
            if (move <= 0) return;
            menu.inventory.setItem(slot, current.asQuantity(current.getAmount() + move));
            player.setItemOnCursor(move == cursor.getAmount() ? null : cursor.asQuantity(cursor.getAmount() - move));
        } else {
            menu.inventory.setItem(slot, cursor);
            player.setItemOnCursor(current);
        }
    }

    /** Шифт-клик: из инвентаря игрока в свободный слот совмещения, из слота совмещения обратно игроку. */
    private void quickMove(Player player, Menu menu, InventoryClickEvent event, int slot) {
        ItemStack item = event.getCurrentItem();
        if (item == null || item.isEmpty()) return;
        if (slot == RESULT) {
            var result = menu.recipe();
            if (result == null || !RuppimRecipes.canPay(player, result)) return;
            menu.consume(FIRST, result.firstUsed());
            menu.consume(SECOND, result.secondUsed());
            RuppimRecipes.pay(player, result);
            give(player, result.item());
        } else if (slot < menu.inventory.getSize()) {
            if (slot != FIRST && slot != SECOND) return;
            menu.inventory.setItem(slot, null);
            give(player, item);
        } else {
            int target = menu.inventory.getItem(FIRST) == null ? FIRST : menu.inventory.getItem(SECOND) == null ? SECOND : -1;
            if (target < 0) return;
            menu.inventory.setItem(target, item.clone());
            event.getClickedInventory().setItem(event.getSlot(), null);
        }
        menu.refresh();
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

    private static ItemStack pane() {
        return icon(Material.GRAY_STAINED_GLASS_PANE, " ");
    }

    private static ItemStack icon(Material material, String name) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> meta.setDisplayName(name));
        return item;
    }

    private static final class Menu implements InventoryHolder {
        final UUID owner;
        final Inventory inventory;
        final boolean potions;
        boolean closed;
        boolean switching;
        /** Блок наковальни, с которого открыто меню; null - открыто командой. */
        org.bukkit.Location block;

        Menu(UUID owner, boolean potions) {
            this.owner = owner;
            this.potions = potions;
            // /potstack открывается обычным фейк-сундуком за спиной, наковальня - через невидимую сущность
            inventory = Bukkit.createInventory(this, 27, potions ? "Наковальня зелий" : InventoryEntityHolder.MARKER + "Наковальня");
            for (int i = 0; i < inventory.getSize(); i++) {
                if (i != FIRST && i != SECOND) inventory.setItem(i, pane());
            }
            inventory.setItem(HELP, potions ? icon(Material.ANVIL, "Кастомная наковальня (чары) - нажмите")
                    : icon(Material.ANVIL, "Обычная наковальня (переименовать, чинить)"));
            inventory.setItem(11, icon(Material.LIME_STAINED_GLASS_PANE, "+"));
            inventory.setItem(13, icon(Material.ARROW, "Результат →"));
            inventory.setItem(RESULT, icon(Material.BARRIER, "Нет результата"));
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
                inventory.setItem(RESULT, icon(Material.BARRIER, "Нет результата"));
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
