package org.geysermc.geyser.level.gamerule;

import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.CustomForm.Builder;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.ClientCommand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundGameRuleValuesPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundSetGameRulePacket;

public class GameRuleHandler {
   private static final Component EDIT_TITLE = Component.translatable("editGamerule.title");
   private final GeyserSession session;
   private GameRuleHandler.State state = GameRuleHandler.State.NOT_REQUESTED;

   public GameRuleHandler(GeyserSession session) {
      this.session = session;
   }

   public void requestGamerules() {
      this.state = GameRuleHandler.State.WAITING;
      this.session.scheduleInEventLoop(() -> {
         if (this.state == GameRuleHandler.State.WAITING) {
            this.showWaitingForm();
         }
      }, 500L, TimeUnit.MILLISECONDS);
      this.session.sendDownstreamGamePacket(new ServerboundClientCommandPacket(ClientCommand.REQUEST_GAMERULE_VALUES));
   }

   public void onGamerulesReceived(ClientboundGameRuleValuesPacket packet) {
      if (this.state == GameRuleHandler.State.WAITING) {
         this.state = GameRuleHandler.State.SHOWN;
         Map<GameRuleCategory, Map<GameRule<?>, String>> values = new Object2ObjectArrayMap<>();

         for (Entry<Key, String> entry : packet.getValues().entrySet()) {
            GameRule<?> gameRule = Registries.GAME_RULES.get(entry.getKey());
            if (gameRule == null) {
               GeyserImpl.getInstance().getLogger().debug("Unknown gamerule: " + entry.getKey());
            } else {
               values.computeIfAbsent(gameRule.category(), category -> new Object2ObjectArrayMap<>()).put(gameRule, entry.getValue());
            }
         }

         Builder builder = CustomForm.builder();
         builder.title(MessageTranslator.convertMessage(EDIT_TITLE, this.session.locale()));
         Map<GameRule<?>, String> ordered = new Object2ObjectArrayMap<>(packet.getValues().size());
         values.entrySet().stream().sorted(Entry.comparingByKey(Comparator.comparing(GameRuleCategory::id))).forEach(entryx -> {
            builder.label(MessageTranslator.convertMessage(entryx.getKey().label(), this.session.locale()));
            entryx.getValue().entrySet().stream().sorted(Entry.comparingByKey(Comparator.comparing(GameRule::key))).forEach(nested -> {
               builder.component(nested.getKey().toComponent(this.session, nested.getValue()));
               ordered.put(nested.getKey(), nested.getValue());
            });
         });
         builder.validResultHandler((customForm, result) -> {
            Map<Key, String> responses = new Object2ObjectArrayMap<>();

            for (Entry<GameRule<?>, String> entryx : ordered.entrySet()) {
               this.handleUpdate(entryx.getKey(), entryx.getValue(), result.next(), responses);
            }

            if (this.session.getOpPermissionLevel() >= 2 && !responses.isEmpty()) {
               this.session.sendDownstreamGamePacket(new ServerboundSetGameRulePacket(responses));
            }

            this.state = GameRuleHandler.State.NOT_REQUESTED;
         });
         builder.closedOrInvalidResultHandler((customForm, result) -> this.state = GameRuleHandler.State.NOT_REQUESTED);
         this.session.sendForm(builder);
      }
   }

   public void showWaitingForm() {
      CustomForm waitingForm = CustomForm.builder()
         .title("editGamerule.inGame.downloadingGamerules")
         .translator(MinecraftLocale::getLocaleString, this.session.locale())
         .validResultHandler((customForm, result) -> this.showWaitingForm())
         .closedOrInvalidResultHandler((customForm, result) -> {
            if (this.state != GameRuleHandler.State.SHOWN) {
               this.state = GameRuleHandler.State.NOT_REQUESTED;
            }
         })
         .build();
      this.session.sendForm(waitingForm);
   }

   public <T> void handleUpdate(GameRule<T> gameRule, String previous, Object newValue, Map<Key, String> responses) {
      T value;
      try {
         value = gameRule.adapter().parser().apply(newValue);
      } catch (Throwable var7) {
         GeyserImpl.getInstance().getLogger().debug("Failed to parse value for gamerule %s (old value: %s, new value: %s)", gameRule.key(), previous, newValue);
         return;
      }

      if (!gameRule.validate(value)) {
         GeyserImpl.getInstance().getLogger().debug("Got invalid value for gamerule %s (old value: %s, new value: %s)", gameRule.key(), previous, newValue);
      } else {
         T oldValue = gameRule.adapter().parser().apply(previous);
         if (!Objects.equals(oldValue, value)) {
            responses.put(gameRule.key(), value.toString());
         }
      }
   }

   @Generated
   public GameRuleHandler.State getState() {
      return this.state;
   }

   public static enum State {
      NOT_REQUESTED,
      WAITING,
      SHOWN;
   }
}
