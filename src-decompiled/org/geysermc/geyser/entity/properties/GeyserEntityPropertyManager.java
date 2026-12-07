package org.geysermc.geyser.entity.properties;

import java.util.List;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperty;
import org.cloudburstmc.protocol.bedrock.data.entity.FloatEntityProperty;
import org.cloudburstmc.protocol.bedrock.data.entity.IntEntityProperty;
import org.geysermc.geyser.entity.properties.type.PropertyType;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;

public class GeyserEntityPropertyManager {
   private final GeyserEntityProperties properties;
   private final Object2ObjectMap<String, IntEntityProperty> intEntityProperties = new Object2ObjectArrayMap<>();
   private final Object2ObjectMap<String, FloatEntityProperty> floatEntityProperties = new Object2ObjectArrayMap<>();

   public GeyserEntityPropertyManager(GeyserEntityProperties properties) {
      this.properties = properties;

      for (PropertyType<?, ?> property : properties.getProperties()) {
         String name = property.identifier().toString();
         int index = properties.getPropertyIndex(name);
         this.addProperty(name, property.defaultValue(index));
      }
   }

   public <T> void addProperty(PropertyType<T, ? extends EntityProperty> propertyType, T value) {
      int index = this.properties.getPropertyIndex(propertyType.identifier().toString());
      this.addProperty(propertyType.identifier().toString(), propertyType.createValue(index, value));
   }

   private void addProperty(String propertyName, EntityProperty entityProperty) {
      if (entityProperty instanceof FloatEntityProperty floatEntityProperty) {
         this.floatEntityProperties.put(propertyName, floatEntityProperty);
      } else if (entityProperty instanceof IntEntityProperty intEntityProperty) {
         this.intEntityProperties.put(propertyName, intEntityProperty);
      }
   }

   public boolean hasFloatProperties() {
      return !this.floatEntityProperties.isEmpty();
   }

   public boolean hasIntProperties() {
      return !this.intEntityProperties.isEmpty();
   }

   public boolean hasProperties() {
      return this.hasFloatProperties() || this.hasIntProperties();
   }

   public void applyIntProperties(List<IntEntityProperty> properties) {
      properties.addAll(this.intEntityProperties.values());
      this.intEntityProperties.clear();
   }

   public void applyFloatProperties(List<FloatEntityProperty> properties) {
      properties.addAll(this.floatEntityProperties.values());
      this.floatEntityProperties.clear();
   }

   public NbtMap toNbtMap(String entityType) {
      return this.properties.toNbtMap(entityType);
   }
}
