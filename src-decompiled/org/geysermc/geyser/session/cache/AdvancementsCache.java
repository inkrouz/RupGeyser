package org.geysermc.geyser.session.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import lombok.Generated;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.form.SimpleForm.Builder;
import org.geysermc.geyser.level.GeyserAdvancement;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData.AdvancementType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSeenAdvancementsPacket;

public class AdvancementsCache {
   private final Map<String, Map<String, Long>> storedAdvancementProgress = new HashMap<>();
   private final Map<String, GeyserAdvancement> storedAdvancements = new HashMap<>();
   private String currentAdvancementCategoryId = null;
   private boolean formOpen = false;
   private final GeyserSession session;

   public AdvancementsCache(GeyserSession session) {
      this.session = session;
   }

   public void setCurrentAdvancementCategoryId(String categoryId) {
      if (!Objects.equals(this.currentAdvancementCategoryId, categoryId)) {
         this.currentAdvancementCategoryId = categoryId;
         if (this.formOpen) {
            this.session.closeForm();
            this.buildAndShowForm();
            this.formOpen = true;
         }
      }
   }

   public void buildAndShowForm() {
      if (this.currentAdvancementCategoryId == null) {
         this.buildAndShowMenuForm();
      } else {
         this.buildAndShowListForm();
      }
   }

   public void buildAndShowMenuForm() {
      Builder builder = SimpleForm.builder().translator(MinecraftLocale::getLocaleString, this.session.locale()).title("gui.advancements");
      List<String> rootAdvancementIds = new ArrayList<>();

      for (Entry<String, GeyserAdvancement> advancement : this.storedAdvancements.entrySet()) {
         if (advancement.getValue().getParentId() == null && (this.isEarned(advancement.getValue()) || !advancement.getValue().getDisplayData().isHidden())) {
            builder.button(MessageTranslator.convertMessage(advancement.getValue().getDisplayData().getTitle(), this.session.locale()));
            rootAdvancementIds.add(advancement.getKey());
         }
      }

      if (rootAdvancementIds.isEmpty()) {
         builder.content("advancements.empty");
      }

      builder.closedResultHandler(() -> this.formOpen = false).validResultHandler(response -> {
         String id = rootAdvancementIds.get(response.clickedButtonId());
         if (!id.isEmpty()) {
            ServerboundSeenAdvancementsPacket packet = new ServerboundSeenAdvancementsPacket(id);
            this.session.sendDownstreamGamePacket(packet);
            this.currentAdvancementCategoryId = id;
            this.buildAndShowListForm();
         }
      });
      this.formOpen = true;
      this.session.sendForm(builder);
   }

   public void buildAndShowListForm() {
      GeyserAdvancement categoryAdvancement = this.storedAdvancements.get(this.currentAdvancementCategoryId);
      String language = this.session.locale();
      Builder builder = SimpleForm.builder()
         .title(MessageTranslator.convertMessage(categoryAdvancement.getDisplayData().getTitle(), language))
         .content(MessageTranslator.convertMessage(categoryAdvancement.getDisplayData().getDescription(), language));
      List<GeyserAdvancement> visibleAdvancements = new ArrayList<>();
      if (this.currentAdvancementCategoryId != null) {
         for (GeyserAdvancement advancement : this.storedAdvancements.values()) {
            boolean earned = this.isEarned(advancement);
            if ((earned || !advancement.getDisplayData().isHidden())
               && advancement.getParentId() != null
               && this.currentAdvancementCategoryId.equals(advancement.getRootId(this))) {
               String color = earned ? advancement.getDisplayColor() : "";
               builder.button(color + MessageTranslator.convertMessage(advancement.getDisplayData().getTitle()) + "\n");
               visibleAdvancements.add(advancement);
            }
         }
      }

      builder.button(GeyserLocale.getPlayerLocaleString("gui.back", language));
      builder.closedResultHandler(() -> {
         this.formOpen = false;
         this.session.sendDownstreamGamePacket(new ServerboundSeenAdvancementsPacket());
      }).validResultHandler(response -> {
         if (response.clickedButtonId() < visibleAdvancements.size()) {
            GeyserAdvancement advancementx = visibleAdvancements.get(response.clickedButtonId());
            this.buildAndShowInfoForm(advancementx);
         } else {
            this.buildAndShowMenuForm();
            this.currentAdvancementCategoryId = null;
            this.session.sendDownstreamGamePacket(new ServerboundSeenAdvancementsPacket());
         }
      });
      this.session.sendForm(builder);
   }

