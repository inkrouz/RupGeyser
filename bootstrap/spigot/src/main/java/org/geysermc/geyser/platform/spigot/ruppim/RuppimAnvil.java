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
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.geyser.GeyserImpl;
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
    /** Предметы игрока, пока открыта форма переименования: {первый слот, второй слот}. */
    private final java.util.Map<UUID, ItemStack[]> renaming = new java.util.HashMap<>();
    /** Игроки, у которых название ждём из чата. */
    private final Set<UUID> chatRename = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public RuppimAnvil(JavaPlugin plugin) {
        this.plugin = plugin;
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
        open(player);
    }

    /** Ванильная наковальня полностью заменена: любое её окно (команды, другие плагины) подменяется нашим меню. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onVanillaAnvil(InventoryOpenEvent event) {
        if (event.getInventory().getType() != InventoryType.ANVIL || !(event.getPlayer() instanceof Player player)) return;
        if (event.getInventory().getHolder() instanceof NativeHolder) return;
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && !(player.getOpenInventory().getTopInventory().getHolder() instanceof Menu)) open(player);
        });
    }

    /** Кнопка «Переименовать»: форма с полем ввода и кнопкой «Отправить», после неё предметы возвращаются в наковальню. */
    private void openRename(Player player, Menu menu) {
        UUID id = player.getUniqueId();
        if (renaming.containsKey(id)) return; // Bedrock на одно нажатие шлёт несколько событий: второй раз не обрабатываем
        ItemStack first = menu.inventory.getItem(FIRST);
        if (first == null || first.isEmpty()) {
            player.sendMessage("Положите предмет в первую ячейку (слева), затем нажмите на бирку.");
            return;
        }
        if (!GeyserImpl.getInstance().isBedrockPlayer(id)) {
            player.sendMessage("Переименование доступно игрокам Bedrock.");
            return;
        }
        // Предметы временно уходят в память, чтобы закрытие окна не вернуло их в инвентарь
        renaming.put(id, new ItemStack[]{first, menu.inventory.getItem(SECOND)});
        menu.inventory.setItem(FIRST, null);
        menu.inventory.setItem(SECOND, null);
        String current = first.hasItemMeta() && first.getItemMeta().hasDisplayName() ? first.getItemMeta().getDisplayName() : "";
        plugin.getLogger().info("[Anvil] " + player.getName() + ": переименование, открываю окно ввода");
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) {
                restore(player, false, null);
                return;
            }
            player.closeInventory();
            // пауза, чтобы клиент успел закрыть окно на невидимой сущности перед открытием настоящей наковальни
            Bukkit.getScheduler().runTaskLater(plugin, () -> openNative(player, first), 4L);
        });
    }

    /** Настоящее окно наковальни Bedrock с полем ввода названия. Результат забирается без опыта, предметы возвращаются в наше меню. */
    private void openNative(Player player, ItemStack first) {
        UUID id = player.getUniqueId();
        if (!renaming.containsKey(id)) return;
        if (!player.isOnline()) {
            restore(player, false, null);
            return;
        }
        Inventory inv = Bukkit.createInventory(new NativeHolder(), InventoryType.ANVIL);
        inv.setItem(0, first.clone());
        if (player.openInventory(inv) == null) {
            plugin.getLogger().warning("[Anvil] " + player.getName() + ": окно ввода не открылось, ввод через чат");
            chatPrompt(player);
        }
    }

    private static String renameText(Inventory inv) {
        if (!(inv instanceof org.bukkit.inventory.AnvilInventory anvil)) return null;
        String text = anvil.getRenameText();
        return text == null ? null : text.strip();
    }

    private static String colored(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareNative(org.bukkit.event.inventory.PrepareAnvilEvent event) {
        if (!(event.getInventory().getHolder() instanceof NativeHolder)) return;
        ItemStack base = event.getInventory().getItem(0);
        String text = renameText(event.getInventory());
        if (base == null || base.isEmpty() || text == null || text.isEmpty()) {
            event.setResult(null);
            return;
        }
        ItemStack result = base.clone();
        result.editMeta(meta -> meta.setDisplayName(colored(text)));
        event.setResult(result);
        event.getInventory().setRepairCost(1);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onNativeClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof NativeHolder)) return;
        event.setCancelled(true);
        if (event.getRawSlot() != 2 || !(event.getWhoClicked() instanceof Player player)) return;
        String text = renameText(event.getView().getTopInventory());
        if (text == null || text.isEmpty()) return;
        String name = colored(text);
        plugin.getLogger().info("[Anvil] " + player.getName() + ": новое название «" + name + "»");
        Bukkit.getScheduler().runTask(plugin, () -> restore(player, true, name));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onNativeDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof NativeHolder) event.setCancelled(true);
    }

    @EventHandler
    public void onNativeClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof NativeHolder) || !(event.getPlayer() instanceof Player player)) return;
        // закрыли окно без результата: предметы обратно в наше меню без изменений
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (renaming.containsKey(player.getUniqueId()) && !chatRename.contains(player.getUniqueId())) restore(player, true, null);
        });
    }

    private static final class NativeHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() { return null; }
    }

    /** Запасной способ, если клиент не принимает форму: название вводится одним сообщением в чат. */
    private void chatPrompt(Player player) {
        UUID id = player.getUniqueId();
        if (!renaming.containsKey(id) || !player.isOnline()) {
            restore(player, false, null);
            return;
        }
        chatRename.add(id);
        plugin.getLogger().info("[Anvil] " + player.getName() + ": форма не открылась, ввод названия через чат");
        player.sendMessage("Введите новое название предмета в чат. «-» убрать название, «отмена» оставить как есть (60 сек). Цвета: &c, &l ...");
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (chatRename.remove(id)) restore(player, true, null);
        }, 1200L);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChatRename(org.bukkit.event.player.AsyncPlayerChatEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        if (!chatRename.contains(id)) return;
        event.setCancelled(true);
        String text = event.getMessage().strip();
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!chatRename.remove(id)) return;
            if (text.equalsIgnoreCase("отмена") || text.equalsIgnoreCase("cancel")) {
                restore(player, true, null);
            } else {
                String name = text.equals("-") ? "" : org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
                plugin.getLogger().info("[Anvil] " + player.getName() + ": новое название (чат) «" + name + "»");
                restore(player, true, name);
            }
        });
    }

    /** Возвращает предметы из формы переименования обратно в наковальню (с новым названием, если оно задано). */
    private void restore(Player player, boolean reopen, String name) {
        chatRename.remove(player.getUniqueId());
        ItemStack[] items = renaming.remove(player.getUniqueId());
        if (items == null) return;
        if (name != null && items[0] != null) {
            items[0].editMeta(meta -> meta.setDisplayName(name.isEmpty() ? null : name));
        }
        if (!reopen || !player.isOnline()) {
            give(player, items[0]);
            give(player, items[1]);
            return;
        }
        Menu menu = open(player, false);
        if (menu == null) {
            give(player, items[0]);
            give(player, items[1]);
            return;
        }
        menu.inventory.setItem(FIRST, items[0]);
        menu.inventory.setItem(SECOND, items[1]);
        menu.refresh();
    }

    private void open(Player player) {
        open(player, false);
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
        // Бирка переименования: срабатывает от любого нажатия (в креативе и у Bedrock тип клика бывает не LEFT)
        if (slot == HELP && !menu.closed && event.getWhoClicked() instanceof Player tagClicker
                && menu.owner.equals(tagClicker.getUniqueId())) {
            event.setCancelled(true);
            openRename(tagClicker, menu);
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
        if (slot == HELP && (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT)) {
            openRename(player, menu);
            return;
        }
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
    public void onQuit(org.bukkit.event.player.PlayerQuitEvent event) {
        restore(event.getPlayer(), false, null); // вышел с открытой формой переименования - предметы в инвентарь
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
        for (UUID id : new ArrayList<>(renaming.keySet())) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) restore(player, false, null);
        }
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
        boolean closed;

        Menu(UUID owner, boolean potions) {
            this.owner = owner;
            // /potstack открывается обычным фейк-сундуком за спиной, наковальня - через невидимую сущность
            inventory = Bukkit.createInventory(this, 27, potions ? "Наковальня зелий" : InventoryEntityHolder.MARKER + "Наковальня");
            for (int i = 0; i < inventory.getSize(); i++) {
                if (i != FIRST && i != SECOND) inventory.setItem(i, pane());
            }
            inventory.setItem(HELP, icon(Material.NAME_TAG, potions ? "Положите по зелью в обе пустые ячейки" : "Положите предмет и книгу, материал или такой же предмет (нажмите на бирку, чтобы переименовать)"));
            inventory.setItem(11, icon(Material.ANVIL, "+"));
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
