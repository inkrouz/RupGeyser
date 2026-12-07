package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.bytes;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntIterator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntIterators;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSpliterator;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSpliterators;

public interface ByteIterable extends Iterable<Byte> {
   ByteIterator iterator();

   default IntIterator intIterator() {
      return IntIterators.wrap(this.iterator());
   }

   default ByteSpliterator spliterator() {
      return ByteSpliterators.asSpliteratorUnknownSize(this.iterator(), 0);
   }

   default IntSpliterator intSpliterator() {
      return IntSpliterators.wrap(this.spliterator());
   }

   default void forEach(ByteConsumer action) {
      Objects.requireNonNull(action);
      this.iterator().forEachRemaining(action);
   }

   default void forEach(IntConsumer action) {
      this.forEach(action instanceof ByteConsumer ? (ByteConsumer)action : action::accept);
   }

   @Deprecated
   @Override
   default void forEach(Consumer<? super Byte> action) {
      this.forEach(action instanceof ByteConsumer ? (ByteConsumer)action : action::accept);
   }
}
