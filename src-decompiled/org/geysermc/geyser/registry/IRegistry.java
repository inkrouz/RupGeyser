package org.geysermc.geyser.registry;

import java.util.function.Consumer;

interface IRegistry<M> {
   M get();

   void set(M mappings);

   void register(Consumer<M> consumer);
}
