package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.paper;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.bukkit.World;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.TypeToken;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.internal.BukkitBrigadierMapper;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.internal.CraftBukkitReflection;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.paper.parser.KeyedWorldParser;

@API(
   status = Status.INTERNAL
)
final class PaperBrigadierMappings {
   private PaperBrigadierMappings() {
   }

   static <C> void register(@NonNull final BukkitBrigadierMapper<C> mapper) {
      Class<?> keyed = CraftBukkitReflection.findClass("org.bukkit.Keyed");
      if (keyed != null && keyed.isAssignableFrom(World.class)) {
         mapper.mapSimpleNMS(new TypeToken<KeyedWorldParser<C>>() {
         }, "resource_location", true);
      }
   }
}
