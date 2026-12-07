package org.geysermc.geyser.item.components.resolvable;

import com.google.gson.JsonObject;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;

public record ResolvableHolderReferenceComponent(DataComponentType<Integer> type, JavaRegistryKey<?> registry, Key reference)
   implements ResolvableComponent<Integer> {
   public static ResolvableHolderReferenceComponent parse(DataComponentType<Integer> type, JsonObject object) {
      JavaRegistryKey<?> registry = JavaRegistries.fromKey(MinecraftKey.key(object.get("registry").getAsString()));
      Key reference = MinecraftKey.key(object.get("reference").getAsString());
      return new ResolvableHolderReferenceComponent(type, registry, reference);
   }

   public Integer resolve(JavaRegistryProvider registries) {
      return this.registry.networkId(registries, this.reference);
   }
}
