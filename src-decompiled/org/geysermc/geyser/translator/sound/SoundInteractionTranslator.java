package org.geysermc.geyser.translator.sound;

import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.session.GeyserSession;

public interface SoundInteractionTranslator<T> {
   void translate(GeyserSession session, Vector3f position, T value);
}
