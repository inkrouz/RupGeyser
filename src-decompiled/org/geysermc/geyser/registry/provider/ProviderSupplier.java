package org.geysermc.geyser.registry.provider;

public interface ProviderSupplier {
   Object create(Object... args);
}
