package org.geysermc.geyser.api.block.custom.component;

import java.util.LinkedHashMap;
import java.util.Set;

public record PlacementConditions(Set<PlacementConditions.Face> allowedFaces, LinkedHashMap<String, PlacementConditions.BlockFilterType> blockFilters) {
   public static enum BlockFilterType {
      BLOCK,
      TAG;
   }

   public static enum Face {
      DOWN,
      UP,
      NORTH,
      SOUTH,
      WEST,
      EAST;
   }
}
