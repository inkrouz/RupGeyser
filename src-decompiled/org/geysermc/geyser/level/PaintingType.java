package org.geysermc.geyser.level;

import java.util.Locale;
import lombok.Generated;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;

public enum PaintingType {
   KEBAB("Kebab", 1, 1),
   AZTEC("Aztec", 1, 1),
   ALBAN("Alban", 1, 1),
   AZTEC2("Aztec2", 1, 1),
   BOMB("Bomb", 1, 1),
   PLANT("Plant", 1, 1),
   WASTELAND("Wasteland", 1, 1),
   WANDERER("Wanderer", 1, 2),
   GRAHAM("Graham", 1, 2),
   POOL("Pool", 2, 1),
   COURBET("Courbet", 2, 1),
   SUNSET("Sunset", 2, 1),
   SEA("Sea", 2, 1),
   CREEBET("Creebet", 2, 1),
   MATCH("Match", 2, 2),
   BUST("Bust", 2, 2),
   STAGE("Stage", 2, 2),
   VOID("Void", 2, 2),
   SKULL_AND_ROSES("SkullAndRoses", 2, 2),
   WITHER("Wither", 2, 2),
   FIGHTERS("Fighters", 4, 2),
   SKELETON("Skeleton", 4, 3),
   DONKEY_KONG("DonkeyKong", 4, 3),
   POINTER("Pointer", 4, 4),
   PIGSCENE("Pigscene", 4, 4),
   BURNING_SKULL("BurningSkull", 4, 4),
   EARTH("Earth", 2, 2),
   WIND("Wind", 2, 2),
   WATER("Water", 2, 2),
   FIRE("Fire", 2, 2),
   MEDITATIVE("meditative", 1, 1),
   PRAIRIE_RIDE("prairie_ride", 1, 2),
   BAROQUE("baroque", 2, 2),
   HUMBLE("humble", 2, 2),
   UNPACKED("unpacked", 4, 4),
   BACKYARD("backyard", 3, 4),
   BOUQUET("bouquet", 3, 3),
   CAVEBIRD("cavebird", 3, 3),
   CHANGING("changing", 4, 2),
   COTAN("cotan", 3, 3),
   ENDBOSS("endboss", 3, 3),
   FERN("fern", 3, 3),
   FINDING("finding", 4, 2),
   LOWMIST("lowmist", 4, 2),
   ORB("orb", 4, 4),
   OWLEMONS("owlemons", 3, 3),
   PASSAGE("passage", 4, 2),
   POND("pond", 3, 4),
   SUNFLOWERS("sunflowers", 3, 3),
   TIDES("tides", 3, 3),
   DENNIS("dennis", 3, 3);

   private static final PaintingType[] VALUES = values();
   private final String bedrockName;
   private final int width;
   private final int height;

   public static PaintingType getByName(Key key) {
      if (!key.namespace().equals("minecraft")) {
         return KEBAB;
      } else {
         for (PaintingType paintingName : VALUES) {
            if (paintingName.name().toLowerCase(Locale.ROOT).equals(key.value())) {
               return paintingName;
            }
         }

         return KEBAB;
      }
   }

   @Generated
   private PaintingType(final String bedrockName, final int width, final int height) {
      this.bedrockName = bedrockName;
      this.width = width;
      this.height = height;
   }

   @Generated
   public String getBedrockName() {
      return this.bedrockName;
   }

   @Generated
   public int getWidth() {
      return this.width;
   }

   @Generated
   public int getHeight() {
      return this.height;
   }
}
