package org.geysermc.geyser.session.dialog;

import java.util.List;
import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.GeyserHolderSet;
import org.geysermc.geyser.session.dialog.action.DialogAction;
import org.geysermc.geyser.util.MinecraftKey;

public class DialogListDialog extends DialogWithButtons {
   public static final Key TYPE = MinecraftKey.key("dialog_list");
   private final GeyserHolderSet<Dialog> dialogs;

   public DialogListDialog(Optional<GeyserSession> session, NbtMap map, Dialog.IdGetter idGetter) {
      super(session, map, readDefaultExitAction(session, map, idGetter));
      this.dialogs = GeyserHolderSet.readHolderSet(
         JavaRegistries.DIALOG, map.get("dialogs"), idGetter, dialog -> Dialog.readDialogFromNbt(session, dialog, idGetter)
      );
   }

   @Override
   protected List<DialogButton> buttons(DialogHolder holder) {
      return this.dialogs
         .resolve(holder.session())
         .stream()
         .map(dialog -> new DialogButton(dialog.externalTitle().orElseGet(dialog::title), Optional.of(new DialogAction.ShowDialog(dialog))))
         .toList();
   }
}
