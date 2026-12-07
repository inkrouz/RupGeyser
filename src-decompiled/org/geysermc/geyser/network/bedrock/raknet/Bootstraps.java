package org.geysermc.geyser.network.bedrock.raknet;

import io.netty.bootstrap.AbstractBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.epoll.Native;
import io.netty.channel.socket.nio.NioChannelOption;
import io.netty.channel.unix.UnixChannelOption;
import java.net.StandardSocketOptions;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.mcprotocollib.network.helper.TransportHelper.TransportMethod;
import org.geysermc.mcprotocollib.network.helper.TransportHelper.TransportType;

public final class Bootstraps {
   private static final int[] REUSEPORT_VERSION = new int[]{3, 9};
   private static final boolean REUSEPORT_AVAILABLE;

   public static boolean isReusePortAvailable() {
      return REUSEPORT_AVAILABLE;
   }

   public static boolean setupBootstrap(AbstractBootstrap bootstrap, TransportType transport) {
      boolean success = true;

      try {
         ChannelFuture future = bootstrap.register();
         if (!future.awaitUninterruptibly(3L, TimeUnit.SECONDS)) {
            GeyserImpl.getInstance().getLogger().debug("Not able to test so_reuseport availability within 3 seconds.");
            future.cancel(true);
            return false;
         } else if (!future.isSuccess()) {
            GeyserImpl.getInstance().getLogger().warning("Could not register bootstrap channel for so_reuseport test: " + future.cause());
            return false;
         } else {
            Channel channel = future.channel();

            try {
               if (transport.method() == TransportMethod.NIO) {
                  if (channel.config().setOption(NioChannelOption.of(StandardSocketOptions.SO_REUSEPORT), true)) {
                     bootstrap.option(NioChannelOption.of(StandardSocketOptions.SO_REUSEPORT), true);
                  } else {
                     GeyserImpl.getInstance().getLogger().debug("NIO SO_REUSEPORT not supported");
                     success = false;
                  }
               } else if (channel.config().setOption(UnixChannelOption.SO_REUSEPORT, true)) {
                  bootstrap.option(UnixChannelOption.SO_REUSEPORT, true);
               } else {
                  GeyserImpl.getInstance().getLogger().debug("so_reuseport is not available despite version being " + Native.KERNEL_VERSION);
                  success = false;
               }
            } finally {
               channel.close().awaitUninterruptibly(3L, TimeUnit.SECONDS);
            }

            return success;
         }
      } catch (Throwable var9) {
         GeyserImpl.getInstance().getLogger().debug("Could not set up reuseport check! %s", var9);
         return false;
      }
   }

   private static int[] fromString(String input) {
      Pattern pattern = Pattern.compile("^(\\d+)\\.(\\d+)");
      Matcher matcher = pattern.matcher(input);
      int[] version = new int[]{0, 0};
      if (matcher.find()) {
         version[0] = Integer.parseInt(matcher.group(1));
         version[1] = Integer.parseInt(matcher.group(2));
      }

      return version;
   }

   private static boolean checkVersion(int[] ver, int i) {
      if (ver[i] > REUSEPORT_VERSION[i]) {
         return true;
      } else if (ver[i] == REUSEPORT_VERSION[i]) {
         return ver.length == i + 1 ? true : checkVersion(ver, i + 1);
      } else {
         return false;
      }
   }

   public static CompletableFuture<Void> allOf(ChannelFuture... futures) {
      if (futures != null && futures.length != 0) {
         CompletableFuture<Channel>[] completableFutures = new CompletableFuture[futures.length];

         for (int i = 0; i < futures.length; i++) {
            ChannelFuture channelFuture = futures[i];
            CompletableFuture<Channel> completableFuture = new CompletableFuture<>();
            channelFuture.addListener(future -> {
               if (future.cause() != null) {
                  completableFuture.completeExceptionally(future.cause());
               }

               completableFuture.complete(channelFuture.channel());
            });
            completableFutures[i] = completableFuture;
         }

         return CompletableFuture.allOf(completableFutures);
      } else {
         return CompletableFuture.completedFuture(null);
      }
   }

   @Generated
   private Bootstraps() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   static {
      String kernelVersion;
      try {
         kernelVersion = Native.KERNEL_VERSION;
         GeyserImpl.getInstance().getLogger().debug("Kernel version: " + kernelVersion);
      } catch (Throwable var2) {
         GeyserImpl.getInstance().getLogger().debug("Could not determine kernel version! " + var2.getMessage());
         kernelVersion = null;
      }

      if (kernelVersion == null) {
         REUSEPORT_AVAILABLE = false;
      } else {
         int[] kernelVer = fromString(kernelVersion);
         REUSEPORT_AVAILABLE = checkVersion(kernelVer, 0);
      }
   }
}
