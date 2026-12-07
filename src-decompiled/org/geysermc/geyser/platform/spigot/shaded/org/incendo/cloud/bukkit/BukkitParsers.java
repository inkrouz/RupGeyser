package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit;

import java.lang.reflect.Method;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.TypeToken;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.annotation.specifier.AllowEmptySelection;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.annotation.specifier.DefaultNamespace;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.annotation.specifier.RequireExplicitNamespace;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.data.MultipleEntitySelector;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.data.MultiplePlayerSelector;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.internal.CraftBukkitReflection;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.BlockPredicateParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.EnchantmentParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.ItemStackPredicateParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.MaterialParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.NamespacedKeyParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.OfflinePlayerParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.PlayerParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.WorldParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.location.Location2DParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.location.LocationParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.selector.MultipleEntitySelectorParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.selector.MultiplePlayerSelectorParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.selector.SingleEntitySelectorParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser.selector.SinglePlayerSelectorParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.ParserParameters;

@API(
   status = Status.INTERNAL
)
public final class BukkitParsers {
   private BukkitParsers() {
   }

   public static <C> void register(final CommandManager<C> manager) {
      manager.parserRegistry()
         .registerParser(WorldParser.worldParser())
         .registerParser(MaterialParser.materialParser())
         .registerParser(PlayerParser.playerParser())
         .registerParser(OfflinePlayerParser.offlinePlayerParser())
         .registerParser(EnchantmentParser.enchantmentParser())
         .registerParser(LocationParser.locationParser())
         .registerParser(Location2DParser.location2DParser())
         .registerParser(SingleEntitySelectorParser.singleEntitySelectorParser())
         .registerParser(SinglePlayerSelectorParser.singlePlayerSelectorParser());
      manager.parserRegistry()
         .registerAnnotationMapper(
            AllowEmptySelection.class, (annotation, type) -> ParserParameters.single(BukkitParserParameters.ALLOW_EMPTY_SELECTOR_RESULT, annotation.value())
         );
      manager.parserRegistry()
         .registerParserSupplier(
            TypeToken.get(MultipleEntitySelector.class),
            parserParameters -> new MultipleEntitySelectorParser<>(parserParameters.get(BukkitParserParameters.ALLOW_EMPTY_SELECTOR_RESULT, true))
         );
      manager.parserRegistry()
         .registerParserSupplier(
            TypeToken.get(MultiplePlayerSelector.class),
            parserParameters -> new MultiplePlayerSelectorParser<>(parserParameters.get(BukkitParserParameters.ALLOW_EMPTY_SELECTOR_RESULT, true))
         );
      if (CraftBukkitReflection.classExists("org.bukkit.NamespacedKey")) {
         registerParserSupplierFor(manager, NamespacedKeyParser.class);
         manager.parserRegistry()
            .registerAnnotationMapper(
               RequireExplicitNamespace.class, (annotation, type) -> ParserParameters.single(BukkitParserParameters.REQUIRE_EXPLICIT_NAMESPACE, true)
            );
         manager.parserRegistry()
            .registerAnnotationMapper(
               DefaultNamespace.class, (annotation, type) -> ParserParameters.single(BukkitParserParameters.DEFAULT_NAMESPACE, annotation.value())
            );
      }

      if (manager.hasCapability(CloudBukkitCapabilities.BRIGADIER)) {
         registerParserSupplierFor(manager, ItemStackPredicateParser.class);
         registerParserSupplierFor(manager, BlockPredicateParser.class);
      }
   }

   private static void registerParserSupplierFor(final CommandManager<?> manager, @NonNull final Class<?> argumentClass) {
      try {
         Method registerParserSuppliers = argumentClass.getDeclaredMethod("registerParserSupplier", CommandManager.class);
         registerParserSuppliers.setAccessible(true);
         registerParserSuppliers.invoke(null, manager);
      } catch (ReflectiveOperationException var3) {
         throw new RuntimeException(var3);
      }
   }
}
