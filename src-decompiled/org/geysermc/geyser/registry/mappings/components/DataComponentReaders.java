package org.geysermc.geyser.registry.mappings.components;

import com.google.gson.JsonElement;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.custom.impl.JavaPiercingWeaponImpl;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.mappings.components.readers.AttackRangeReader;
import org.geysermc.geyser.registry.mappings.components.readers.BooleanComponentReader;
import org.geysermc.geyser.registry.mappings.components.readers.ConsumableReader;
import org.geysermc.geyser.registry.mappings.components.readers.EnchantableReader;
import org.geysermc.geyser.registry.mappings.components.readers.EquippableReader;
import org.geysermc.geyser.registry.mappings.components.readers.FoodPropertiesReader;
import org.geysermc.geyser.registry.mappings.components.readers.IntComponentReader;
import org.geysermc.geyser.registry.mappings.components.readers.KineticWeaponReader;
import org.geysermc.geyser.registry.mappings.components.readers.RepairableReader;
import org.geysermc.geyser.registry.mappings.components.readers.SwingAnimationReader;
import org.geysermc.geyser.registry.mappings.components.readers.ToolReader;
import org.geysermc.geyser.registry.mappings.components.readers.UnitReader;
import org.geysermc.geyser.registry.mappings.components.readers.UseCooldownReader;
import org.geysermc.geyser.registry.mappings.components.readers.UseEffectsReader;
import org.geysermc.geyser.util.MinecraftKey;

public class DataComponentReaders {
   private static final Map<Key, DataComponentReader<?>> READERS = new HashMap<>();

   public static void readDataComponent(CustomItemDefinition.Builder builder, String key, @NonNull JsonElement element, String baseContext) throws InvalidCustomMappingsFileException {
      if (key.startsWith("!")) {
         builder.removeComponent(Identifier.of(key.substring(1)));
      } else {
         DataComponentReader<?> reader = READERS.get(MinecraftKey.key(key));
         if (reader == null) {
            throw new InvalidCustomMappingsFileException("reading data components", "unknown data component " + key, baseContext);
         } else {
            reader.read(builder, element, "component " + key, baseContext);
         }
      }
   }

   private static void register(DataComponentReader<?> reader) {
      Key key = MinecraftKey.identifierToKey(reader.type().identifier());
      if (READERS.containsKey(key)) {
         throw new IllegalStateException("Duplicate component reader for component: " + reader.type().identifier());
      } else {
         READERS.put(key, reader);
      }
   }

   static {
      register(new ConsumableReader());
      register(new EquippableReader());
      register(new FoodPropertiesReader());
      register(new IntComponentReader(JavaItemDataComponents.MAX_DAMAGE, 0));
      register(new IntComponentReader(JavaItemDataComponents.MAX_STACK_SIZE, 1, 99));
      register(new UseCooldownReader());
      register(new EnchantableReader());
      register(new ToolReader());
      register(new RepairableReader());
      register(new BooleanComponentReader(JavaItemDataComponents.ENCHANTMENT_GLINT_OVERRIDE));
      register(new AttackRangeReader());
      register(new KineticWeaponReader());
      register(new UnitReader<>(JavaItemDataComponents.PIERCING_WEAPON, JavaPiercingWeaponImpl.INSTANCE));
      register(new SwingAnimationReader());
      register(new UseEffectsReader());
   }
}
