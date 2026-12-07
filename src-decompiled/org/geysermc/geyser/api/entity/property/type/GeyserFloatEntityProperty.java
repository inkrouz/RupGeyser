package org.geysermc.geyser.api.entity.property.type;

import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;

public interface GeyserFloatEntityProperty extends GeyserEntityProperty<Float> {
   float min();

   float max();
}
