package org.geysermc.geyser.network.bedrock.nethernet;

import io.netty.channel.Channel;
import javax.crypto.SecretKey;
import org.cloudburstmc.protocol.bedrock.BedrockSessionFactory;
import org.geysermc.geyser.network.bedrock.GeyserBedrockPeer;

public class NetherNetPeer extends GeyserBedrockPeer {
   private static final int EQUIVALENT_RAK_VERSION = 11;

   public NetherNetPeer(Channel channel, BedrockSessionFactory sessionFactory) {
      super(channel, sessionFactory);
   }

   @Override
   public void enableEncryption(SecretKey secretKey) {
   }

   @Override
   public int getRakVersion() {
      return 11;
   }
}
