package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.services.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.services.State;

@FunctionalInterface
public interface SideEffectService<Context> extends Service<Context, State> {
   @NonNull
   State handle(@NonNull Context context) throws Exception;
}
