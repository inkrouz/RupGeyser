package org.geysermc.geyser.registry.mappings;

import java.util.List;
import java.util.function.UnaryOperator;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomSkullsEvent;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.registry.mappings.util.CustomBlockMapping;
import org.geysermc.geyser.registry.mappings.versions.block.BlockMappingsReader_v1;
import org.geysermc.geyser.registry.mappings.versions.item.ItemMappingsReader_v1;
import org.geysermc.geyser.registry.mappings.versions.item.ItemMappingsReader_v2;
import org.geysermc.geyser.registry.mappings.versions.skull.SkullMappingsReader_v1;
import org.geysermc.geyser.registry.mappings.versions.waypoint.WaypointStyleMappingsReader_v1;

public record MappingsType<K, V>(String name, Int2ObjectMap<MappingsReader<K, V>> readers) {
   public static final MappingsType<String, CustomBlockMapping> BLOCKS = create("blocks", builder -> builder.with(1, new BlockMappingsReader_v1()));
   public static final MappingsType<Identifier, CustomItemDefinition> ITEMS = create(
      "items", builder -> builder.with(1, new ItemMappingsReader_v1()).with(2, new ItemMappingsReader_v2())
   );
   public static final MappingsType<GeyserDefineCustomSkullsEvent.SkullTextureType, List<String>> SKULLS = create(
      "skulls", builder -> builder.with(1, new SkullMappingsReader_v1())
   );
   public static final MappingsType<Identifier, CustomWaypointStyle> WAYPOINT_STYLES = create(
      "waypoint_styles", builder -> builder.with(1, new WaypointStyleMappingsReader_v1())
   );

   private static <K, V> MappingsType<K, V> create(String name, UnaryOperator<MappingsType.Builder<K, V>> builder) {
      return new MappingsType<>(name, Int2ObjectMaps.unmodifiable(builder.apply(new MappingsType.Builder<>()).readers));
   }

   private static class Builder<K, V> {
      private final Int2ObjectMap<MappingsReader<K, V>> readers = new Int2ObjectOpenHashMap<>();

      public MappingsType.Builder<K, V> with(int version, MappingsReader<K, V> reader) {
         this.readers.put(version, reader);
         return this;
      }
   }
}
