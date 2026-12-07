package org.geysermc.geyser.session.dialog;

import lombok.Generated;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;

public class DialogManager {
   private final GeyserSession session;
   private DialogHolder open;

   public DialogManager(GeyserSession session) {
      this.session = session;
   }

   public void openDialog(Key dialog) {
      this.openDialog(Dialog.getDialogFromKey(this.session, dialog));
   }

   public void openDialog(Holder<NbtMap> dialog) {
      this.openDialog(Dialog.getDialogFromHolder(this.session, dialog));
   }

   public void openDialog(Dialog dialog) {
      this.open = new DialogHolder(this.session, this, dialog);
      this.session.closeForm();
      dialog.sendForm(this.open);
   }

   public void tick() {
      if (this.open != null) {
         this.open.tick();
      }
   }

   public void close() {
      if (this.open != null) {
         this.open = null;
         this.session.closeForm();
      }
   }

   @Generated
   public DialogHolder open() {
      return this.open;
   }
}
