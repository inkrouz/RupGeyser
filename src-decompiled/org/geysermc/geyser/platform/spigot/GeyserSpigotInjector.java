package org.geysermc.geyser.platform.spigot;

import com.viaversion.viaversion.bukkit.handlers.BukkitChannelInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.DefaultEventLoopGroup;
import io.netty.channel.local.LocalAddress;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.net.InetAddress;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Bukkit;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.network.java.GeyserInjector;
import org.geysermc.geyser.network.java.LocalServerChannelWrapper;
import org.geysermc.geyser.network.java.LocalSession;
import org.geysermc.mcprotocollib.protocol.MinecraftConstants;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;

public class GeyserSpigotInjector extends GeyserInjector {
   private final boolean isViaVersion;
   private List<ChannelFuture> allServerChannels;

   public GeyserSpigotInjector(boolean isViaVersion) {
      this.isViaVersion = isViaVersion;
   }

   @Override
   protected void initializeLocalChannel0(GeyserBootstrap bootstrap) throws Exception {
      Class<?> serverClazz;
      try {
         serverClazz = Class.forName("net.minecraft.server.MinecraftServer");
      } catch (ClassNotFoundException var14) {
         String prefix = Bukkit.getServer().getClass().getPackage().getName().replace("org.bukkit.craftbukkit", "net.minecraft.server");
         serverClazz = Class.forName(prefix + ".MinecraftServer");
      }

      Method getServer = serverClazz.getDeclaredMethod("getServer");
      Object server = getServer.invoke(null);
      Object connection = null;

      for (Method m : serverClazz.getDeclaredMethods()) {
         if ((m.getReturnType().getSimpleName().equals("ServerConnection") || m.getReturnType().getSimpleName().equals("ServerConnectionListener"))
            && m.getParameterTypes().length == 0) {
            connection = m.invoke(server);
         }
      }

      if (connection == null) {
         throw new RuntimeException("Unable to find ServerConnection class!");
      } else {
         ChannelFuture listeningChannel = null;

         for (Field field : connection.getClass().getDeclaredFields()) {
            if (field.getType() == List.class) {
               field.setAccessible(true);
               boolean rightList = ((ParameterizedType)field.getGenericType()).getActualTypeArguments()[0] == ChannelFuture.class;
               if (rightList) {
                  this.allServerChannels = (List<ChannelFuture>)field.get(connection);
                  Iterator var12 = this.allServerChannels.iterator();
                  if (var12.hasNext()) {
                     ChannelFuture o = (ChannelFuture)var12.next();
                     listeningChannel = o;
                  }
               }
            }
         }

         if (listeningChannel == null) {
            throw new RuntimeException("Unable to find listening channel!");
         } else {
            final ChannelInitializer<Channel> childHandler = this.getChildHandler(bootstrap, listeningChannel);
            final Method initChannel = childHandler.getClass().getDeclaredMethod("initChannel", Channel.class);
            initChannel.setAccessible(true);
            ChannelFuture channelFuture = ((ServerBootstrap)((ServerBootstrap)new ServerBootstrap().channel(LocalServerChannelWrapper.class))
                  .childHandler(new ChannelInitializer<Channel>() {
                     protected void initChannel(@NonNull Channel ch) throws Exception {
                        initChannel.invoke(childHandler, ch);
                        int index = ch.pipeline().names().indexOf("encoder");
                        String baseName = index != -1 ? "encoder" : "outbound_config";
                        if (bootstrap.config().advanced().java().disableCompression() && GeyserSpigotCompressionDisabler.ENABLED) {
                           ch.pipeline().addAfter(baseName, "geyser-compression-disabler", new GeyserSpigotCompressionDisabler());
                        }
                     }
                  })
                  .group(new DefaultEventLoopGroup(0, new DefaultThreadFactory("Geyser Spigot connection thread", 10)))
                  .localAddress(LocalAddress.ANY))
               .bind()
               .syncUninterruptibly();
            this.allServerChannels.add(channelFuture);
            this.localChannel = channelFuture;
            this.serverSocketAddress = channelFuture.channel().localAddress();
            this.workAroundWeirdBug(bootstrap);
         }
      }
   }

   private ChannelInitializer<Channel> getChildHandler(GeyserBootstrap bootstrap, ChannelFuture listeningChannel) {
      List<String> names = listeningChannel.channel().pipeline().names();
      ChannelInitializer<Channel> childHandler = null;

      for (String name : names) {
         ChannelHandler handler = listeningChannel.channel().pipeline().get(name);

         try {
            Field childHandlerField = handler.getClass().getDeclaredField("childHandler");
            childHandlerField.setAccessible(true);
            childHandler = (ChannelInitializer<Channel>)childHandlerField.get(handler);
            if (this.isViaVersion && childHandler instanceof BukkitChannelInitializer) {
               childHandler = ((BukkitChannelInitializer)childHandler).original();
            }
            break;
         } catch (Exception var9) {
            if (bootstrap.config().debugMode()) {
               bootstrap.getGeyserLogger().debug("The handler " + name + " isn't a ChannelInitializer. THIS ERROR IS SAFE TO IGNORE!");
               var9.printStackTrace();
            }
         }
      }

      if (childHandler == null) {
         throw new RuntimeException();
      } else {
         return childHandler;
      }
   }

   private void workAroundWeirdBug(GeyserBootstrap bootstrap) {
      MinecraftProtocol protocol = new MinecraftProtocol();
      LocalSession session = new LocalSession(this.serverSocketAddress, InetAddress.getLoopbackAddress().getHostAddress(), protocol, Runnable::run);
      session.setFlag(MinecraftConstants.CLIENT_HOST, bootstrap.config().java().address());
      session.setFlag(MinecraftConstants.CLIENT_PORT, Integer.valueOf(bootstrap.config().java().port()));
      session.connect();
   }

   @Override
   public void shutdown() {
      if (this.allServerChannels != null) {
         this.allServerChannels.remove(this.localChannel);
         this.allServerChannels = null;
      }

      super.shutdown();
   }
}
