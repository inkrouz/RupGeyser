package org.geysermc.geyser.item.custom;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponentMap;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaKineticWeapon;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableRepairable;
import org.geysermc.geyser.item.components.resolvable.ResolvableToolProperties;
import org.geysermc.geyser.item.exception.InvalidItemComponentsException;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AttackRange;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Consumable;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Equippable;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.FoodProperties;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.KineticWeapon;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.PiercingWeapon;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.SwingAnimation;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ToolData;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.UseCooldown;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.UseEffects;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Consumable.ItemUseAnimation;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.KineticWeapon.Condition;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.SwingAnimation.Type;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.BuiltinSound;

public class ComponentConverters {
   private static final Map<ItemDataComponent<?>, ComponentConverters.ResolvableComponentConverter<?>> converters = new HashMap<>();

   private static <T> void registerConverter(ItemDataComponent<T> component, DataComponentType<T> converted) {
      registerConverter(component, (itemMap, value) -> itemMap.put(converted, value));
   }

   private static <T> void registerConverter(ItemDataComponent<T> component, ComponentConverters.ComponentConverter<T> converter) {
      registerConverter(component, (itemMap, value, resolvableConsumer) -> converter.convertAndPut(itemMap, value));
   }

   private static <T> void registerConverter(ItemDataComponent<T> component, ComponentConverters.ResolvableComponentConverter<T> converter) {
      converters.put(component, converter);
   }

   public static DataComponents convertComponentPatch(
      ItemDataComponentMap customDefinitionPatch, List<Identifier> customDefinitionRemovals, Consumer<ResolvableComponent<?>> resolvableConsumer
   ) throws InvalidItemComponentsException {
      DataComponents converted = new DataComponents(new HashMap<>());

      for (ItemDataComponent<?> component : customDefinitionPatch.keySet()) {
         if (customDefinitionRemovals.contains(component.identifier())) {
            throw new InvalidItemComponentsException(
               "Component " + component.identifier() + " was present both in the components to add and the components to remove"
            );
         }

         ComponentConverters.ResolvableComponentConverter converter = converters.get(component);
         if (converter != null) {
            Object value = customDefinitionPatch.get(component);
            converter.convert(converted, value, resolvableConsumer);
         }
      }

      for (Identifier removed : customDefinitionRemovals) {
         DataComponentType<?> component = DataComponentTypes.fromKey(MinecraftKey.identifierToKey(removed));
         if (component != null) {
            converted.put(component, null);
         }
      }

      return converted;
   }

   private static Condition convertKineticWeaponCondition(@Nullable JavaKineticWeapon.Condition condition) {
      return condition == null ? null : new Condition(condition.maxDurationTicks(), condition.minSpeed(), condition.minRelativeSpeed());
   }

