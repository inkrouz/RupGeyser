package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reactive;

import org.checkerframework.checker.interning.qual.InternedDistinct;

final class NoOpDisposable implements Disposable {
   @InternedDistinct
   static final NoOpDisposable INSTANCE = new NoOpDisposable();

   private NoOpDisposable() {
   }

   @Override
   public void dispose() {
   }
}
