package org.geysermc.geyser.registry.loader;

@FunctionalInterface
public interface RegistryLoader<I, O> {
   O load(I input);
}
