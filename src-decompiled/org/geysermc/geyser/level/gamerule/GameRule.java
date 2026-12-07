package org.geysermc.geyser.level.gamerule;

import org.geysermc.cumulus.component.Component;
import org.geysermc.cumulus.component.InputComponent;
import org.geysermc.cumulus.component.ToggleComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.geyser.util.TypeAdapter;

public interface GameRule<T> {
   Key key();

   GameRuleCategory category();

   TypeAdapter<T> adapter();

   T defaultValue();

   boolean validate(T value);

   Component toComponent(GeyserSession session, String currentValue);

   private static String translate(GeyserSession session, Key key) {
      String translatable = "gamerule." + key.namespace() + "." + key.value().replace('/', '.');
      return MessageTranslator.convertMessage(
         org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component.translatable(translatable), session.locale()
      );
   }

   public static record Bool(Key key, GameRuleCategory category, Boolean defaultValue) implements GameRule<Boolean> {
      public Bool(String key, GameRuleCategory category, Boolean defaultValue) {
         this(MinecraftKey.key(key), category, defaultValue);
      }

      @Override
      public TypeAdapter<Boolean> adapter() {
         return TypeAdapter.BOOLEAN;
      }

      public boolean validate(Boolean value) {
         return value != null;
      }

      @Override
      public Component toComponent(GeyserSession session, String currentValue) {
         return ToggleComponent.of(GameRule.translate(session, this.key), this.adapter().parser().apply(currentValue));
      }
   }

   public static record Int(Key key, GameRuleCategory category, Integer defaultValue, int max, int min) implements GameRule<Integer> {
      public Int(String key, GameRuleCategory category, Integer defaultValue, int max, int min) {
         this(MinecraftKey.key(key), category, defaultValue, max, min);
      }

      @Override
      public TypeAdapter<Integer> adapter() {
         return TypeAdapter.INTEGER;
      }

      public boolean validate(Integer value) {
         return value <= this.max && value >= this.min;
      }

      @Override
      public Component toComponent(GeyserSession session, String currentValue) {
         return InputComponent.of(GameRule.translate(session, this.key), currentValue, currentValue);
      }
   }
}
