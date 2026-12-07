package org.geysermc.geyser.translator.protocol.java.entity.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.SkinManager;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.PlayerListUtils;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.data.game.PlayerListEntry;
import org.geysermc.mcprotocollib.protocol.data.game.PlayerListEntryAction;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerInfoUpdatePacket;

@Translator(
   packet = ClientboundPlayerInfoUpdatePacket.class
)
public class JavaPlayerInfoUpdateTranslator extends PacketTranslator<ClientboundPlayerInfoUpdatePacket> {
   public void translate(GeyserSession session, ClientboundPlayerInfoUpdatePacket packet) {
      Set<PlayerListEntryAction> actions = packet.getActions();
      if (actions.contains(PlayerListEntryAction.ADD_PLAYER)) {
         for (PlayerListEntry entry : packet.getEntries()) {
            GameProfile profile = entry.getProfile();
            if (profile == null) {
               GeyserImpl.getInstance().getLogger().debug("Received a null profile in a player info update packet!");
            } else {
               UUID id = entry.getProfileId();
               boolean self = id.equals(session.getPlayerEntity().uuid());
               if (self) {
                  PlayerEntity playerEntity = session.getPlayerEntity();
                  playerEntity.setUsername(profile.getName());
                  playerEntity.setSkin(
                     profile,
                     () -> GeyserImpl.getInstance().getLogger().debug("Loaded Local Bedrock Java Skin Data for " + session.getClientData().getUsername())
                  );
               } else {
                  PlayerEntity playerEntity = new PlayerEntity(EntitySpawnContext.DUMMY_CONTEXT.apply(session, id, VanillaEntities.PLAYER), profile);
                  session.getEntityCache().addPlayerEntity(playerEntity);
               }
            }
         }
      }

      if (actions.contains(PlayerListEntryAction.UPDATE_LISTED)) {
         List<Entry> toAdd = new ArrayList<>();
         List<Entry> toRemove = new ArrayList<>();

         for (PlayerListEntry entryx : packet.getEntries()) {
            PlayerEntity entity = session.getEntityCache().getPlayerEntity(entryx.getProfileId());
            if (entity == null) {
               session.getGeyser().getLogger().debug("Ignoring player info update for " + entryx.getProfileId());
            } else {
               if (entryx.isListed()) {
                  if (!PlayerListUtils.shouldLimitPlayerListEntries(session)) {
                     Entry playerListEntry = SkinManager.buildEntryFromCachedSkin(session, entity);
                     playerListEntry.setAction(Action.ADD);
                     toAdd.add(playerListEntry);
                  }
               } else if (entity.isListed()) {
                  Entry playerListEntry = new Entry(entity.getTabListUuid());
                  playerListEntry.setAction(Action.REMOVE);
                  toRemove.add(playerListEntry);
               }

               entity.setListed(entryx.isListed());
            }
         }

         if (!toAdd.isEmpty()) {
            PlayerListUtils.batchSendPlayerList(session, toAdd, Action.ADD);
         }

         if (!toRemove.isEmpty()) {
            PlayerListUtils.batchSendPlayerList(session, toRemove, Action.REMOVE);
         }
      }
   }
}
