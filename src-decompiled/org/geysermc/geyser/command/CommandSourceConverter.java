package org.geysermc.geyser.command;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.SenderMapper;
import org.geysermc.geyser.session.GeyserSession;

public record CommandSourceConverter<S>(
   Class<S> senderType, Function<UUID, S> playerLookup, Supplier<S> consoleProvider, Function<S, GeyserCommandSource> commandSourceLookup
) implements SenderMapper<S, GeyserCommandSource> {
   public static <P, S> CommandSourceConverter<S> layered(
      Class<S> senderType,
      Function<UUID, P> playerLookup,
      Function<P, S> senderLookup,
      Supplier<S> consoleProvider,
      Function<S, GeyserCommandSource> commandSourceLookup
   ) {
      Function<UUID, S> lookup = uuid -> {
         P player = playerLookup.apply(uuid);
         return player == null ? null : senderLookup.apply(player);
      };
      return new CommandSourceConverter<>(senderType, lookup, consoleProvider, commandSourceLookup);
   }

   @NonNull
   public GeyserCommandSource map(@NonNull S base) {
      return this.commandSourceLookup.apply(base);
   }

   @NonNull
   public S reverse(GeyserCommandSource source) throws IllegalArgumentException {
      Object handle = source.handle();
      if (this.senderType.isInstance(handle)) {
         return this.senderType.cast(handle);
      } else if (source.isConsole()) {
         return this.consoleProvider.get();
      } else {
         if (!(source instanceof GeyserSession)) {
            GeyserLogger logger = GeyserImpl.getInstance().getLogger();
            if (logger.isDebug()) {
               logger.debug("Falling back to UUID for command sender lookup for a command source that is not a GeyserSession: " + source);
               Thread.dumpStack();
            }
         }

         UUID uuid = source.playerUuid();
         if (uuid != null) {
            return this.playerLookup.apply(uuid);
         } else {
            throw new IllegalArgumentException("failed to find sender for name=%s, uuid=%s".formatted(source.name(), source.playerUuid()));
         }
      }
   }
}
