package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes;

import java.util.function.BinaryOperator;
import java.util.function.IntBinaryOperator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.SafeMath;

@FunctionalInterface
public interface ByteBinaryOperator extends BinaryOperator<Byte>, IntBinaryOperator {
   byte apply(byte var1, byte var2);

   @Deprecated
   @Override
   default int applyAsInt(int x, int y) {
      return this.apply(SafeMath.safeIntToByte(x), SafeMath.safeIntToByte(y));
   }

   @Deprecated
   default Byte apply(Byte x, Byte y) {
      return this.apply(x.byteValue(), y.byteValue());
   }
}
