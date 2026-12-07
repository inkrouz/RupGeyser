package org.geysermc.geyser.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.util.Holders;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;

public record HoldersImpl(@Nullable List<Identifier> identifiers, @Nullable Identifier tag) implements Holders {
   public HolderSet toHolderSet(JavaRegistryProvider registries, JavaRegistryKey<?> registry) {
      return this.identifiers != null
         ? new HolderSet(
            IntList.of(this.identifiers.stream().map(MinecraftKey::identifierToKey).mapToInt(key -> registry.networkId(registries, key)).toArray())
         )
         : new HolderSet(Objects.requireNonNull(MinecraftKey.identifierToKey(this.tag)));
   }

   public static class Builder implements Holders.Builder {
      private final List<Identifier> identifiers = new ArrayList<>();
      private Identifier tag;

      @Override
      public Holders.Builder with(@NonNull Identifier identifier) {
         Objects.requireNonNull(identifier, "identifier cannot be null");
         if (this.tag != null) {
            throw new IllegalArgumentException("holders uses a tag");
         } else {
            this.identifiers.add(identifier);
            return this;
         }
      }

      @Override
      public Holders.Builder tag(@NonNull Identifier tag) {
         Objects.requireNonNull(tag, "tag cannot be null");
         if (!this.identifiers.isEmpty()) {
            throw new IllegalArgumentException("holders uses a single identifier or a list thereof");
         } else {
            this.tag = tag;
            return this;
         }
      }

      @Override
      public Holders build() {
         if (this.identifiers.isEmpty()) {
            Objects.requireNonNull(this.tag, "must have at least a single identifier or a tag");
            return new HoldersImpl(null, this.tag);
         } else {
            return new HoldersImpl(this.identifiers, this.tag);
         }
      }
   }
}
