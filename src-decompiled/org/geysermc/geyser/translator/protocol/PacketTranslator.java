package org.geysermc.geyser.translator.protocol;

import org.geysermc.geyser.session.GeyserSession;

public abstract class PacketTranslator<T> {
   public abstract void translate(GeyserSession session, T packet);

   public boolean shouldExecuteInEventLoop() {
      return true;
   }
}
