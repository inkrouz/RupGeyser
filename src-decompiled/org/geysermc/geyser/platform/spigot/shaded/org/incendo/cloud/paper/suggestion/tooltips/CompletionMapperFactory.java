package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.paper.suggestion.tooltips;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.audience.Audience;

@API(
   status = Status.INTERNAL,
   since = "2.0.0"
)
public interface CompletionMapperFactory {
   @NonNull
   static CompletionMapperFactory detectingRelocation() {
      return new CompletionMapperFactory.CompletionMapperFactoryImpl();
   }

   @NonNull
   CompletionMapper createMapper();

   public static final class CompletionMapperFactoryImpl implements CompletionMapperFactory {
      private CompletionMapperFactoryImpl() {
      }

      @NonNull
      @Override
      public CompletionMapper createMapper() {
         return (CompletionMapper)(Audience.class.isAssignableFrom(Player.class) ? new NativeCompletionMapper() : new ReflectiveCompletionMapper());
      }
   }
}
