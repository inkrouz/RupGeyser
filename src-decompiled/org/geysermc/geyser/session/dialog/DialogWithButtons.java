package org.geysermc.geyser.session.dialog;

import java.util.List;
import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.cumulus.component.DropdownComponent;
import org.geysermc.cumulus.form.CustomForm.Builder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.dialog.input.ParsedInputs;
import org.geysermc.geyser.text.GeyserLocale;

public abstract class DialogWithButtons extends Dialog {
   protected final Optional<DialogButton> exitAction;

   protected DialogWithButtons(Optional<GeyserSession> session, NbtMap map, Optional<DialogButton> exitAction) {
      super(session, map);
      this.exitAction = exitAction;
   }

   protected abstract List<DialogButton> buttons(DialogHolder holder);

   @Override
   protected void addCustomComponents(DialogHolder holder, Builder builder) {
      List<DialogButton> buttons = this.buttons(holder);
      org.geysermc.cumulus.component.DropdownComponent.Builder dropdown = DropdownComponent.builder();
      dropdown.text(GeyserLocale.getPlayerLocaleString("geyser.dialogs.select_action", holder.session().locale()));

      for (DialogButton button : buttons) {
         dropdown.option(button.label());
      }

      this.exitAction.ifPresent(buttonx -> dropdown.option(buttonx.label()));
      builder.dropdown(dropdown);
      builder.validResultHandler(response -> this.parseInput(holder, response).ifPresent(inputs -> {
            int selection = response.asDropdown();
            if (selection == buttons.size()) {
               holder.runButton(this.exitAction, inputs);
            } else {
               holder.runButton(Optional.of(buttons.get(selection)), inputs);
            }
         }));
   }

   @Override
   protected void addCustomComponents(DialogHolder holder, org.geysermc.cumulus.form.SimpleForm.Builder builder) {
      List<DialogButton> buttons = this.buttons(holder);

      for (DialogButton button : buttons) {
         builder.button(button.label());
      }

      this.exitAction.ifPresent(buttonx -> builder.button(buttonx.label()));
      builder.validResultHandler(response -> {
         if (response.clickedButtonId() == buttons.size()) {
            holder.runButton(this.exitAction, ParsedInputs.EMPTY);
         } else {
            holder.runButton(Optional.of(buttons.get(response.clickedButtonId())), ParsedInputs.EMPTY);
         }
      });
   }

   @Override
   protected Optional<DialogButton> onCancel() {
      return this.exitAction;
   }

   protected static Optional<DialogButton> readDefaultExitAction(Optional<GeyserSession> session, NbtMap map, Dialog.IdGetter idGetter) {
      return DialogButton.read(session, map.get("exit_action"), idGetter);
   }
}
