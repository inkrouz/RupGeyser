package org.geysermc.geyser.api.block.custom.component;

public record TransformationComponent(int rx, int ry, int rz, float sx, float sy, float sz, float tx, float ty, float tz) {
   public TransformationComponent(int rx, int ry, int rz) {
      this(rx, ry, rz, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F);
   }

   public TransformationComponent(int rx, int ry, int rz, float sx, float sy, float sz) {
      this(rx, ry, rz, sx, sy, sz, 0.0F, 0.0F, 0.0F);
   }
}
