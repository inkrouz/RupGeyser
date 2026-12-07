package org.geysermc.geyser.entity.type;

import java.util.concurrent.ThreadLocalRandom;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;

public class LightningEntity extends Entity {
   public LightningEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void spawnEntity() {
      super.spawnEntity();
      ThreadLocalRandom random = ThreadLocalRandom.current();
      PlaySoundPacket thunderPacket = new PlaySoundPacket();
      thunderPacket.setPosition(this.bedrockPosition());
      thunderPacket.setSound("ambient.weather.thunder");
      thunderPacket.setPitch(0.8F + random.nextFloat() * 0.2F);
      thunderPacket.setVolume(10000.0F);
      this.session.sendUpstreamPacket(thunderPacket);
      PlaySoundPacket impactPacket = new PlaySoundPacket();
      impactPacket.setPosition(this.bedrockPosition());
      impactPacket.setSound("ambient.weather.lightning.impact");
      impactPacket.setPitch(0.5F + random.nextFloat() * 0.2F);
      impactPacket.setVolume(2.0F);
      this.session.sendUpstreamPacket(impactPacket);
   }
}
