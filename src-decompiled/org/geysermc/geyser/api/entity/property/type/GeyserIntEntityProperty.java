package org.geysermc.geyser.api.entity.property.type;

import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;

public interface GeyserIntEntityProperty extends GeyserEntityProperty<Integer> {
   int min();

   int max();
}
