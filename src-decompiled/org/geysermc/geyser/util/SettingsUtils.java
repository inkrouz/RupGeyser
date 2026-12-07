package org.geysermc.geyser.util;

import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.geysermc.cumulus.component.DropdownComponent;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.CustomForm.Builder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.mcprotocollib.protocol.data.game.setting.Difficulty;

public class SettingsUtils {
   public static CustomForm buildForm(GeyserSession session) {
      String language = session.locale();
      Builder builder = CustomForm.builder()
         .translator(SettingsUtils::translateEntry, language)
         .title("geyser.settings.title.main")
         .iconPath("textures/ui/settings_glyph_color_2x.png");
      boolean showCoordinates = session.getPreferencesCache().isAllowShowCoordinates();
      boolean cooldownShown = session.getGeyser().config().gameplay().cooldownType() != CooldownUtils.CooldownType.DISABLED;
      boolean customSkulls = session.getGeyser().config().gameplay().maxVisibleCustomSkulls() != 0;
      boolean showClientSettings = showCoordinates || cooldownShown || customSkulls;
      if (showClientSettings) {
         builder.label("geyser.settings.title.client");
         if (showCoordinates) {
            builder.toggle("%createWorldScreen.showCoordinates", session.getPreferencesCache().isPrefersShowCoordinates());
         }

         if (cooldownShown) {
            org.geysermc.cumulus.component.DropdownComponent.Builder cooldownDropdown = DropdownComponent.builder("options.attackIndicator");
            CooldownUtils.CooldownType currentCooldownType = session.getPreferencesCache().getCooldownPreference();
            cooldownDropdown.option("options.attack.crosshair", currentCooldownType == CooldownUtils.CooldownType.CROSSHAIR);
            cooldownDropdown.option("options.attack.hotbar", currentCooldownType == CooldownUtils.CooldownType.HOTBAR);
            cooldownDropdown.option("options.off", currentCooldownType == CooldownUtils.CooldownType.DISABLED);
            builder.dropdown(cooldownDropdown);
         }

         if (customSkulls) {
            builder.toggle("geyser.settings.option.customSkulls", session.getPreferencesCache().isPrefersCustomSkulls());
         }
      }

      builder.validResultHandler(response -> {
         applyDifficultyFix(session);
         if (showClientSettings) {
            if (showCoordinates && session.getPreferencesCache().isAllowShowCoordinates()) {
               session.getPreferencesCache().setPrefersShowCoordinates(response.<Boolean>next());
               session.getPreferencesCache().updateShowCoordinates();
            }

            if (cooldownShown) {
               CooldownUtils.CooldownType cooldownType = CooldownUtils.CooldownType.VALUES[response.<Integer>next()];
               session.getPreferencesCache().setCooldownPreference(cooldownType);
            }

            if (customSkulls) {
               session.getPreferencesCache().setPrefersCustomSkulls(response.<Boolean>next());
            }
         }
      });
      builder.closedOrInvalidResultHandler($ -> applyDifficultyFix(session));
      return builder.build();
   }

   private static void applyDifficultyFix(GeyserSession session) {
      if (session.getWorldCache().getDifficulty() == Difficulty.PEACEFUL) {
         SetDifficultyPacket setDifficultyPacket = new SetDifficultyPacket();
         setDifficultyPacket.setDifficulty(Difficulty.EASY.ordinal());
         session.sendUpstreamPacket(setDifficultyPacket);
      }
   }

   private static String translateEntry(String key, String locale) {
      if (key.startsWith("%")) {
         return key;
      } else {
         return key.startsWith("geyser.") ? GeyserLocale.getPlayerLocaleString(key, locale) : MinecraftLocale.getLocaleString(key, locale);
      }
   }
}
