package org.geysermc.geyser.session.dialog.action;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.dialog.Dialog;
import org.geysermc.geyser.session.dialog.input.ParsedInputs;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundCustomClickActionPacket;

public interface DialogAction {
   static Optional<DialogAction> read(Object tag, Dialog.IdGetter idGetter) {
      if (tag instanceof NbtMap map) {
         Key type = MinecraftKey.key(map.getString("type"));
         if (type.equals(DialogAction.OpenUrl.TYPE)) {
            return Optional.of(new DialogAction.OpenUrl(map.getString("url")));
         } else if (type.equals(DialogAction.RunCommand.TYPE)) {
            return Optional.of(new DialogAction.RunCommand(map.getString("command")));
         } else if (type.equals(DialogAction.ShowDialog.TYPE)) {
            return Optional.of(DialogAction.ShowDialog.read(map.get("dialog"), idGetter));
         } else if (type.equals(DialogAction.Custom.TYPE)) {
            return Optional.of(new DialogAction.Custom(MinecraftKey.key(map.getString("id")), map.getCompound("payload")));
         } else if (type.equals(DialogAction.DynamicRunCommand.TYPE)) {
            return Optional.of(DialogAction.DynamicRunCommand.read(map.getString("template")));
         } else {
            return type.equals(DialogAction.DynamicCustom.TYPE)
               ? Optional.of(new DialogAction.DynamicCustom(MinecraftKey.key(map.getString("id")), map.getCompound("additions")))
               : Optional.empty();
         }
      } else {
         return Optional.empty();
      }
   }

   void run(GeyserSession session, ParsedInputs inputs);

   public interface CommandAction extends DialogAction {
      String command(GeyserSession session, ParsedInputs inputs);

      default String trimmedCommand(GeyserSession session, ParsedInputs inputs) {
         String command = this.command(session, inputs);
         return command.startsWith("/") ? command.substring(1) : command;
      }

      @Override
      default void run(GeyserSession session, ParsedInputs inputs) {
         throw new IllegalCallerException("Should be implemented elsewhere to run with a confirmation form");
      }
   }

   public static record Custom(Key id, @Nullable NbtMap tag) implements DialogAction {
      public static final Key TYPE = MinecraftKey.key("custom");

      @Override
      public void run(GeyserSession session, ParsedInputs inputs) {
         session.sendDownstreamPacket(new ServerboundCustomClickActionPacket(this.id, this.tag));
      }
   }

   public static record DynamicCustom(Key id, NbtMap additions) implements DialogAction {
      public static final Key TYPE = MinecraftKey.key("dynamic/custom");

      @Override
      public void run(GeyserSession session, ParsedInputs inputs) {
         NbtMapBuilder map = inputs.asNbtMap().toBuilder();
         map.putAll(this.additions);
         session.sendDownstreamPacket(new ServerboundCustomClickActionPacket(this.id, map.build()));
      }
   }

   public static record DynamicRunCommand(List<String> segments, List<String> variables) implements DialogAction.CommandAction {
      public static final Key TYPE = MinecraftKey.key("dynamic/run_command");

      private static DialogAction.DynamicRunCommand read(String command) {
         int length = command.length();
         int lastVariable = 0;
         int nextVariable = command.indexOf(36);
         List<String> segments = new ArrayList<>();
         List<String> variables = new ArrayList<>();

         while (nextVariable != -1) {
            if (nextVariable != length - 1 && command.charAt(nextVariable + 1) == '(') {
               segments.add(command.substring(lastVariable, nextVariable));
               int variableEnd = command.indexOf(41, nextVariable + 1);
               if (variableEnd == -1) {
                  throw new IllegalArgumentException("Command ended with an open variable");
               }

               variables.add(command.substring(nextVariable + 2, variableEnd));
               lastVariable = variableEnd + 1;
               nextVariable = command.indexOf(36, lastVariable);
            } else {
               nextVariable = command.indexOf(36, nextVariable + 1);
            }
         }

         if (lastVariable == 0) {
            throw new IllegalArgumentException("No variables in command template");
         } else {
            if (lastVariable != length) {
               segments.add(command.substring(lastVariable));
            }

            return new DialogAction.DynamicRunCommand(segments, variables);
         }
      }

      @Override
      public String command(GeyserSession session, ParsedInputs inputs) {
         StringBuilder command = new StringBuilder();
         List<String> parsedVariables = this.variables.stream().map(inputs::getSubstitution).toList();

         for (int i = 0; i < this.variables.size(); i++) {
            command.append(this.segments.get(i)).append(parsedVariables.get(i));
         }

         if (this.segments.size() > this.variables.size()) {
            command.append(this.segments.getLast());
         }

         return command.toString();
      }
   }

   public static record OpenUrl(String url) implements DialogAction {
      public static final Key TYPE = MinecraftKey.key("open_url");

      @Override
      public void run(GeyserSession session, ParsedInputs inputs) {
         throw new IllegalCallerException("Should be implemented elsewhere to open a form");
      }
   }

   public static record RunCommand(String command) implements DialogAction.CommandAction {
      public static final Key TYPE = MinecraftKey.key("run_command");
   }

   public static record ShowDialog(Optional<Dialog> dialog, Holder<NbtMap> holder) implements DialogAction {
      public static final Key TYPE = MinecraftKey.key("show_dialog");

      public ShowDialog(Dialog dialog) {
         this(Optional.of(dialog), null);
      }

      private static DialogAction.ShowDialog read(Object dialog, Dialog.IdGetter idGetter) {
         if (dialog instanceof NbtMap map) {
            return new DialogAction.ShowDialog(Optional.empty(), Holder.ofCustom(map));
         } else if (dialog instanceof String string) {
            return new DialogAction.ShowDialog(Optional.empty(), Holder.ofId(idGetter.applyAsInt(MinecraftKey.key(string))));
         } else {
            throw new IllegalArgumentException("Expected dialog in show_dialog action to be a NBT map or a resource location");
         }
      }

      @Override
      public void run(GeyserSession session, ParsedInputs inputs) {
         this.dialog.ifPresentOrElse(normal -> session.getDialogManager().openDialog(normal), () -> session.getDialogManager().openDialog(this.holder));
      }
   }
}
