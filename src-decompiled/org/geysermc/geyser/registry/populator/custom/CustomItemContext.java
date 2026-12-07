package org.geysermc.geyser.registry.populator.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.NonVanillaCustomItemDefinition;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponentGetter;
import org.geysermc.geyser.item.custom.ComponentConverters;
import org.geysermc.geyser.item.exception.InvalidItemComponentsException;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.registry.type.GeyserMappingItem;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public record CustomItemContext(
   CustomItemDefinition definition,
   DataComponents components,
   List<ResolvableComponent<?>> resolvableComponents,
   Optional<GeyserMappingItem> vanillaMapping,
   int customItemId,
   int protocolVersion
) {
   public static CustomItemContext createVanillaAndValidateComponents(
      Item javaItem, GeyserMappingItem vanillaMapping, CustomItemDefinition customItem, int customItemId, int protocolVersion, boolean firstPass
   ) throws InvalidItemComponentsException {
      return new CustomItemContext(customItem, checkComponents(customItem, javaItem, resolvable -> {
      }, firstPass), List.of(), Optional.of(vanillaMapping), customItemId, protocolVersion);
   }

   public static CustomItemContext createNonVanillaAndValidateComponents(
      NonVanillaCustomItemDefinition customItem, int customItemId, int protocolVersion, boolean firstPass
   ) throws InvalidItemComponentsException {
      List<ResolvableComponent<?>> resolvableComponents = new ArrayList<>();
      DataComponents components = checkComponents(customItem, null, resolvableComponents::add, firstPass);
      return new CustomItemContext(customItem, components, resolvableComponents, Optional.empty(), customItemId, protocolVersion);
   }

   private static DataComponents checkComponents(
      CustomItemDefinition definition, Item javaItem, Consumer<ResolvableComponent<?>> resolvableConsumer, boolean firstPass
   ) throws InvalidItemComponentsException {
      DataComponents components = patchDataComponents(javaItem, definition, resolvableConsumer);
      int stackSize = components.getOrDefault(DataComponentTypes.MAX_STACK_SIZE, 0);
      int maxDamage = components.getOrDefault(DataComponentTypes.MAX_DAMAGE, 0);
      if (stackSize > 64 && firstPass) {
         GeyserImpl.getInstance()
            .getLogger()
            .warning(
               "Bedrock doesn't support stack sizes above %s! Custom item %s with stack size %s will be clamped to %1$s!"
                  .formatted(64, definition.bedrockIdentifier(), stackSize)
            );
      } else if (stackSize > 1 && maxDamage > 0) {
         throw new InvalidItemComponentsException("Stack size must be 1 when max damage is above 0");
      }

      return components;
   }

   private static DataComponents patchDataComponents(
      @Nullable Item javaItem, CustomItemDefinition definition, Consumer<ResolvableComponent<?>> resolvableConsumer
   ) throws InvalidItemComponentsException {
      DataComponents convertedComponents = ComponentConverters.convertComponentPatch(
         definition.components(), definition.removedComponents(), resolvableConsumer
      );
      return javaItem != null ? javaItem.gatherComponents(ResolvableComponentGetter.EMPTY, convertedComponents) : convertedComponents;
   }
}
