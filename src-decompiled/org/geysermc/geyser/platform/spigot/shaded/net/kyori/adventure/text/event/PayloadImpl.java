package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.dialog.DialogLike;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.jspecify.annotations.Nullable;

final class PayloadImpl {
   private PayloadImpl() {
   }

   static record CustomImpl(Key key, @Nullable BinaryTagHolder nbt) implements ClickEvent.Payload.Custom {
   }

   static record DialogImpl(DialogLike dialog) implements ClickEvent.Payload.Dialog {
   }

   static record IntImpl(int integer) implements ClickEvent.Payload.Int {
   }

   static record TextImpl(String value) implements ClickEvent.Payload.Text {
   }
}
