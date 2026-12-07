package org.geysermc.geyser.event.type;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.event.bedrock.SessionDisconnectEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;

public class SessionDisconnectEventImpl extends SessionDisconnectEvent {
   private final Component reasonComponent;

   public SessionDisconnectEventImpl(@NonNull GeyserSession session, Component reason) {
      super(session, MessageTranslator.convertToPlainText(reason, session.locale()));
      this.reasonComponent = reason;
   }

   @Generated
   public Component getReasonComponent() {
      return this.reasonComponent;
   }
}
