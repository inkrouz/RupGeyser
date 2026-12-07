package org.geysermc.geyser.level.chunk.bitarray;

import io.netty.buffer.ByteBuf;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrays;

public class SingletonBitArray implements BitArray {
   public static final SingletonBitArray INSTANCE = new SingletonBitArray();

   private SingletonBitArray() {
   }

   @Override
   public void set(int index, int value) {
   }

   @Override
   public int get(int index) {
      return 0;
   }

   @Override
   public int size() {
      return 1;
   }

   @Override
   public void writeSizeToNetwork(ByteBuf buffer, int size) {
   }

   @Override
   public int[] getWords() {
      return IntArrays.EMPTY_ARRAY;
   }

   @Override
   public BitArrayVersion getVersion() {
      return BitArrayVersion.V0;
   }

   public SingletonBitArray copy() {
      return new SingletonBitArray();
   }
}
