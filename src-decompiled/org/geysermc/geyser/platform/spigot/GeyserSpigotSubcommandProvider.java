package org.geysermc.geyser.platform.spigot;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.command.SubcommandProvider;
import org.geysermc.geyser.session.GeyserSession;

public final class GeyserSpigotSubcommandProvider implements SubcommandProvider, Listener {
   private static final long BUDGET_NANOS = 2000000L;
   private static final long SLOW_NANOS = 25000000L;
   private static final int MAX_STRIKES = 3;
   private static final int MAX_SUBCOMMANDS = 80;
   private static final int MAX_LENGTH = 40;
   private static final int MAX_PLAYER_WAITS = 10;
   private static final Pattern VALID = Pattern.compile("[\\p{L}\\p{N}_.\\-+*]{1,40}");
   private final Plugin plugin;
   private final Logger logger;
   private final Map<UUID, Map<String, List<String>>> cache = new ConcurrentHashMap<>();
   private final Map<UUID, GeyserSpigotSubcommandProvider.Job> activeJobs = new ConcurrentHashMap<>();
   private final Map<Command, Integer> strikes = new IdentityHashMap<>();
   private CommandMap commandMap;
   private boolean commandMapSearched;

   public GeyserSpigotSubcommandProvider(Plugin plugin) {
      this.plugin = plugin;
      this.logger = plugin.getLogger();
   }

   @Override
   public List<String> getCached(GeyserSession session, String command) {
      Map<String, List<String>> byCommand = this.cache.get(session.getPlayerEntity().uuid());
      if (byCommand == null) {
         return List.of();
      } else {
         List<String> result = byCommand.get(command.toLowerCase(Locale.ROOT));
         return result != null ? result : List.of();
      }
   }

   @Override
   public void refresh(GeyserSession session, Runnable onChange) {
      UUID uuid = session.getPlayerEntity().uuid();
      Bukkit.getScheduler().runTask(this.plugin, () -> {
         GeyserSpigotSubcommandProvider.Job job = new GeyserSpigotSubcommandProvider.Job(uuid, onChange);
         GeyserSpigotSubcommandProvider.Job previous = this.activeJobs.put(uuid, job);
         if (previous != null) {
            previous.cancelled = true;
         }

         job.run();
      });
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      UUID uuid = event.getPlayer().getUniqueId();
      this.cache.remove(uuid);
      GeyserSpigotSubcommandProvider.Job job = this.activeJobs.remove(uuid);
      if (job != null) {
         job.cancelled = true;
      }
   }

   private CommandMap commandMap() {
      if (!this.commandMapSearched) {
         this.commandMapSearched = true;

         try {
            Method method = Bukkit.getServer().getClass().getMethod("getCommandMap");
            this.commandMap = (CommandMap)method.invoke(Bukkit.getServer());
         } catch (Throwable var2) {
            this.logger.warning("[Geyser] Не удалось получить список команд сервера, подсказки подкоманд для Bedrock отключены: " + var2);
         }
      }

      return this.commandMap;
   }

   private static boolean hasTabCompleter(PluginCommand command) {
      TabCompleter completer = command.getTabCompleter();
      return completer != null || command.getExecutor() instanceof TabCompleter;
   }

   private final class Job implements Runnable {
      private final UUID uuid;
      private final Runnable onChange;
      private volatile boolean cancelled;
      private int waits;
      private Player player;
      private Set<String> onlineNames;
      private List<Entry<Command, List<String>>> queue;
      private int position;
      private Map<String, List<String>> result;

      private Job(UUID uuid, Runnable onChange) {
         this.uuid = uuid;
         this.onChange = onChange;
      }

      @Override
      public void run() {
         if (!this.cancelled) {
            try {
               if (this.player == null && !this.start()) {
                  return;
               }

               this.step();
            } catch (Throwable var2) {
               GeyserSpigotSubcommandProvider.this.logger.warning("[Geyser] Ошибка при сборе подкоманд: " + var2);
               this.finish(false);
            }
         }
      }

