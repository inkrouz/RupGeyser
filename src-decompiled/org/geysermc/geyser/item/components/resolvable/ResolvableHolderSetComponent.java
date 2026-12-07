package org.geysermc.geyser.item.components.resolvable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Optional;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntLists;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.jspecify.annotations.Nullable;

public record ResolvableHolderSetComponent(DataComponentType<HolderSet> type, Optional<JavaRegistryKey<?>> registry, List<Key> references)
   implements ResolvableComponent<HolderSet> {
   private static final HolderSet EMPTY = new HolderSet(IntLists.emptyList());

   public static ResolvableHolderSetComponent parse(DataComponentType<HolderSet> type, JsonObject object) {
      Optional<JavaRegistryKey<?>> registry = Optional.ofNullable(object.get("registry"))
         .<String>map(JsonElement::getAsString)
         .map(MinecraftKey::key)
         .map(JavaRegistries::fromKey);
      List<Key> references = Optional.ofNullable(object.get("references"))
         .<JsonArray>map(JsonElement::getAsJsonArray)
         .stream()
         .flatMap(array -> array.asList().stream())
         .<String>map(JsonElement::getAsString)
         .map(MinecraftKey::key)
         .toList();
      return new ResolvableHolderSetComponent(type, registry, references);
   }

   @Nullable
   public HolderSet resolve(JavaRegistryProvider registries) {
      return this.registry
         .<int[]>map(theRegistry -> this.references.stream().mapToInt(key -> theRegistry.networkId(registries, key)).toArray())
         .map(IntArrayList::new)
         .map(HolderSet::new)
         .orElse(EMPTY);
   }
}
