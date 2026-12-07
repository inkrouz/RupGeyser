package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects;

import java.util.SortedSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Size64;

public interface ObjectSortedSet<K> extends ObjectSet<K>, SortedSet<K>, ObjectBidirectionalIterable<K> {
   ObjectBidirectionalIterator<K> iterator(K var1);

   @Override
   ObjectBidirectionalIterator<K> iterator();

   @Override
   default ObjectSpliterator<K> spliterator() {
      return ObjectSpliterators.asSpliteratorFromSorted(this.iterator(), Size64.sizeOf(this), 85, this.comparator());
   }

   ObjectSortedSet<K> subSet(K var1, K var2);

   ObjectSortedSet<K> headSet(K var1);

   ObjectSortedSet<K> tailSet(K var1);
}
