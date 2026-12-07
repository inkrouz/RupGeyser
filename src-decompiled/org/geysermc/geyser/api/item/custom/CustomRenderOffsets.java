package org.geysermc.geyser.api.item.custom;

import org.jspecify.annotations.Nullable;

public record CustomRenderOffsets(@Nullable CustomRenderOffsets.Hand mainHand, @Nullable CustomRenderOffsets.Hand offhand) {
   public static record Hand(@Nullable CustomRenderOffsets.Offset firstPerson, @Nullable CustomRenderOffsets.Offset thirdPerson) {
   }

   public static record Offset(
      @Nullable CustomRenderOffsets.OffsetXYZ position, @Nullable CustomRenderOffsets.OffsetXYZ rotation, @Nullable CustomRenderOffsets.OffsetXYZ scale
   ) {
   }

   public static record OffsetXYZ(float x, float y, float z) {
   }
}
