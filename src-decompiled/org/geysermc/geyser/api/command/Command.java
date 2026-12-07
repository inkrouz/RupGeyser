package org.geysermc.geyser.api.command;

import java.util.Collections;
import java.util.List;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.util.TriState;

public interface Command {
   String name();

   String description();

   String permission();

   List<String> aliases();

   @Deprecated(
      forRemoval = true
   )
   default boolean isSuggestedOpOnly() {
      return false;
   }

   @Deprecated(
      forRemoval = true
   )
   default boolean isExecutableOnConsole() {
      return !this.isPlayerOnly();
   }

   boolean isPlayerOnly();

   boolean isBedrockOnly();

   @Deprecated(
      forRemoval = true
   )
   default List<String> subCommands() {
      return Collections.emptyList();
   }

   static <T extends CommandSource> Command.Builder<T> builder(Extension extension) {
      return GeyserApi.api().provider(Command.Builder.class, extension);
   }

   public interface Builder<T extends CommandSource> {
      Command.Builder<T> source(Class<? extends T> sourceType);

      Command.Builder<T> name(String name);

      Command.Builder<T> description(String description);

      Command.Builder<T> permission(String permission);

      @Deprecated
      Command.Builder<T> permission(String permission, TriState defaultValue);

      Command.Builder<T> aliases(List<String> aliases);

      @Deprecated(
         forRemoval = true
      )
      Command.Builder<T> suggestedOpOnly(boolean suggestedOpOnly);

      @Deprecated(
         forRemoval = true
      )
      Command.Builder<T> executableOnConsole(boolean executableOnConsole);

      Command.Builder<T> playerOnly(boolean playerOnly);

      Command.Builder<T> bedrockOnly(boolean bedrockOnly);

      @Deprecated(
         forRemoval = true
      )
      default Command.Builder<T> subCommands(List<String> subCommands) {
         return this;
      }

      Command.Builder<T> executor(CommandExecutor<T> executor);

      Command build();
   }
}
