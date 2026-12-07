package org.geysermc.geyser.session.dialog;

import java.util.List;
import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.MinecraftKey;

public class ConfirmationDialog extends DialogWithButtons {
   public static final Key TYPE = MinecraftKey.key("confirmation");
   private final DialogButton yes;
   private final DialogButton no;

   public ConfirmationDialog(Optional<GeyserSession> session, NbtMap map, Dialog.IdGetter idGetter) {
      super(session, map, Optional.empty());
      this.yes = DialogButton.read(session, map.get("yes"), idGetter).orElseThrow();
      this.no = DialogButton.read(session, map.get("no"), idGetter).orElseThrow();
   }

   @Override
   protected List<DialogButton> buttons(DialogHolder holder) {
      return List.of(this.yes, this.no);
   }

   @Override
   protected Optional<DialogButton> onCancel() {
      return Optional.of(this.no);
   }
}
