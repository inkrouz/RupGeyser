package org.geysermc.geyser.item.hashing.data.entity;

public enum TropicalFishPattern {
   KOB(TropicalFishPattern.Base.SMALL, 0),
   SUNSTREAK(TropicalFishPattern.Base.SMALL, 1),
   SNOOPER(TropicalFishPattern.Base.SMALL, 2),
   DASHER(TropicalFishPattern.Base.SMALL, 3),
   BRINELY(TropicalFishPattern.Base.SMALL, 4),
   SPOTTY(TropicalFishPattern.Base.SMALL, 5),
   FLOPPER(TropicalFishPattern.Base.LARGE, 0),
   STRIPEY(TropicalFishPattern.Base.LARGE, 1),
   GLITTER(TropicalFishPattern.Base.LARGE, 2),
   BLOCKFISH(TropicalFishPattern.Base.LARGE, 3),
   BETTY(TropicalFishPattern.Base.LARGE, 4),
   CLAYFISH(TropicalFishPattern.Base.LARGE, 5);

   private final int packedId;

   private TropicalFishPattern(TropicalFishPattern.Base base, int id) {
      this.packedId = base.ordinal() | id << 8;
   }

   public static TropicalFishPattern fromPackedId(int packedId) {
      for (TropicalFishPattern pattern : values()) {
         if (pattern.packedId == packedId) {
            return pattern;
         }
      }

      throw new IllegalArgumentException("Illegal packed tropical fish pattern ID");
   }

   static enum Base {
      SMALL,
      LARGE;
   }
}
