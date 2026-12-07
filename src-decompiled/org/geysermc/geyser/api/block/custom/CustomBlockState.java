package org.geysermc.geyser.api.block.custom;

import java.util.Map;

public interface CustomBlockState {
   CustomBlockData block();

   String name();

   <T> T property(String propertyName);

   Map<String, Object> properties();

   public interface Builder {
      CustomBlockState.Builder booleanProperty(String propertyName, boolean value);

      CustomBlockState.Builder intProperty(String propertyName, int value);

      CustomBlockState.Builder stringProperty(String propertyName, String value);

      CustomBlockState build();
   }
}
