package org.geysermc.geyser.session.cache.registry;

@FunctionalInterface
public interface JavaRegistryProvider {
   <T> JavaRegistry<T> registry(JavaRegistryKey<T> registryKey);
}
