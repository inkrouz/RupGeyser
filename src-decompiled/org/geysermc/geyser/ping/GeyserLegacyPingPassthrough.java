package org.geysermc.geyser.ping;

import com.google.gson.JsonSyntaxException;
import io.netty.handler.codec.haproxy.HAProxyCommand;
import io.netty.handler.codec.haproxy.HAProxyProxiedProtocol;
import io.netty.util.NetUtil;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.Inet4Address;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.util.VarInts;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.util.JsonUtils;

public class GeyserLegacyPingPassthrough extends Thread implements IGeyserPingPassthrough, Runnable {
   private static final byte[] HAPROXY_BINARY_PREFIX = new byte[]{13, 10, 13, 10, 0, 13, 10, 81, 85, 73, 84, 10};
   private final GeyserImpl geyser;
   private final long interval;
   private GeyserPingInfo pingInfo;
   private volatile boolean shutdown;

   public GeyserLegacyPingPassthrough(GeyserImpl geyser, int interval) {
      this.geyser = geyser;
      this.interval = (long)interval * 1000L;
   }

   @Nullable
   public static IGeyserPingPassthrough init(GeyserImpl geyser) {
      if (!geyser.config().motd().passthroughMotd() && !geyser.config().motd().passthroughPlayerCounts()) {
         return null;
      } else {
         int interval = geyser.config().motd().pingPassthroughInterval() == 0 ? 1 : geyser.config().motd().pingPassthroughInterval();
         geyser.getLogger().debug("Scheduling ping passthrough at an interval of " + interval + " second(s).");
         GeyserLegacyPingPassthrough pingPassthrough = new GeyserLegacyPingPassthrough(geyser, interval);
         pingPassthrough.setName("Geyser LegacyPingPassthrough Thread");
         pingPassthrough.setDaemon(true);
         pingPassthrough.start();
         return pingPassthrough;
      }
   }

   @Override
   public GeyserPingInfo getPingInformation(InetSocketAddress inetSocketAddress) {
      return this.pingInfo;
   }

   public void shutdown() {
      this.shutdown = true;
      this.interrupt();
   }

   @Override
   public void run() {
      while (!this.geyser.isShuttingDown() && !this.shutdown) {
         try (Socket socket = new Socket()) {
            String address = this.geyser.config().java().address();
            int port = this.geyser.config().java().port();
            InetSocketAddress endpoint = new InetSocketAddress(address, port);
            socket.connect(endpoint, 5000);
            ByteArrayOutputStream byteArrayStream = new ByteArrayOutputStream();

            try (DataOutputStream handshake = new DataOutputStream(byteArrayStream)) {
               handshake.write(0);
               VarInts.writeUnsignedInt(handshake, (long)GameProtocol.getJavaProtocolVersion());
               VarInts.writeUnsignedInt(handshake, (long)address.length());
               handshake.writeBytes(address);
               handshake.writeShort(port);
               VarInts.writeUnsignedInt(handshake, 1L);
            }

            byte[] buffer;
            try (DataOutputStream dataOutputStream = new DataOutputStream(socket.getOutputStream())) {
               if (this.geyser.config().advanced().java().useHaproxyProtocol()) {
                  dataOutputStream.write(HAPROXY_BINARY_PREFIX);
                  dataOutputStream.writeByte(32 | HAProxyCommand.PROXY.byteValue());
                  dataOutputStream.writeByte(
                     socket.getLocalAddress() instanceof Inet4Address ? HAProxyProxiedProtocol.TCP4.byteValue() : HAProxyProxiedProtocol.TCP6.byteValue()
                  );
                  byte[] srcAddrBytes = NetUtil.createByteArrayFromIpAddressString(
                     ((InetSocketAddress)socket.getLocalSocketAddress()).getAddress().getHostAddress()
                  );
                  byte[] dstAddrBytes = NetUtil.createByteArrayFromIpAddressString(endpoint.getAddress().getHostAddress());
                  dataOutputStream.writeShort(srcAddrBytes.length + dstAddrBytes.length + 4);
                  dataOutputStream.write(srcAddrBytes);
                  dataOutputStream.write(dstAddrBytes);
                  dataOutputStream.writeShort(((InetSocketAddress)socket.getLocalSocketAddress()).getPort());
                  dataOutputStream.writeShort(port);
               }

               VarInts.writeUnsignedInt(dataOutputStream, (long)byteArrayStream.size());
               dataOutputStream.write(byteArrayStream.toByteArray());
               dataOutputStream.writeByte(1);
               dataOutputStream.writeByte(0);

               try (DataInputStream dataInputStream = new DataInputStream(socket.getInputStream())) {
                  VarInts.readUnsignedInt(dataInputStream);
                  VarInts.readUnsignedInt(dataInputStream);
                  int length = VarInts.readUnsignedInt(dataInputStream);
                  buffer = new byte[length];
                  dataInputStream.readFully(buffer);
                  dataOutputStream.writeByte(9);
                  dataOutputStream.writeByte(1);
                  dataOutputStream.writeLong(System.currentTimeMillis());
                  VarInts.readUnsignedInt(dataInputStream);
               }
            }

            this.pingInfo = JsonUtils.fromJson(buffer, GeyserPingInfo.class);
         } catch (ConnectException | SocketTimeoutException var20) {
            this.pingInfo = null;
            this.geyser.getLogger().debug("Connection timeout for ping passthrough.");
         } catch (JsonSyntaxException var21) {
            this.geyser.getLogger().error("Failed to parse json when pinging server!", var21);
         } catch (EOFException var22) {
            this.pingInfo = null;
            this.geyser.getLogger().warning("Failed to ping the remote Java server! Is it online and configured in Geyser's config?");
         } catch (UnknownHostException var23) {
            this.geyser.getLogger().warning("Unable to resolve remote host! Is the remote server down or invalid?");
         } catch (IOException var24) {
            this.geyser.getLogger().error("IO error while trying to use legacy ping passthrough", var24);
         }

         try {
            Thread.sleep(this.interval);
         } catch (InterruptedException var11) {
         }
      }
   }
}