      private boolean start() {
         this.player = Bukkit.getPlayer(this.uuid);
         if (this.player != null && this.player.isOnline()) {
            CommandMap map = GeyserSpigotSubcommandProvider.this.commandMap();
            if (map == null) {
               this.finish(false);
               return false;
            } else {
               this.onlineNames = new HashSet<>();

               for (Player online : Bukkit.getOnlinePlayers()) {
                  this.onlineNames.add(online.getName().toLowerCase(Locale.ROOT));
               }

               Map<Command, List<String>> labelsByCommand = new IdentityHashMap<>();

               for (Entry<String, Command> entry : map.getKnownCommands().entrySet()) {
                  Object var6 = entry.getValue();
                  if (var6 instanceof PluginCommand) {
                     PluginCommand pluginCommand = (PluginCommand)var6;
                     if (GeyserSpigotSubcommandProvider.hasTabCompleter(pluginCommand)
                        && GeyserSpigotSubcommandProvider.this.strikes.getOrDefault(pluginCommand, 0) < 3) {
                        labelsByCommand.computeIfAbsent(pluginCommand, $ -> new ArrayList<>()).add(entry.getKey().toLowerCase(Locale.ROOT));
                     }
                  }
               }

               this.queue = new ArrayList<>(labelsByCommand.entrySet());
               this.result = new ConcurrentHashMap<>();
               this.position = 0;
               return true;
            }
         } else {
            this.player = null;
            if (++this.waits <= 10) {
               Bukkit.getScheduler().runTaskLater(GeyserSpigotSubcommandProvider.this.plugin, this, 5L);
            } else {
               this.finish(false);
            }

            return false;
         }
      }

      private void step() {
         long started = System.nanoTime();

         while (this.position < this.queue.size()) {
            Entry<Command, List<String>> entry = this.queue.get(this.position++);
            Command command = entry.getKey();
            if (command.testPermissionSilent(this.player)) {
               List<String> subcommands = this.collect(command);
               if (!subcommands.isEmpty()) {
                  for (String label : entry.getValue()) {
                     this.result.put(label, subcommands);
                  }
               }
            }

            if (System.nanoTime() - started >= 2000000L) {
               break;
            }
         }

         if (this.position < this.queue.size()) {
            Bukkit.getScheduler().runTask(GeyserSpigotSubcommandProvider.this.plugin, this);
         } else {
            this.finish(true);
         }
      }

      private List<String> collect(Command command) {
         long begin = System.nanoTime();

         List<String> raw;
         try {
            raw = command.tabComplete(this.player, command.getName(), new String[]{""});
         } catch (Throwable var12) {
            this.strike(command);
            return List.of();
         }

         if (System.nanoTime() - begin >= 25000000L) {
            this.strike(command);
         }

         if (raw != null && !raw.isEmpty()) {
            List<String> subcommands = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            int playerNames = 0;
            int numbers = 0;

            for (String value : raw) {
               if (value != null) {
                  value = value.trim();
                  if (GeyserSpigotSubcommandProvider.VALID.matcher(value).matches()) {
                     String lower = value.toLowerCase(Locale.ROOT);
                     if (this.onlineNames.contains(lower)) {
                        playerNames++;
                     } else if (seen.add(lower)) {
                        if (lower.chars().allMatch(Character::isDigit)) {
                           numbers++;
                        }

                        subcommands.add(value);
                        if (subcommands.size() >= 80) {
                           break;
                        }
                     }
                  }
               }
            }

            if (!subcommands.isEmpty() && playerNames < subcommands.size() && numbers != subcommands.size()) {
               subcommands.sort(String.CASE_INSENSITIVE_ORDER);
               return List.copyOf(subcommands);
            } else {
               return List.of();
            }
         } else {
            return List.of();
         }
      }

      private void strike(Command command) {
         int count = GeyserSpigotSubcommandProvider.this.strikes.merge(command, 1, Integer::sum);
         if (count == 3) {
            GeyserSpigotSubcommandProvider.this.logger
               .warning(
                  "[Geyser] Команда /" + command.getName() + " отвечает с ошибками или слишком долго, подсказки подкоманд для неё отключены до перезапуска."
               );
         }
      }

      private void finish(boolean success) {
         GeyserSpigotSubcommandProvider.this.activeJobs.remove(this.uuid, this);
         if (success && !this.cancelled) {
            Map<String, List<String>> fresh = Map.copyOf(this.result);
            Map<String, List<String>> previous = GeyserSpigotSubcommandProvider.this.cache.put(this.uuid, fresh);
            if (!fresh.equals(previous == null ? Map.of() : previous)) {
               this.onChange.run();
            }
         }
      }
   }
}
