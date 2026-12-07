package org.geysermc.geyser.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatType;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration.Parameter;

public record ChatDecoration(String translationKey, List<Parameter> parameters, Style deserializedStyle) implements ChatTypeDecoration {
   @Override
   public NbtMap style() {
      throw new UnsupportedOperationException();
   }

   public static ChatType readChatType(RegistryEntryContext context) {
      NbtMap tag = context.data();
      NbtMap chat = tag.getCompound("chat", null);
      if (chat == null) {
         return new ChatType(null, null);
      } else {
         String translationKey = chat.getString("translation_key");
         NbtMap styleTag = chat.getCompound("style");
         Style style = MessageTranslator.getStyleFromNbtMap(styleTag);
         List<Parameter> parameters = new ArrayList<>();

         for (String parameter : chat.getList("parameters", NbtType.STRING)) {
            parameters.add(Parameter.valueOf(parameter.toUpperCase(Locale.ROOT)));
         }

         return new ChatType(new ChatDecoration(translationKey, parameters, style), null);
      }
   }

   public static Style getStyle(ChatTypeDecoration decoration) {
      return decoration instanceof ChatDecoration chatDecoration
         ? chatDecoration.deserializedStyle()
         : MessageTranslator.getStyleFromNbtMap(decoration.style());
   }
}
