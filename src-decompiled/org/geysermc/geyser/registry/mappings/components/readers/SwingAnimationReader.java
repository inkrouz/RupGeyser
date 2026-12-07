package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonElement;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaSwingAnimation;
import org.geysermc.geyser.item.custom.impl.JavaSwingAnimationImpl;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.components.DataComponentReader;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class SwingAnimationReader extends DataComponentReader<JavaSwingAnimation> {
   public SwingAnimationReader() {
      super(JavaItemDataComponents.SWING_ANIMATION);
   }

   protected JavaSwingAnimation readDataComponent(@NonNull JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      return new JavaSwingAnimationImpl(MappingsUtil.readOrDefault(element, "duration", NodeReader.POSITIVE_INT, 6, context));
   }
}
