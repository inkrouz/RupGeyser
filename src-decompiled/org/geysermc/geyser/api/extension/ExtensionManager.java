package org.geysermc.geyser.api.extension;

import java.util.Collection;
import org.jspecify.annotations.Nullable;

public abstract class ExtensionManager {
   @Nullable
   public abstract Extension extension(String id);

   public abstract void enable(Extension extension);

   public abstract void disable(Extension extension);

   public abstract Collection<Extension> extensions();

   @Nullable
   public abstract ExtensionLoader extensionLoader();

   public abstract void register(Extension extension);

   protected final void loadAllExtensions(ExtensionLoader extensionLoader) {
      extensionLoader.loadAllExtensions(this);
   }
}