   public void buildAndShowInfoForm(GeyserAdvancement advancement) {
      String language = this.session.locale();
      boolean advancementHasProgress = advancement.getRequirements().size() > 1;
      int advancementProgress = this.getProgress(advancement);
      int advancementRequirements = advancement.getRequirements().size();
      boolean advancementEarned = advancementRequirements > 0 && advancementProgress >= advancementRequirements;
      String earned = advancementEarned ? "yes" : "no";
      String description = this.getColorFromAdvancementFrameType(advancement)
         + MessageTranslator.convertMessage(advancement.getDisplayData().getDescription(), language);
      String earnedString = GeyserLocale.getPlayerLocaleString(
         "geyser.advancements.earned", language, MinecraftLocale.getLocaleString("gui." + earned, language)
      );
      String content = description + "\n\n§f" + earnedString + "\n";
      if (advancementHasProgress) {
         String progress = MinecraftLocale.getLocaleString("advancements.progress", language)
            .replaceFirst("%s", String.valueOf(advancementProgress))
            .replaceFirst("%s", String.valueOf(advancementRequirements));
         content = content + GeyserLocale.getPlayerLocaleString("geyser.advancements.progress", language, progress) + "\n";
      }

      if (!this.currentAdvancementCategoryId.equals(advancement.getParentId())) {
         content = content
            + GeyserLocale.getPlayerLocaleString(
               "geyser.advancements.parentid",
               language,
               MessageTranslator.convertMessage(this.storedAdvancements.get(advancement.getParentId()).getDisplayData().getTitle(), language)
            );
      }

      this.session
         .sendForm(
            SimpleForm.builder()
               .title(MessageTranslator.convertMessage(advancement.getDisplayData().getTitle()))
               .content(content)
               .button(GeyserLocale.getPlayerLocaleString("gui.back", language))
               .validResultHandler(response -> this.buildAndShowListForm())
               .closedResultHandler(() -> {
                  this.formOpen = false;
                  this.session.sendDownstreamGamePacket(new ServerboundSeenAdvancementsPacket());
               })
         );
   }

   public boolean isEarned(GeyserAdvancement advancement) {
      return advancement.getRequirements().isEmpty() ? false : this.getProgress(advancement) >= advancement.getRequirements().size();
   }

   public int getProgress(GeyserAdvancement advancement) {
      if (advancement.getRequirements().isEmpty()) {
         return 0;
      } else {
         int progress = 0;
         Map<String, Long> progressMap = this.storedAdvancementProgress.get(advancement.getId());
         if (progressMap != null) {
            for (List<String> requirements : advancement.getRequirements()) {
               for (String requirement : requirements) {
                  Long obtained = progressMap.get(requirement);
                  if (obtained != null && !obtained.equals(-1L)) {
                     progress++;
                  }
               }
            }
         }

         return progress;
      }
   }

   public String getColorFromAdvancementFrameType(GeyserAdvancement advancement) {
      return advancement.getDisplayData().getAdvancementType() == AdvancementType.CHALLENGE ? "§5" : "§a";
   }

   @Generated
   public Map<String, Map<String, Long>> getStoredAdvancementProgress() {
      return this.storedAdvancementProgress;
   }

   @Generated
   public Map<String, GeyserAdvancement> getStoredAdvancements() {
      return this.storedAdvancements;
   }
}
