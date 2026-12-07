package org.geysermc.geyser.api.extension;

import java.nio.file.Path;
import org.geysermc.geyser.api.event.ExtensionEventBus;

public abstract class ExtensionLoader {
   protected abstract boolean isEnabled(Extension extension);

   protected abstract void setEnabled(Extension extension, boolean enabled);

   protected abstract Path dataFolder(Extension extension);

   protected abstract ExtensionDescription description(Extension extension);

   protected abstract ExtensionEventBus eventBus(Extension extension);

   protected abstract ExtensionLogger logger(Extension extension);

   protected abstract void loadAllExtensions(ExtensionManager extensionManager);

   protected void register(Extension extension, ExtensionManager extensionManager) {
      extensionManager.register(extension);
   }
}
