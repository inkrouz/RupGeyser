package org.geysermc.geyser.api.skin;

public record SkinGeometry(String geometryName, String geometryData) {
   public static SkinGeometry WIDE = getLegacy(false);
   public static SkinGeometry SLIM = getLegacy(true);

   private static SkinGeometry getLegacy(boolean isSlim) {
      return new SkinGeometry("{\"geometry\" :{\"default\" :\"geometry.humanoid.custom" + (isSlim ? "Slim" : "") + "\"}}", "");
   }
}
