package org.geysermc.geyser.impl;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.InvalidKeyException;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.util.MinecraftKey;

public record IdentifierImpl(Key identifier) implements Identifier {
   public static IdentifierImpl of(String namespace, String value) throws IllegalArgumentException {
      Objects.requireNonNull(namespace, "namespace cannot be null!");
      Objects.requireNonNull(value, "value cannot be null!");

      try {
         return new IdentifierImpl(MinecraftKey.key(namespace, value));
      } catch (InvalidKeyException var3) {
         throw new IllegalArgumentException(var3);
      }
   }

   public static IdentifierImpl parse(String value) {
      Objects.requireNonNull(value, "value cannot be null!");

      try {
         return new IdentifierImpl(MinecraftKey.key(value));
      } catch (InvalidKeyException var2) {
         throw new IllegalArgumentException(var2);
      }
   }

   @Override
   public String namespace() {
      return this.identifier.namespace();
   }

   @Override
   public String path() {
      return this.identifier.value();
   }

   @NonNull
   @Override
   public String toString() {
      return this.identifier.toString();
   }
}
