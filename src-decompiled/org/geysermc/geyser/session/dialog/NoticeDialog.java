package org.geysermc.geyser.session.dialog;

import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.cumulus.form.CustomForm.Builder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.dialog.input.ParsedInputs;
import org.geysermc.geyser.util.MinecraftKey;

public class NoticeDialog extends Dialog {
   public static final Key TYPE = MinecraftKey.key("notice");
   private final Optional<DialogButton> button;

   public NoticeDialog(Optional<GeyserSession> session, NbtMap map, Dialog.IdGetter idGetter) {
      super(session, map);
      this.button = DialogButton.read(session, map.getCompound("action"), idGetter);
   }

   @Override
   protected Optional<DialogButton> onCancel() {
      return this.button;
   }

   @Override
   protected void addCustomComponents(DialogHolder holder, Builder builder) {
      builder.validResultHandler(response -> this.parseInput(holder, response).ifPresent(inputs -> holder.runButton(this.button, inputs)));
   }

   @Override
   protected void addCustomComponents(DialogHolder holder, org.geysermc.cumulus.form.SimpleForm.Builder builder) {
      builder.button(this.button.map(DialogButton::label).orElse("gui.ok")).validResultHandler(response -> holder.runButton(this.button, ParsedInputs.EMPTY));
   }
}
