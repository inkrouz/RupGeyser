package org.geysermc.geyser.network.java;

import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelId;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelProgressivePromise;
import io.netty.channel.ChannelPromise;
import io.netty.channel.EventLoop;
import io.netty.channel.Channel.Unsafe;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import java.net.SocketAddress;
import org.checkerframework.checker.nullness.qual.NonNull;

public class ChannelWrapper implements Channel {
   protected final Channel source;
   private volatile SocketAddress remoteAddress;

   public ChannelWrapper(Channel channel) {
      this.source = channel;
   }

   public SocketAddress localAddress() {
      return this.source.localAddress();
   }

   public SocketAddress remoteAddress() {
      return this.remoteAddress == null ? this.source.remoteAddress() : this.remoteAddress;
   }

   public void remoteAddress(SocketAddress socketAddress) {
      this.remoteAddress = socketAddress;
   }

   public ChannelId id() {
      return this.source.id();
   }

   public EventLoop eventLoop() {
      return this.source.eventLoop();
   }

   public Channel parent() {
      return this.source.parent();
   }

   public ChannelConfig config() {
      return this.source.config();
   }

   public boolean isOpen() {
      return this.source.isOpen();
   }

   public boolean isRegistered() {
      return this.source.isRegistered();
   }

   public boolean isActive() {
      return this.source.isActive();
   }

   public ChannelMetadata metadata() {
      return this.source.metadata();
   }

   public ChannelFuture closeFuture() {
      return this.source.closeFuture();
   }

   public boolean isWritable() {
      return this.source.isWritable();
   }

   public long bytesBeforeUnwritable() {
      return this.source.bytesBeforeUnwritable();
   }

   public long bytesBeforeWritable() {
      return this.source.bytesBeforeWritable();
   }

   public Unsafe unsafe() {
      return this.source.unsafe();
   }

   public ChannelPipeline pipeline() {
      return this.source.pipeline();
   }

   public ByteBufAllocator alloc() {
      return this.source.alloc();
   }

   public ChannelFuture bind(SocketAddress socketAddress) {
      return this.source.bind(socketAddress);
   }

   public ChannelFuture connect(SocketAddress socketAddress) {
      return this.source.connect(socketAddress);
   }

   public ChannelFuture connect(SocketAddress socketAddress, SocketAddress socketAddress1) {
      return this.source.connect(socketAddress, socketAddress1);
   }

   public ChannelFuture disconnect() {
      return this.source.disconnect();
   }

   public ChannelFuture close() {
      return this.source.disconnect();
   }

   public ChannelFuture deregister() {
      return this.source.deregister();
   }

   public ChannelFuture bind(SocketAddress socketAddress, ChannelPromise channelPromise) {
      return this.source.bind(socketAddress, channelPromise);
   }

   public ChannelFuture connect(SocketAddress socketAddress, ChannelPromise channelPromise) {
      return this.source.connect(socketAddress, channelPromise);
   }

   public ChannelFuture connect(SocketAddress socketAddress, SocketAddress socketAddress1, ChannelPromise channelPromise) {
      return this.source.connect(socketAddress, socketAddress1, channelPromise);
   }

   public ChannelFuture disconnect(ChannelPromise channelPromise) {
      return this.source.disconnect(channelPromise);
   }

   public ChannelFuture close(ChannelPromise channelPromise) {
      return this.source.close(channelPromise);
   }

   public ChannelFuture deregister(ChannelPromise channelPromise) {
      return this.source.deregister(channelPromise);
   }

   public Channel read() {
      this.source.read();
      return this;
   }

   public ChannelFuture write(Object o) {
      return this.source.write(o);
   }

   public ChannelFuture write(Object o, ChannelPromise channelPromise) {
      return this.source.write(o, channelPromise);
   }

   public Channel flush() {
      return this.source.flush();
   }

   public ChannelFuture writeAndFlush(Object o, ChannelPromise channelPromise) {
      return this.source.writeAndFlush(o, channelPromise);
   }

   public ChannelFuture writeAndFlush(Object o) {
      return this.source.writeAndFlush(o);
   }

   public ChannelPromise newPromise() {
      return this.source.newPromise();
   }

   public ChannelProgressivePromise newProgressivePromise() {
      return this.source.newProgressivePromise();
   }

   public ChannelFuture newSucceededFuture() {
      return this.source.newSucceededFuture();
   }

   public ChannelFuture newFailedFuture(Throwable throwable) {
      return this.source.newFailedFuture(throwable);
   }

   public ChannelPromise voidPromise() {
      return this.source.voidPromise();
   }

   public <T> Attribute<T> attr(AttributeKey<T> attributeKey) {
      return this.source.attr(attributeKey);
   }

   public <T> boolean hasAttr(AttributeKey<T> attributeKey) {
      return this.source.hasAttr(attributeKey);
   }

   public int compareTo(@NonNull Channel o) {
      return this.source.compareTo(o);
   }
}
