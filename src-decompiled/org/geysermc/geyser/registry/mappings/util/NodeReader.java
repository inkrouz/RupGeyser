package org.geysermc.geyser.registry.mappings.util;

import com.google.gson.JsonPrimitive;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomSkullsEvent;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaConsumable;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaEquippable;
import org.geysermc.geyser.api.predicate.PredicateStrategy;
import org.geysermc.geyser.api.predicate.context.item.ChargedProjectile;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.definition.ItemDefinitionReaders;
import org.geysermc.geyser.registry.mappings.predicate.ItemConditionProperty;
import org.geysermc.geyser.registry.mappings.predicate.ItemMatchProperty;
import org.geysermc.geyser.registry.mappings.predicate.ItemRangeDispatchProperty;

@FunctionalInterface
public interface NodeReader<T> {
   NodeReader<Integer> INT = node -> {
      double i = node.getAsDouble();
      if (i == (double)((int)i)) {
         return (int)i;
      } else {
         throw new InvalidCustomMappingsFileException("expected node to be an integer");
      }
   };
   NodeReader<Integer> NON_NEGATIVE_INT = INT.validate(i -> i >= 0, "integer must be non-negative");
   NodeReader<Integer> POSITIVE_INT = INT.validate(i -> i > 0, "integer must be positive");
   NodeReader<Double> DOUBLE = JsonPrimitive::getAsDouble;
   NodeReader<Double> NON_NEGATIVE_DOUBLE = DOUBLE.validate(d -> d >= 0.0, "number must be non-negative");
   NodeReader<Double> POSITIVE_DOUBLE = DOUBLE.validate(d -> d > 0.0, "number must be positive");
   NodeReader<Float> FLOAT = DOUBLE.andThen(Double::floatValue);
   NodeReader<Boolean> BOOLEAN = node -> {
      if (node.isString()) {
         String s = node.getAsString();
         if (s.equals("true")) {
            return true;
         }

         if (s.equals("false")) {
            return false;
         }
      } else if (node.isNumber() && node.getAsNumber() instanceof Integer i) {
         if (i == 1) {
            return true;
         }

         if (i == 0) {
            return false;
         }
      } else if (node.isBoolean()) {
         return node.getAsBoolean();
      }

      throw new InvalidCustomMappingsFileException("expected node to be a boolean");
   };
   NodeReader<String> STRING = JsonPrimitive::getAsString;
   NodeReader<String> NON_EMPTY_STRING = STRING.validate(s -> !s.isEmpty(), "string must not be empty");
   NodeReader<Identifier> IDENTIFIER = NON_EMPTY_STRING.andThen(Identifier::of);
   NodeReader<Identifier> GEYSER_IDENTIFIER = NON_EMPTY_STRING.validate(s -> !s.startsWith("minecraft:"), "namespace cannot be minecraft")
      .andThen(Identifier::of)
      .andThen(identifier -> identifier.namespace().equals("minecraft") ? Identifier.of("geyser_custom", identifier.path()) : identifier);
   NodeReader<Identifier> TAG = NON_EMPTY_STRING.<String>andThen(s -> {
      if (s.startsWith("#")) {
         return s.replaceFirst("#", "");
      } else {
         throw new InvalidCustomMappingsFileException("tag must start with a #");
      }
   }).andThen(Identifier::of);
   NodeReader<CreativeCategory> CREATIVE_CATEGORY = NON_EMPTY_STRING.andThen(CreativeCategory::fromName)
      .validate(Objects::nonNull, "unknown creative category");
   NodeReader<ItemDefinitionReaders> ITEM_DEFINITION_READER = ofEnum(ItemDefinitionReaders.class);
   NodeReader<PredicateStrategy> PREDICATE_STRATEGY = ofEnum(PredicateStrategy.class);
   NodeReader<ItemConditionProperty> ITEM_CONDITION_PROPERTY = ofEnum(ItemConditionProperty.class);
   NodeReader<ItemMatchProperty> ITEM_MATCH_PROPERTY = ofEnum(ItemMatchProperty.class);
   NodeReader<ItemRangeDispatchProperty> ITEM_RANGE_DISPATCH_PROPERTY = ofEnum(ItemRangeDispatchProperty.class);
   NodeReader<ChargedProjectile.ChargeType> CHARGE_TYPE = ofEnum(ChargedProjectile.ChargeType.class);
   NodeReader<JavaConsumable.Animation> CONSUMABLE_ANIMATION = ofEnum(JavaConsumable.Animation.class);
   NodeReader<JavaEquippable.EquipmentSlot> EQUIPMENT_SLOT = ofEnum(JavaEquippable.EquipmentSlot.class);
   NodeReader<GeyserDefineCustomSkullsEvent.SkullTextureType> SKULL_TEXTURE_TYPE = ofEnum(GeyserDefineCustomSkullsEvent.SkullTextureType.class);

   static <E extends Enum<E>> NodeReader<E> ofEnum(Class<E> clazz) {
      return NON_EMPTY_STRING.andThen(String::toUpperCase)
         .andThen(
            s -> {
               try {
                  return Enum.valueOf(clazz, s);
               } catch (IllegalArgumentException var3) {
                  throw new InvalidCustomMappingsFileException(
                     "unknown element in enum "
                        + clazz.getSimpleName()
                        + ", must be one of ["
                        + String.join(", ", Arrays.stream(clazz.getEnumConstants()).map(Enum::toString).toArray(String[]::new)).toLowerCase()
                        + "]"
                  );
               }
            }
         );
   }

   static <T> NodeReader<T> ofMap(Map<String, T> map) {
      return NON_EMPTY_STRING.andThen(String::toLowerCase).andThen(s -> {
         T value = map.get(s);
         if (value == null) {
            throw new InvalidCustomMappingsFileException("unknown element, must be one of [" + String.join(", ", map.keySet()).toLowerCase() + "]");
         } else {
            return value;
         }
      });
   }

   static NodeReader<Integer> boundedInt(int min, int max) {
      return INT.validate(i -> i >= min && i <= max, "integer must be in range [" + min + ", " + max + "]");
   }

   static NodeReader<Double> boundedDouble(double min, double max) {
      return DOUBLE.validate(d -> d >= min && d <= max, "number must be in range [" + min + ", " + max + "]");
   }

   T read(JsonPrimitive node) throws InvalidCustomMappingsFileException;

   default T read(JsonPrimitive node, String task, String... context) throws InvalidCustomMappingsFileException {
      try {
         return this.read(node);
      } catch (Exception var5) {
         throw new InvalidCustomMappingsFileException(task, var5.getMessage() + " (node was " + node.toString() + ")", context);
      }
   }

   default <V> NodeReader<V> andThen(NodeReader.After<T, V> after) {
      return node -> after.apply(this.read(node));
   }

   default NodeReader<T> validate(Predicate<T> validator, String error) {
      return this.andThen(v -> {
         if (!validator.test(v)) {
            throw new InvalidCustomMappingsFileException(error);
         } else {
            return v;
         }
      });
   }

   @FunctionalInterface
   public interface After<V, T> {
      T apply(V value) throws InvalidCustomMappingsFileException;
   }
}
