package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes;

public interface ByteHash {
   public interface Strategy {
      int hashCode(byte var1);

      boolean equals(byte var1, byte var2);
   }
}
