package org.geysermc.geyser.session.cache;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.BossEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.BossEventPacket.Action;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;

public class BossBar {
   private final GeyserSession session;
   private final long entityId;
   private Component title;
   private float health;
   private int color;
   private final int overlay;
   private final int darkenSky;

   public void addBossBar() {
      this.addBossEntity();
      this.updateBossBar();
   }

   public void updateBossBar() {
      BossEventPacket bossEventPacket = new BossEventPacket();
      bossEventPacket.setBossUniqueEntityId(this.entityId);
      bossEventPacket.setAction(Action.CREATE);
      bossEventPacket.setTitle(this.bossbarTitle(this.title));
      bossEventPacket.setHealthPercentage(this.health);
      bossEventPacket.setColor(this.color);
      bossEventPacket.setOverlay(this.overlay);
      bossEventPacket.setDarkenSky(this.darkenSky);
      this.session.sendUpstreamPacket(bossEventPacket);
   }

   public void updateTitle(Component title) {
      this.title = title;
      BossEventPacket bossEventPacket = new BossEventPacket();
      bossEventPacket.setBossUniqueEntityId(this.entityId);
      bossEventPacket.setAction(Action.UPDATE_NAME);
      bossEventPacket.setTitle(this.bossbarTitle(title));
      this.session.sendUpstreamPacket(bossEventPacket);
   }

   private String bossbarTitle(Component title) {
      String message = MessageTranslator.convertMessage(title, this.session.locale()).replace("%", "%%%%");
      if (message.length() > 256) {
         GeyserImpl.getInstance().getLogger().debug(this.session, "Bossbar with a length higher than 256! Limiting length.");
         message = message.substring(0, 253) + "...";
      }

      return message;
   }

   public void updateHealth(float health) {
      this.health = health;
      BossEventPacket bossEventPacket = new BossEventPacket();
      bossEventPacket.setBossUniqueEntityId(this.entityId);
      bossEventPacket.setAction(Action.UPDATE_PERCENTAGE);
      bossEventPacket.setHealthPercentage(health);
      this.session.sendUpstreamPacket(bossEventPacket);
   }

   public void updateColor(int color) {
      this.color = color;
      BossEventPacket bossEventPacket = new BossEventPacket();
      bossEventPacket.setBossUniqueEntityId(this.entityId);
      bossEventPacket.setAction(Action.UPDATE_STYLE);
      bossEventPacket.setColor(color);
      this.session.sendUpstreamPacket(bossEventPacket);
   }

   public void removeBossBar() {
      BossEventPacket bossEventPacket = new BossEventPacket();
      bossEventPacket.setBossUniqueEntityId(this.entityId);
      bossEventPacket.setAction(Action.REMOVE);
      this.session.sendUpstreamPacket(bossEventPacket);
      this.removeBossEntity();
   }

   private void addBossEntity() {
      AddEntityPacket addEntityPacket = new AddEntityPacket();
      addEntityPacket.setUniqueEntityId(this.entityId);
      addEntityPacket.setRuntimeEntityId(this.entityId);
      addEntityPacket.setIdentifier("minecraft:creeper");
      addEntityPacket.setEntityType(33);
      addEntityPacket.setPosition(this.session.getPlayerEntity().position().down(10.0F));
      addEntityPacket.setRotation(Vector2f.ZERO);
      addEntityPacket.setMotion(Vector3f.ZERO);
      EntityDataMap metadata = addEntityPacket.getMetadata();
      metadata.put(EntityDataTypes.SCALE, 0.0F);
      metadata.put(EntityDataTypes.WIDTH, 0.0F);
      metadata.put(EntityDataTypes.HEIGHT, 0.0F);
      this.session.sendUpstreamPacket(addEntityPacket);
   }

   private void removeBossEntity() {
      RemoveEntityPacket removeEntityPacket = new RemoveEntityPacket();
      removeEntityPacket.setUniqueEntityId(this.entityId);
      this.session.sendUpstreamPacket(removeEntityPacket);
   }

   @Generated
   public BossBar(
      final GeyserSession session, final long entityId, final Component title, final float health, final int color, final int overlay, final int darkenSky
   ) {
      this.session = session;
      this.entityId = entityId;
      this.title = title;
      this.health = health;
      this.color = color;
      this.overlay = overlay;
      this.darkenSky = darkenSky;
   }
}
