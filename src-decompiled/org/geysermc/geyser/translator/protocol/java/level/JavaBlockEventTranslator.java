package org.geysermc.geyser.translator.protocol.java.level;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.packet.BlockEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.BlockEventPacket;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.PistonCache;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;
import org.geysermc.geyser.translator.level.block.entity.PistonBlockEntity;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.BellValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.BlockValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.ChestValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.DecoratedPotValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.EndGatewayValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.MobSpawnerValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.NoteBlockValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PistonValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PistonValueType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundBlockEventPacket;

@Translator(
   packet = ClientboundBlockEventPacket.class
)
public class JavaBlockEventTranslator extends PacketTranslator<ClientboundBlockEventPacket> {
   public void translate(GeyserSession session, ClientboundBlockEventPacket packet) {
      Vector3i position = packet.getPosition();
      BlockValue value = packet.getValue();
      if (value == null) {
         session.getGeyser().getLogger().debug("Unable to handle packet %s - null value! ".formatted(packet.toString()));
      } else {
         BlockEventPacket blockEventPacket = new BlockEventPacket();
         blockEventPacket.setBlockPosition(position);
         if (value instanceof ChestValue chestValue) {
            blockEventPacket.setEventType(1);
            blockEventPacket.setEventData(chestValue.getViewers() > 0 ? 1 : 0);
            session.sendUpstreamPacket(blockEventPacket);
         } else if (value instanceof EndGatewayValue) {
            blockEventPacket.setEventType(1);
            session.sendUpstreamPacket(blockEventPacket);
         } else if (value instanceof NoteBlockValue) {
            session.getGeyser().getWorldManager().getBlockAtAsync(session, position).thenAccept(blockState -> {
               blockEventPacket.setEventData(BlockState.of(blockState).getValue(Properties.NOTE));
               session.sendUpstreamPacket(blockEventPacket);
            });
         } else if (value instanceof PistonValue pistonValue) {
            PistonValueType action = (PistonValueType)packet.getType();
            Direction direction = Direction.fromMCPL(pistonValue.getDirection());
            PistonCache pistonCache = session.getPistonCache();
            if (!session.getGeyser().getWorldManager().hasOwnChunkCache() && !session.getErosionHandler().isActive()) {
               PistonBlockEntity blockEntity = pistonCache.getPistons().computeIfAbsent(position, pos -> {
                  BlockState state = session.getGeyser().getWorldManager().blockAt(session, position);
                  boolean sticky = isSticky(state);
                  boolean extended = action != PistonValueType.PUSHING;
                  return new PistonBlockEntity(session, pos, direction, sticky, extended);
               });
               blockEntity.setAction(action);
            } else if (action == PistonValueType.PULLING || action == PistonValueType.CANCELLED_MID_PUSH) {
               BlockState pistonBlock = session.getGeyser().getWorldManager().blockAt(session, position);
               boolean isSticky = isSticky(pistonBlock);
               if (session.getGeyser().platformType() == PlatformType.SPIGOT && !isSticky) {
                  return;
               }

               if (action != PistonValueType.CANCELLED_MID_PUSH && isSticky) {
                  Vector3i blockInFrontPos = position.add(direction.getUnitVector());
                  int blockInFront = session.getGeyser().getWorldManager().getBlockAt(session, blockInFrontPos);
                  if (blockInFront != 0) {
                     return;
                  }
               }

               PistonBlockEntity blockEntity = pistonCache.getPistons()
                  .computeIfAbsent(position, pos -> new PistonBlockEntity(session, pos, direction, isSticky, true));
               if (blockEntity.getAction() != action) {
                  blockEntity.setAction(action, Object2ObjectMaps.emptyMap());
               }
            }
         } else if (value instanceof MobSpawnerValue) {
            blockEventPacket.setEventType(1);
            session.sendUpstreamPacket(blockEventPacket);
         } else if (value instanceof BellValue bellValue) {
            BlockEntityDataPacket blockEntityPacket = new BlockEntityDataPacket();
            blockEntityPacket.setBlockPosition(position);
            NbtMapBuilder builder = BlockEntityTranslator.getConstantBedrockTag("Bell", position.getX(), position.getY(), position.getZ());

            int bedrockRingDirection = switch (bellValue.getDirection()) {
               case SOUTH -> 0;
               case WEST -> 1;
               case NORTH -> 2;
               case EAST -> 3;
               default -> throw new IllegalStateException("Unexpected BellValue Direction: " + bellValue.getDirection());
            };
            builder.putInt("Direction", bedrockRingDirection);
            builder.putByte("Ringing", (byte)1);
            builder.putInt("Ticks", 0);
            blockEntityPacket.setData(builder.build());
            session.sendUpstreamPacket(blockEntityPacket);
         } else if (value instanceof DecoratedPotValue potValue) {
            session.getGeyser().getWorldManager().getDecoratedPotData(session, position, sherds -> {
               BlockEntityDataPacket blockEntityPacketx = new BlockEntityDataPacket();
               blockEntityPacketx.setBlockPosition(position);
               NbtMapBuilder builderx = BlockEntityTranslator.getConstantBedrockTag("DecoratedPot", position);
               builderx.putList("sherds", NbtType.STRING, sherds);

               builderx.putByte("animation", switch (potValue.getWobbleStyle()) {
                  case POSITIVE -> 2;
                  case NEGATIVE -> 1;
               });
               blockEntityPacketx.setData(builderx.build());
               session.sendUpstreamPacket(blockEntityPacketx);
            });
         } else if (session.getGeyser().getLogger().isDebug()) {
            session.getGeyser().getLogger().debug("Unhandled block event packet: " + packet);
         }
      }
   }

   private static boolean isSticky(BlockState state) {
      return state.is(Blocks.STICKY_PISTON) || state.is(Blocks.MOVING_PISTON) && "sticky".equals(state.getValue(Properties.PISTON_TYPE));
   }
}
