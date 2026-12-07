package org.geysermc.geyser.api.block.custom.property;

import java.util.List;

public interface CustomBlockProperty<T> {
   String name();

   List<T> values();

   PropertyType type();
}
