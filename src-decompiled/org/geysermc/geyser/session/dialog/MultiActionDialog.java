package org.geysermc.geyser.session.dialog;

import java.util.List;
import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.MinecraftKey;

public class MultiActionDialog extends DialogWithButtons {
   public static final Key TYPE = MinecraftKey.key("multi_action");
   private final List<DialogButton> buttons;

   protected MultiActionDialog(Optional<GeyserSession> session, NbtMap map, Dialog.IdGetter idGetter) {
      super(session, map, readDefaultExitAction(session, map, idGetter));
      this.buttons = DialogButton.readList(session, map.getList("actions", NbtType.COMPOUND), idGetter);
   }

   @Override
   protected List<DialogButton> buttons(DialogHolder holder) {
      return this.buttons;
   }
}
