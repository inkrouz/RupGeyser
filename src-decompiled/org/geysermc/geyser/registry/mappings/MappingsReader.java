package org.geysermc.geyser.registry.mappings;

import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.function.BiConsumer;

@FunctionalInterface
public interface MappingsReader<K, V> {
   void read(Path file, JsonObject mappings, BiConsumer<K, V> consumer);
}
