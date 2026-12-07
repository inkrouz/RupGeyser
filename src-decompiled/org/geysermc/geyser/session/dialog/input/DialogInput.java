package org.geysermc.geyser.session.dialog.input;

import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.cumulus.form.CustomForm.Builder;
import org.geysermc.cumulus.response.CustomFormResponse;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.MinecraftKey;

public abstract class DialogInput<T> {
   protected final String key;
   protected final String label;

   protected DialogInput(Optional<GeyserSession> session, NbtMap map) {
      this.key = map.getString("key");
      this.label = MessageTranslator.convertFromNullableNbtTag(session, map.get("label"));
   }

   public void addComponent(Builder builder) {
      this.addComponent(builder, Optional.empty());
   }

   public abstract void addComponent(Builder builder, Optional<T> restored);

   public abstract T read(CustomFormResponse response) throws DialogInputParseException;

   public abstract String asSubstitution(T value);

   public abstract void addToMap(NbtMapBuilder builder, T value);

   public abstract T defaultValue();

   public static DialogInput<?> read(Optional<GeyserSession> session, NbtMap tag) {
      Key type = MinecraftKey.key(tag.getString("type"));
      if (type.equals(BooleanInput.TYPE)) {
         return new BooleanInput(session, tag);
      } else if (type.equals(NumberRangeInput.TYPE)) {
         return new NumberRangeInput(session, tag);
      } else if (type.equals(SingleOptionInput.TYPE)) {
         return new SingleOptionInput(session, tag);
      } else if (type.equals(TextInput.TYPE)) {
         return new TextInput(session, tag);
      } else {
         throw new UnsupportedOperationException("Unknown dialog input type " + type);
      }
   }
}
