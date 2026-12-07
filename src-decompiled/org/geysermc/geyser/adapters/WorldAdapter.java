package org.geysermc.geyser.adapters;

import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;

public abstract class WorldAdapter<T> {
   public abstract int getBlockAt(T var1, int var2, int var3, int var4);

   public abstract IntList getAllBlockStates();

   public String[] getBiomeSuggestions(boolean tags) {
      return null;
   }
}
