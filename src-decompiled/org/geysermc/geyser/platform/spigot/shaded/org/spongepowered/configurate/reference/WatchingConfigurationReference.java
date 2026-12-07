package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reference;

import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.util.concurrent.Executor;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurateException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ScopedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.ConfigurationLoader;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reactive.Disposable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reactive.Subscriber;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util.UnmodifiableCollections;

class WatchingConfigurationReference<N extends ScopedConfigurationNode<N>> extends ManualConfigurationReference<N> implements Subscriber<WatchEvent<?>> {
   private volatile boolean saveSuppressed;
   @Nullable
   private Disposable disposable;

   WatchingConfigurationReference(final ConfigurationLoader<? extends N> loader, final Executor taskExecutor) {
      super(loader, taskExecutor);
   }

   @Override
   public void save(final ConfigurationNode newNode) throws ConfigurateException {
      synchronized (this.loader()) {
         try {
            this.saveSuppressed = true;
            super.save(newNode);
         } finally {
            this.saveSuppressed = false;
         }
      }
   }

   @Override
   public void close() {
      super.close();
      if (this.disposable != null) {
         this.disposable.dispose();
         this.disposable = null;
      }
   }

   public void submit(final WatchEvent<?> item) {
      if (!this.saveSuppressed || item.kind() == StandardWatchEventKinds.ENTRY_MODIFY) {
         try {
            this.load();
         } catch (Exception var3) {
            this.errorListener.submit(UnmodifiableCollections.immutableMapEntry(ConfigurationReference.ErrorPhase.LOADING, var3));
         }
      }
   }

   @Override
   public void onError(final Throwable thrown) {
      this.errorListener.submit(UnmodifiableCollections.immutableMapEntry(ConfigurationReference.ErrorPhase.UNKNOWN, thrown));
   }

   @Override
   public void onClose() {
      this.close();
   }

   void disposable(final Disposable disposable) {
      this.disposable = disposable;
   }
}