   static {
      registerConverter(
         JavaItemDataComponents.CONSUMABLE,
         (itemMap, value) -> {
            ItemUseAnimation convertedAnimation = switch (value.animation()) {
               case NONE -> ItemUseAnimation.NONE;
               case EAT -> ItemUseAnimation.EAT;
               case DRINK -> ItemUseAnimation.DRINK;
               case BLOCK -> ItemUseAnimation.BLOCK;
               case BOW -> ItemUseAnimation.BOW;
               case SPEAR -> ItemUseAnimation.SPEAR;
               case CROSSBOW -> ItemUseAnimation.CROSSBOW;
               case SPYGLASS -> ItemUseAnimation.SPYGLASS;
               case BRUSH -> ItemUseAnimation.BRUSH;
            };
            itemMap.put(
               DataComponentTypes.CONSUMABLE, new Consumable(value.consumeSeconds(), convertedAnimation, BuiltinSound.ENTITY_GENERIC_EAT, true, List.of())
            );
         }
      );
      registerConverter(
         JavaItemDataComponents.EQUIPPABLE,
         (itemMap, value) -> {
            EquipmentSlot convertedSlot = switch (value.slot()) {
               case HEAD -> EquipmentSlot.HELMET;
               case CHEST -> EquipmentSlot.CHESTPLATE;
               case LEGS -> EquipmentSlot.LEGGINGS;
               case FEET -> EquipmentSlot.BOOTS;
               case BODY -> EquipmentSlot.BODY;
               case SADDLE -> EquipmentSlot.SADDLE;
            };
            itemMap.put(
               DataComponentTypes.EQUIPPABLE,
               new Equippable(convertedSlot, BuiltinSound.ITEM_ARMOR_EQUIP_GENERIC, null, null, null, false, false, false, false, false, null)
            );
         }
      );
      registerConverter(
         JavaItemDataComponents.FOOD,
         (itemMap, value) -> itemMap.put(DataComponentTypes.FOOD, new FoodProperties(value.nutrition(), value.saturation(), value.canAlwaysEat()))
      );
      registerConverter(JavaItemDataComponents.MAX_DAMAGE, DataComponentTypes.MAX_DAMAGE);
      registerConverter(JavaItemDataComponents.MAX_STACK_SIZE, DataComponentTypes.MAX_STACK_SIZE);
      registerConverter(
         JavaItemDataComponents.USE_COOLDOWN,
         (itemMap, value) -> itemMap.put(DataComponentTypes.USE_COOLDOWN, new UseCooldown(value.seconds(), MinecraftKey.identifierToKey(value.cooldownGroup())))
      );
      registerConverter(JavaItemDataComponents.ENCHANTABLE, DataComponentTypes.ENCHANTABLE);
      registerConverter(JavaItemDataComponents.TOOL, (itemMap, value, consumer) -> {
         itemMap.put(DataComponentTypes.TOOL, new ToolData(List.of(), 1.0F, 1, value.canDestroyBlocksInCreative()));
         consumer.accept(new ResolvableToolProperties(value));
      });
      registerConverter(JavaItemDataComponents.REPAIRABLE, (itemMap, value, consumer) -> consumer.accept(new ResolvableRepairable(value)));
      registerConverter(JavaItemDataComponents.ENCHANTMENT_GLINT_OVERRIDE, DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
      registerConverter(
         JavaItemDataComponents.ATTACK_RANGE,
         (itemMap, value) -> itemMap.put(
               DataComponentTypes.ATTACK_RANGE,
               new AttackRange(value.minReach(), value.maxReach(), value.minCreativeReach(), value.maxCreativeReach(), value.hitboxMargin(), 1.0F)
            )
      );
      registerConverter(
         JavaItemDataComponents.KINETIC_WEAPON,
         (itemMap, value) -> itemMap.put(
               DataComponentTypes.KINETIC_WEAPON,
               new KineticWeapon(0, value.delayTicks(), convertKineticWeaponCondition(value.dismountConditions()), null, null, 0.0F, 1.0F, null, null)
            )
      );
      registerConverter(
         JavaItemDataComponents.PIERCING_WEAPON,
         (itemMap, value) -> itemMap.put(DataComponentTypes.PIERCING_WEAPON, new PiercingWeapon(false, false, null, null))
      );
      registerConverter(
         JavaItemDataComponents.SWING_ANIMATION,
         (itemMap, value) -> itemMap.put(DataComponentTypes.SWING_ANIMATION, new SwingAnimation(Type.WHACK, value.duration()))
      );
      registerConverter(
         JavaItemDataComponents.USE_EFFECTS,
         (itemMap, value) -> itemMap.put(DataComponentTypes.USE_EFFECTS, new UseEffects(false, true, value.speedMultiplier()))
      );
   }

   @FunctionalInterface
   public interface ComponentConverter<T> {
      void convertAndPut(DataComponents itemMap, T value);
   }

   @FunctionalInterface
   public interface ResolvableComponentConverter<T> {
      void convert(DataComponents itemMap, T value, Consumer<ResolvableComponent<?>> resolvableConsumer);
   }
}
