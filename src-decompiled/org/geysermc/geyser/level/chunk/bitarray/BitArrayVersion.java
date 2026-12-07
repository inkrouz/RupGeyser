package org.geysermc.geyser.level.chunk.bitarray;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.util.MathUtils;

public enum BitArrayVersion {
   V16(16, 2, null),
   V8(8, 4, V16),
   V6(6, 5, V8),
   V5(5, 6, V6),
   V4(4, 8, V5),
   V3(3, 10, V4),
   V2(2, 16, V3),
   V1(1, 32, V2),
   V0(0, 0, V1);

   private static final BitArrayVersion[] VALUES = values();
   final byte bits;
   final byte entriesPerWord;
   final int maxEntryValue;
   final BitArrayVersion next;

   private BitArrayVersion(int bits, int entriesPerWord, BitArrayVersion next) {
      this.bits = (byte)bits;
      this.entriesPerWord = (byte)entriesPerWord;
      this.maxEntryValue = (1 << this.bits) - 1;
      this.next = next;
   }

   public static BitArrayVersion get(int version, boolean read) {
      for (BitArrayVersion ver : values()) {
         if (!read && ver.entriesPerWord <= version || read && ver.bits == version) {
            return ver;
         }
      }

      throw new IllegalArgumentException("Invalid palette version: " + version);
   }

   @Nullable
   public static BitArrayVersion forBitsCeil(int bits) {
      for (int i = VALUES.length - 1; i >= 0; i--) {
         BitArrayVersion version = VALUES[i];
         if (version.bits >= bits) {
            return version;
         }
      }

      return null;
   }

   public byte getId() {
      return this.bits;
   }

   public int getMaxEntryValue() {
      return this.maxEntryValue;
   }

   public BitArrayVersion next() {
      return this.next;
   }

   public BitArray createArray(int size) {
      return this.createArray(size, new int[MathUtils.ceil((float)size / (float)this.entriesPerWord)]);
   }

   public BitArray createArray(int size, int[] words) {
      if (this == V3 || this == V5 || this == V6) {
         return new PaddedBitArray(this, size, words);
      } else {
         return (BitArray)(this == V0 ? SingletonBitArray.INSTANCE : new Pow2BitArray(this, size, words));
      }
   }
}
