package org.geysermc.geyser.ping;

import java.net.InetSocketAddress;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface IGeyserPingPassthrough {
   @Nullable
   GeyserPingInfo getPingInformation(InetSocketAddress inetSocketAddress);
}
