package org.geysermc.geyser.configuration;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
@Deprecated
public class GeyserCustomSkullConfiguration {
   private List<String> playerUsernames;
   private List<String> playerUuids;
   private List<String> playerProfiles;
   private List<String> skinHashes;

   public List<String> getPlayerUsernames() {
      return Objects.requireNonNullElse(this.playerUsernames, Collections.emptyList());
   }

   public List<String> getPlayerUUIDs() {
      return Objects.requireNonNullElse(this.playerUuids, Collections.emptyList());
   }

   public List<String> getPlayerProfiles() {
      return Objects.requireNonNullElse(this.playerProfiles, Collections.emptyList());
   }

   public List<String> getPlayerSkinHashes() {
      return Objects.requireNonNullElse(this.skinHashes, Collections.emptyList());
   }

   public boolean isEmpty() {
      return this.getPlayerUsernames().isEmpty()
         && this.getPlayerUUIDs().isEmpty()
         && this.getPlayerProfiles().isEmpty()
         && this.getPlayerSkinHashes().isEmpty();
   }

   @Override
   public String toString() {
      return "GeyserCustomSkullConfiguration{playerUsernames="
         + this.playerUsernames
         + ", playerUuids="
         + this.playerUuids
         + ", playerProfiles="
         + this.playerProfiles
         + ", skinHashes="
         + this.skinHashes
         + "}";
   }
}
