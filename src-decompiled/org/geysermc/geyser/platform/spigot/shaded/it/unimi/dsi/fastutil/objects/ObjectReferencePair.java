package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects;

import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Pair;

public interface ObjectReferencePair<K, V> extends Pair<K, V> {
   static <K, V> ObjectReferencePair<K, V> of(K left, V right) {
      return new ObjectReferenceImmutablePair<>(left, right);
   }
}
