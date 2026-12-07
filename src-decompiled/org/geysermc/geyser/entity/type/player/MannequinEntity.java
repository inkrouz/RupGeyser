package org.geysermc.geyser.entity.type.player;

import java.util.Optional;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;

public class MannequinEntity extends AvatarEntity {
   public MannequinEntity(EntitySpawnContext context) {
      super(context, "");
   }

   public void setProfile(EntityMetadata<ResolvableProfile, ?> entityMetadata) {
      this.setSkin(entityMetadata.getValue());
   }

   @Override
   public boolean isListed() {
      return false;
   }

   public void setDescription(EntityMetadata<Optional<Component>, ?> entityMetadata) {
   }
}
