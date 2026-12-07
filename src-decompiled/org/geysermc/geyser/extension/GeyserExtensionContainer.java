package org.geysermc.geyser.extension;

import java.nio.file.Path;
import lombok.Generated;
import org.geysermc.geyser.api.event.ExtensionEventBus;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.extension.ExtensionDescription;
import org.geysermc.geyser.api.extension.ExtensionLoader;
import org.geysermc.geyser.api.extension.ExtensionLogger;

public class GeyserExtensionContainer {
   private final Extension extension;
   private final Path dataFolder;
   private final ExtensionDescription description;
   private final ExtensionLoader loader;
   private final ExtensionLogger logger;
   private final ExtensionEventBus eventBus;
   protected boolean enabled;

   @Generated
   public Extension extension() {
      return this.extension;
   }

   @Generated
   public Path dataFolder() {
      return this.dataFolder;
   }

   @Generated
   public ExtensionDescription description() {
      return this.description;
   }

   @Generated
   public ExtensionLoader loader() {
      return this.loader;
   }

   @Generated
   public ExtensionLogger logger() {
      return this.logger;
   }

   @Generated
   public ExtensionEventBus eventBus() {
      return this.eventBus;
   }

   @Generated
   public GeyserExtensionContainer(
      final Extension extension,
      final Path dataFolder,
      final ExtensionDescription description,
      final ExtensionLoader loader,
      final ExtensionLogger logger,
      final ExtensionEventBus eventBus
   ) {
      this.extension = extension;
      this.dataFolder = dataFolder;
      this.description = description;
      this.loader = loader;
      this.logger = logger;
      this.eventBus = eventBus;
   }
}
