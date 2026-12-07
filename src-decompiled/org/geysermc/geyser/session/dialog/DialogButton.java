package org.geysermc.geyser.session.dialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.dialog.action.DialogAction;
import org.geysermc.geyser.translator.text.MessageTranslator;

public record DialogButton(String label, Optional<DialogAction> action) {
   public static List<DialogButton> readList(Optional<GeyserSession> session, List<NbtMap> tag, Dialog.IdGetter idGetter) {
      if (tag == null) {
         return List.of();
      } else {
         List<DialogButton> buttons = new ArrayList<>();

         for (NbtMap map : tag) {
            buttons.add(read(session, map, idGetter).orElseThrow());
         }

         return buttons;
      }
   }

   public static Optional<DialogButton> read(Optional<GeyserSession> session, Object tag, Dialog.IdGetter idGetter) {
      return tag instanceof NbtMap map
         ? Optional.of(new DialogButton(MessageTranslator.convertFromNullableNbtTag(session, map.get("label")), DialogAction.read(map.get("action"), idGetter)))
         : Optional.empty();
   }
}
