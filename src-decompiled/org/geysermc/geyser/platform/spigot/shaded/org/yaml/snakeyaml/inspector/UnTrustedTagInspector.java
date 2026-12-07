package org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.inspector;

import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.nodes.Tag;

public final class UnTrustedTagInspector implements TagInspector {
   @Override
   public boolean isGlobalTagAllowed(Tag tag) {
      return false;
   }
}
