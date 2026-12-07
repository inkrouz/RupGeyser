package org.geysermc.geyser.util;

import java.util.function.BiConsumer;

@FunctionalInterface
public interface ThrowingBiConsumer<T, U> extends BiConsumer<T, U> {
   @Override
   default void accept(T t, U u) {
      try {
         this.acceptThrows(t, u);
      } catch (Throwable var4) {
         throw new RuntimeException(var4);
      }
   }

   void acceptThrows(T t, U u) throws Throwable;
}
