package org.geysermc.geyser.entity.type;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.packet.AddPaintingPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.level.PaintingType;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.PaintingVariant;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ObjectEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;

public class PaintingEntity extends HangingEntity {
   private static final double OFFSET = -0.46875;
   private int paintingId = -1;
   private Direction direction = Direction.SOUTH;

   public PaintingEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void spawnEntity() {
   }

   @Override
   public void setDirection(Direction direction) {
      this.direction = direction;
      this.updatePainting();
   }

   public void setPaintingType(ObjectEntityMetadata<Holder<PaintingVariant>> entityMetadata) {
      if (entityMetadata.getValue().isId()) {
         this.paintingId = entityMetadata.getValue().id();
         this.updatePainting();
      }
   }

   private void updatePainting() {
      if (this.paintingId != -1) {
         if (this.valid) {
            this.despawnEntity();
         }

         PaintingType type = this.session.getRegistryCache().registry(JavaRegistries.PAINTING_VARIANT).byId(this.paintingId);
         if (type != null) {
            if (type == PaintingType.DENNIS && !GameProtocol.is1_21_90orHigher(this.session)) {
               type = PaintingType.TIDES;
            }

            AddPaintingPacket addPaintingPacket = new AddPaintingPacket();
            addPaintingPacket.setUniqueEntityId(this.geyserId);
            addPaintingPacket.setRuntimeEntityId(this.geyserId);
            addPaintingPacket.setMotive(type.getBedrockName());
            addPaintingPacket.setPosition(this.fixOffset(type));

            addPaintingPacket.setDirection(switch (this.direction) {
               case SOUTH -> 0;
               case WEST -> 1;
               case NORTH -> 2;
               case EAST -> 3;
               default -> 0;
            });
            this.session.sendUpstreamPacket(addPaintingPacket);
            this.valid = true;
            this.session.getGeyser().getLogger().debug("Spawned painting on " + this.position);
         }
      }
   }

   @Override
   public void updateHeadLookRotation(float headYaw) {
   }

   private Vector3f fixOffset(PaintingType paintingName) {
      Vector3f position = super.position;
      if (this.session.isEmulatePost1_18Logic()) {
         position = position.add(0.5, 0.5, 0.5);
      }

      double widthOffset = paintingName.getWidth() > 1 && paintingName.getWidth() != 3 ? 0.5 : 0.0;
      double heightOffset = paintingName.getHeight() > 1 && paintingName.getHeight() != 3 ? 0.5 : 0.0;

      return switch (this.direction) {
         case SOUTH -> position.add(widthOffset, heightOffset, -0.46875);
         case WEST -> position.add(0.46875, heightOffset, widthOffset);
         case NORTH -> position.add(-widthOffset, heightOffset, 0.46875);
         case EAST -> position.add(-0.46875, heightOffset, -widthOffset);
         default -> position;
      };
   }
}
