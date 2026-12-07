package org.geysermc.geyser.translator.sound;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AdventureModePredicate;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AdventureModePredicate.BlockPredicate;

public interface BlockSoundInteractionTranslator extends SoundInteractionTranslator<BlockState> {
   static void handleBlockInteraction(GeyserSession session, Vector3f position, BlockState state) {
      String handIdentifier = null;
      Iterator var4 = ((Map)Registries.SOUND_TRANSLATORS.get()).entrySet().iterator();

      while (true) {
         Entry<SoundTranslator, SoundInteractionTranslator<?>> interactionEntry;
         GeyserItemStack itemInHand;
         while (true) {
            while (true) {
               if (!var4.hasNext()) {
                  return;
               }

               interactionEntry = (Entry<SoundTranslator, SoundInteractionTranslator<?>>)var4.next();
               if (interactionEntry.getValue() instanceof BlockSoundInteractionTranslator) {
                  if (interactionEntry.getKey().blocks().length == 0) {
                     break;
                  }

                  boolean contains = false;

                  for (String blockIdentifier : interactionEntry.getKey().blocks()) {
                     if (state.toString().contains(blockIdentifier)) {
                        contains = true;
                        break;
                     }
                  }

                  if (contains) {
                     break;
                  }
               }
            }

            itemInHand = session.getPlayerInventory().getItemInHand();
            if (interactionEntry.getKey().items().length == 0) {
               break;
            }

            if (!itemInHand.isEmpty()) {
               if (handIdentifier == null) {
                  handIdentifier = itemInHand.asItem().javaIdentifier();
               }

               boolean contains = false;

               for (String itemIdentifier : interactionEntry.getKey().items()) {
                  if (handIdentifier.contains(itemIdentifier)) {
                     contains = true;
                     break;
                  }
               }

               if (contains) {
                  break;
               }
            }
         }

         if (!session.isSneaking() || interactionEntry.getKey().ignoreSneakingWhileHolding() || itemInHand.isEmpty()) {
            ((BlockSoundInteractionTranslator)interactionEntry.getValue()).translate(session, position, state);
         }
      }
   }

   static boolean canInteract(GeyserSession session, GeyserItemStack itemInHand, String blockIdentifier) {
      if (session.getGameMode() != GameMode.ADVENTURE) {
         return true;
      } else {
         AdventureModePredicate canPlaceOn = itemInHand.getComponent(DataComponentTypes.CAN_PLACE_ON);
         if (canPlaceOn != null && !canPlaceOn.getPredicates().isEmpty()) {
            for (BlockPredicate var5 : canPlaceOn.getPredicates()) {
               ;
            }

            return false;
         } else {
            return true;
         }
      }
   }
}
