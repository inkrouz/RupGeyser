package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.constructor;

import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.error.Mark;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.error.MarkedYAMLException;

public class ConstructorException extends MarkedYAMLException {
   private static final long serialVersionUID = -8816339931365239910L;

   protected ConstructorException(String context, Mark contextMark, String problem, Mark problemMark, Throwable cause) {
      super(context, contextMark, problem, problemMark, cause);
   }

   protected ConstructorException(String context, Mark contextMark, String problem, Mark problemMark) {
      this(context, contextMark, problem, problemMark, null);
   }
}
