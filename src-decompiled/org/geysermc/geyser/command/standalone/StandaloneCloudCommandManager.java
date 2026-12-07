package org.geysermc.geyser.command.standalone;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.lifecycle.GeyserRegisterPermissionsEvent;
import org.geysermc.geyser.api.permission.PermissionChecker;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.execution.ExecutionCoordinator;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.internal.CommandRegistrationHandler;
import org.geysermc.geyser.util.FileUtils;

public class StandaloneCloudCommandManager extends CommandManager<GeyserCommandSource> {
   private final GeyserImpl geyser;
   private final List<PermissionChecker> permissionCheckers = new ArrayList<>();
   private final Set<String> basePermissions = new ObjectOpenHashSet<>();
   private final Set<String> baseDeniedPermissions = new ObjectOpenHashSet<>();

   public StandaloneCloudCommandManager(GeyserImpl geyser) {
      super(ExecutionCoordinator.simpleCoordinator(), CommandRegistrationHandler.nullCommandRegistrationHandler());
      this.geyser = geyser;
      geyser.getEventBus().fire(this.permissionCheckers::add);

      try {
         File permissionsFile = geyser.getBootstrap().getConfigFolder().resolve("permissions.yml").toFile();
         FileUtils.fileOrCopiedFromResource(permissionsFile, "permissions.yml", geyser.getBootstrap());
         PermissionConfiguration config = FileUtils.loadConfig(permissionsFile, PermissionConfiguration.class);
         this.basePermissions.addAll(config.getDefaultPermissions());
         this.baseDeniedPermissions.addAll(config.getDefaultDeniedPermissions());
      } catch (Exception var4) {
         geyser.getLogger().error("Failed to load permissions.yml - proceeding without it", var4);
      }
   }

   public void fireRegisterPermissionsEvent() {
      this.geyser.getEventBus().fire((GeyserRegisterPermissionsEvent)(permission, def) -> {
         Objects.requireNonNull(permission, "permission");
         Objects.requireNonNull(def, "permission default for " + permission);
         if (!permission.isBlank() && def != TriState.NOT_SET) {
            GeyserImpl.getInstance().getLogger().debug("Registering permission %s with permission default %s", permission, def);
            if (def == TriState.TRUE) {
               this.baseDeniedPermissions.remove(permission);
               this.basePermissions.add(permission);
            } else {
               this.basePermissions.remove(permission);
               this.baseDeniedPermissions.add(permission);
            }
         }
      });
   }

   public boolean hasPermission(@NonNull GeyserCommandSource sender, @NonNull String permission) {
      if (sender.isConsole()) {
         return true;
      } else if (permission.isBlank()) {
         return true;
      } else {
         for (PermissionChecker checker : this.permissionCheckers) {
            Boolean result = checker.hasPermission(sender, permission).toBoolean();
            if (result != null) {
               return result;
            }
         }

         return this.baseDeniedPermissions.contains(permission) ? false : this.basePermissions.contains(permission);
      }
   }
}
