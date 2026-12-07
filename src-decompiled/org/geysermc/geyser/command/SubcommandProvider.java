package org.geysermc.geyser.command;

import java.util.List;
import org.geysermc.geyser.session.GeyserSession;

public interface SubcommandProvider {
   List<String> getCached(GeyserSession session, String command);

   void refresh(GeyserSession session, Runnable onChange);
}
