package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes;

import java.util.function.IntUnaryOperator;
import java.util.function.UnaryOperator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.SafeMath;

@FunctionalInterface
public interface ByteUnaryOperator extends UnaryOperator<Byte>, IntUnaryOperator {
   byte apply(byte var1);

   static ByteUnaryOperator identity() {
      return i -> i;
   }

   static ByteUnaryOperator negation() {
      return i -> (byte)(-i);
   }

   @Deprecated
   @Override
   default int applyAsInt(int x) {
      return this.apply(SafeMath.safeIntToByte(x));
   }

   @Deprecated
   default Byte apply(Byte x) {
      return this.apply(x.byteValue());
   }
}
