package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.FakeHeadProvider;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Equipment;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundSetEquipmentPacket;

@Translator(
   packet = ClientboundSetEquipmentPacket.class
)
public class JavaSetEquipmentTranslator extends PacketTranslator<ClientboundSetEquipmentPacket> {
   public void translate(GeyserSession session, ClientboundSetEquipmentPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         if (!(entity instanceof LivingEntity livingEntity)) {
            session.getGeyser().getLogger().debug("Attempted to add armor to a non-living entity (" + entity.definition().identifier() + ").");
         } else {
            boolean armorUpdated = false;
            boolean mainHandUpdated = false;
            boolean offHandUpdated = false;

            for (Equipment equipment : packet.getEquipment()) {
               GeyserItemStack stack = GeyserItemStack.from(session, equipment.getItem());
               switch (equipment.getSlot()) {
                  case HELMET:
                     ResolvableProfile profile = stack.getComponent(DataComponentTypes.PROFILE);
                     if (livingEntity instanceof PlayerEntity && stack.is(Items.PLAYER_HEAD) && profile != null) {
                        FakeHeadProvider.setHead(session, (PlayerEntity)livingEntity, profile);
                     } else {
                        FakeHeadProvider.restoreOriginalSkin(session, livingEntity);
                     }

                     livingEntity.setHelmet(stack);
                     armorUpdated = true;
                     break;
                  case CHESTPLATE:
                     livingEntity.setChestplate(stack);
                     armorUpdated = true;
                     break;
                  case BODY:
                     livingEntity.setBody(stack);
                     armorUpdated = true;
                     break;
                  case LEGGINGS:
                     livingEntity.setLeggings(stack);
                     armorUpdated = true;
                     break;
                  case BOOTS:
                     livingEntity.setBoots(stack);
                     armorUpdated = true;
                     break;
                  case SADDLE:
                     livingEntity.setSaddle(stack);
                     break;
                  case MAIN_HAND:
                     livingEntity.setHand(stack);
                     mainHandUpdated = true;
                     break;
                  case OFF_HAND:
                     livingEntity.setOffhand(stack);
                     offHandUpdated = true;
               }
            }

            if (armorUpdated) {
               livingEntity.updateArmor();
            }

            if (mainHandUpdated) {
               livingEntity.updateMainHand();
            }

            if (offHandUpdated) {
               livingEntity.updateOffHand();
            }
         }
      }
   }
}
