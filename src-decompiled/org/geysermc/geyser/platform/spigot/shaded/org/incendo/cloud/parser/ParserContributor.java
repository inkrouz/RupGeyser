package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser;

public interface ParserContributor {
   <C> void contribute(ParserRegistry<C> registry);
}
