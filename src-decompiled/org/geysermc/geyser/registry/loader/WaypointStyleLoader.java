package org.geysermc.geyser.registry.loader;

import java.util.Map;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.waypoint.CustomWaypointStyle;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.mappings.MappingsConfigReader;
import org.geysermc.geyser.registry.mappings.MappingsType;

public class WaypointStyleLoader implements RegistryLoader<MappingsType<Identifier, CustomWaypointStyle>, Map<Identifier, CustomWaypointStyle>> {
   public Map<Identifier, CustomWaypointStyle> load(MappingsType<Identifier, CustomWaypointStyle> input) {
      Map<Identifier, CustomWaypointStyle> map = new Object2ObjectOpenHashMap<>();
      MappingsConfigReader.loadCustomMappingsFromJson(input, map::put);
      if (!map.isEmpty()) {
         GeyserImpl.getInstance().getLogger().info("Registered " + map.size() + " custom waypoint styles");
      }

      return map;
   }
}
