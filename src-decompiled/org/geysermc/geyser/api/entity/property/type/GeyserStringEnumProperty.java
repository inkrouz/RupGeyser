package org.geysermc.geyser.api.entity.property.type;

import java.util.List;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;

public interface GeyserStringEnumProperty extends GeyserEntityProperty<String> {
   List<String> values();
}
