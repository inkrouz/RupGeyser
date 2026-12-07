package org.geysermc.geyser.network.bedrock;

import io.netty.channel.Channel;
import java.net.SocketAddress;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.BedrockSessionFactory;

public class GeyserBedrockPeer extends BedrockPeer {
   private SocketAddress proxiedAddress;

   public GeyserBedrockPeer(Channel channel, BedrockSessionFactory sessionFactory) {
      super(channel, sessionFactory);
   }

   public SocketAddress getRealAddress() {
      SocketAddress proxied = this.proxiedAddress;
      return proxied == null ? this.getSocketAddress() : proxied;
   }

   public void setProxiedAddress(SocketAddress proxiedAddress) {
      this.proxiedAddress = proxiedAddress;
   }
}
