package org.geysermc.geyser.command;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.key.CloudKey;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.permission.Permission;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.permission.PermissionResult;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.permission.PredicatePermission;

public class GeyserPermission implements PredicatePermission<GeyserCommandSource> {
   private final boolean bedrockOnly;
   private final boolean playerOnly;
   private final String permission;
   private final CommandManager<GeyserCommandSource> manager;

   public GeyserPermission.Result testPermission(@NonNull GeyserCommandSource source) {
      if (this.bedrockOnly) {
         if (source.connection() == null) {
            return new GeyserPermission.Result(GeyserPermission.Result.Meta.NOT_BEDROCK);
         }
      } else if (this.playerOnly && source.isConsole()) {
         return new GeyserPermission.Result(GeyserPermission.Result.Meta.NOT_PLAYER);
      }

      return !this.permission.isBlank() && !this.manager.hasPermission(source, this.permission)
         ? new GeyserPermission.Result(GeyserPermission.Result.Meta.NO_PERMISSION)
         : new GeyserPermission.Result(GeyserPermission.Result.Meta.ALLOWED);
   }

   @NonNull
   @Override
   public CloudKey<Void> key() {
      return CloudKey.cloudKey(this.permission);
   }

   @Generated
   public GeyserPermission(final boolean bedrockOnly, final boolean playerOnly, final String permission, final CommandManager<GeyserCommandSource> manager) {
      this.bedrockOnly = bedrockOnly;
      this.playerOnly = playerOnly;
      this.permission = permission;
      this.manager = manager;
   }

   public final class Result implements PermissionResult {
      private final GeyserPermission.Result.Meta meta;

      private Result(GeyserPermission.Result.Meta meta) {
         this.meta = meta;
      }

      public GeyserPermission.Result.Meta meta() {
         return this.meta;
      }

      @Override
      public boolean allowed() {
         return this.meta == GeyserPermission.Result.Meta.ALLOWED;
      }

      @NonNull
      @Override
      public Permission permission() {
         return GeyserPermission.this;
      }

      public static enum Meta {
         NOT_BEDROCK,
         NOT_PLAYER,
         NO_PERMISSION,
         ALLOWED;
      }
   }
}
