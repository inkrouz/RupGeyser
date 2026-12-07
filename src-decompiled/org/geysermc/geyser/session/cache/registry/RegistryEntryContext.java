package org.geysermc.geyser.session.cache.registry;

import java.util.Optional;
import java.util.function.ToIntFunction;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.RegistryEntry;

public record RegistryEntryContext(RegistryEntry entry, ToIntFunction<Key> keyIdFunction, Optional<GeyserSession> session) {
   public int getNetworkId(Key registryKey) {
      return this.keyIdFunction.applyAsInt(registryKey);
   }

   public Key id() {
      return this.entry.getId();
   }

   public NbtMap data() {
      return this.entry.getData();
   }

   public String deserializeDescription() {
      return this.session.<String>map(present -> MessageTranslator.deserializeDescription(present, this.data())).orElse("MISSING GEYSER SESSION");
   }
}
