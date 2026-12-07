package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Size64;

public interface ReferenceCollection<K> extends Collection<K>, ObjectIterable<K> {
   @Override
   ObjectIterator<K> iterator();

   @Override
   default ObjectSpliterator<K> spliterator() {
      return ObjectSpliterators.asSpliterator(this.iterator(), Size64.sizeOf(this), 64);
   }
}
