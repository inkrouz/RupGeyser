package org.geysermc.geyser.platform.spigot;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import org.bukkit.Bukkit;
import org.geysermc.geyser.GeyserImpl;

public class GeyserSpigotCompressionDisabler extends ChannelOutboundHandlerAdapter {
   static final boolean ENABLED;
   private static final Class<?> COMPRESSION_PACKET_CLASS;
   private static final Class<?> LOGIN_SUCCESS_PACKET_CLASS;
   private static final boolean PROTOCOL_SUPPORT_INSTALLED = Bukkit.getPluginManager().getPlugin("ProtocolSupport") != null;

   public GeyserSpigotCompressionDisabler() {
      if (!ENABLED) {
         throw new RuntimeException("Geyser compression disabler cannot be initialized in its current state!");
      }
   }

   public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
      Class<?> msgClass = msg.getClass();
      if (!COMPRESSION_PACKET_CLASS.isAssignableFrom(msgClass)) {
         removeCompressionHandlers(ctx);
         if (LOGIN_SUCCESS_PACKET_CLASS.isAssignableFrom(msgClass)) {
            ctx.channel().pipeline().remove(this);
         }

         super.write(ctx, msg, promise);
      } else if (PROTOCOL_SUPPORT_INSTALLED) {
         promise.setSuccess();
      }
   }

   private static void removeCompressionHandlers(ChannelHandlerContext ctx) {
      if (ctx.pipeline().get("compress") != null) {
         ctx.pipeline().remove("compress");
      }

      if (ctx.pipeline().get("decompress") != null) {
         ctx.pipeline().remove("decompress");
      }
   }

   private static Class<?> findCompressionPacket() throws ClassNotFoundException {
      try {
         return Class.forName("net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket");
      } catch (ClassNotFoundException var4) {
         try {
            return Class.forName("net.minecraft.network.protocol.login.PacketLoginOutSetCompression");
         } catch (ClassNotFoundException var3) {
            String prefix = Bukkit.getServer().getClass().getPackage().getName().replace("org.bukkit.craftbukkit", "net.minecraft.server");
            return Class.forName(prefix + ".PacketLoginOutSetCompression");
         }
      }
   }

   private static Class<?> findLoginSuccessPacket() throws ClassNotFoundException {
      try {
         return Class.forName("net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket");
      } catch (ClassNotFoundException var4) {
         try {
            return Class.forName("net.minecraft.network.protocol.login.PacketLoginOutSuccess");
         } catch (ClassNotFoundException var3) {
            String prefix = Bukkit.getServer().getClass().getPackage().getName().replace("org.bukkit.craftbukkit", "net.minecraft.server");
            return Class.forName(prefix + ".PacketLoginOutSuccess");
         }
      }
   }

   static {
      Class<?> compressionPacketClass = null;
      Class<?> loginSuccessPacketClass = null;
      boolean enabled = false;

      try {
         compressionPacketClass = findCompressionPacket();
         loginSuccessPacketClass = findLoginSuccessPacket();
         enabled = true;
      } catch (Exception var4) {
         GeyserImpl.getInstance().getLogger().error("Could not initialize compression disabler!", var4);
      }

      COMPRESSION_PACKET_CLASS = compressionPacketClass;
      LOGIN_SUCCESS_PACKET_CLASS = loginSuccessPacketClass;
      ENABLED = enabled;
   }
}
