package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonElement;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaTool;
import org.geysermc.geyser.item.custom.impl.JavaToolImpl;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.components.DataComponentReader;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class ToolReader extends DataComponentReader<JavaTool> {
   public ToolReader() {
      super(JavaItemDataComponents.TOOL);
   }

   protected JavaTool readDataComponent(@NonNull JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      return new JavaToolImpl(List.of(), 0.0F, MappingsUtil.readOrDefault(element, "can_destroy_blocks_in_creative", NodeReader.BOOLEAN, true, context));
   }
}
