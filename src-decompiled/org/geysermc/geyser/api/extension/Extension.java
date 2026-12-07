package org.geysermc.geyser.api.extension;

import java.nio.file.Path;
import java.util.Objects;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.event.ExtensionEventBus;

public interface Extension extends EventRegistrar {
   default boolean isEnabled() {
      return this.extensionLoader().isEnabled(this);
   }

   default void setEnabled(boolean enabled) {
      this.extensionLoader().setEnabled(this, enabled);
   }

   default Path dataFolder() {
      return this.extensionLoader().dataFolder(this);
   }

   default ExtensionEventBus eventBus() {
      return this.extensionLoader().eventBus(this);
   }

   default ExtensionManager extensionManager() {
      return this.geyserApi().extensionManager();
   }

   default String name() {
      return this.description().name();
   }

   default ExtensionDescription description() {
      return this.extensionLoader().description(this);
   }

   default String rootCommand() {
      return this.description().id();
   }

   default ExtensionLogger logger() {
      return this.extensionLoader().logger(this);
   }

   default ExtensionLoader extensionLoader() {
      return Objects.requireNonNull(this.extensionManager().extensionLoader());
   }

   default GeyserApi geyserApi() {
      return GeyserApi.api();
   }

   default void disable() {
      this.setEnabled(false);
      this.eventBus().unregisterAll();
   }
}
