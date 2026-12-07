package org.geysermc.geyser.item.components.resolvable;

import com.google.gson.JsonObject;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;

public record ResolvableHolderComponent<T>(DataComponentType<Holder<T>> type, JavaRegistryKey<?> registry, Key reference)
   implements ResolvableComponent<Holder<T>> {
   public static ResolvableHolderComponent<?> parse(DataComponentType<Holder<?>> type, JsonObject object) {
      JavaRegistryKey<?> registry = JavaRegistries.fromKey(MinecraftKey.key(object.get("registry").getAsString()));
      Key reference = MinecraftKey.key(object.get("reference").getAsString());
      return new ResolvableHolderComponent<>(type, registry, reference);
   }

   @Nullable
   public Holder<T> resolve(JavaRegistryProvider registries) {
      int numericId = this.registry.networkId(registries, this.reference);
      return numericId == -1 ? null : Holder.ofId(numericId);
   }
}
