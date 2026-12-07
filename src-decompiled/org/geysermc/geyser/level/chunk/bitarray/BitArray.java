package org.geysermc.geyser.level.chunk.bitarray;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.common.util.VarInts;

public interface BitArray {
   void set(int index, int value);

   int get(int index);

   int size();

   default void writeSizeToNetwork(ByteBuf buffer, int size) {
      VarInts.writeInt(buffer, size);
   }

   int[] getWords();

   BitArrayVersion getVersion();

   BitArray copy();
}
