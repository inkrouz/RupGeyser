package org.geysermc.geyser.network.bedrock;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.OptionalInt;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.compat.BedrockCompat;
import org.cloudburstmc.protocol.bedrock.data.ExperimentData;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.data.ResourcePackType;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.SimpleCompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.ZlibCompression;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.LoginPacket;
import org.cloudburstmc.protocol.bedrock.packet.ModalFormResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestNetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackClientResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackDataInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePacksInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket.Status;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.util.Zlib;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.bedrock.SessionInitializeEvent;
import org.geysermc.geyser.api.network.AuthType;
import org.geysermc.geyser.api.pack.PackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.ResourcePackManifest;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;
import org.geysermc.geyser.event.type.SessionLoadResourcePacksEventImpl;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.pack.url.GeyserUrlPackCodec;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.PacketTranslatorRegistry;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.loader.ResourcePackLoader;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.PendingMicrosoftAuthentication;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.LoginEncryptionUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.geyser.util.VersionCheckUtils;
import tel.inkro.patch.Gate;

public class UpstreamPacketHandler extends LoggingPacketHandler {
   private boolean networkSettingsRequested = false;
   private boolean receivedLoginPacket = false;
   private boolean finishedResourcePackSending = false;
   private final Deque<String> packsToSend = new ArrayDeque<>();
   private final CompressionStrategy compressionStrategy;
   private static final int PACKET_SEND_DELAY = 200;
   private final Queue<ResourcePackChunkRequestPacket> chunkRequestQueue = new ConcurrentLinkedQueue<>();
   private boolean currentlySendingChunks = false;
   private SessionLoadResourcePacksEventImpl resourcePackLoadEvent;

   public UpstreamPacketHandler(GeyserImpl geyser, GeyserSession session) {
      super(geyser, session);
      ZlibCompression compression = new ZlibCompression(Zlib.RAW);
      compression.setLevel(this.geyser.config().advanced().bedrock().compressionLevel());
      this.compressionStrategy = new SimpleCompressionStrategy(compression);
   }

   private PacketSignal translateAndDefault(BedrockPacket packet) {
      ((PacketTranslatorRegistry<BedrockPacket>)Registries.BEDROCK_PACKET_TRANSLATORS).translate(packet.getClass(), packet, this.session, false);
      return PacketSignal.HANDLED;
   }

   @Override
   PacketSignal defaultHandler(BedrockPacket packet) {
      return this.translateAndDefault(packet);
   }

   private boolean setCorrectCodec(int protocolVersion) {
      BedrockCodec packetCodec = GameProtocol.getBedrockCodec(protocolVersion);
      if (packetCodec == null) {
         String supportedVersions = GameProtocol.getAllSupportedBedrockVersions();
         if (protocolVersion > GameProtocol.DEFAULT_BEDROCK_PROTOCOL) {
            String disconnectMessage = GeyserLocale.getLocaleStringLog("geyser.network.outdated.server", supportedVersions);
            OptionalInt latestRelease = VersionCheckUtils.getLatestBedrockRelease();
            if (latestRelease.isPresent() && latestRelease.getAsInt() == protocolVersion) {
               disconnectMessage = disconnectMessage
                  + "\n"
                  + GeyserLocale.getLocaleStringLog("geyser.version.new.on_disconnect", "https://geysermc.org/download");
            }

            this.session.disconnect(disconnectMessage);
            return false;
         } else if (protocolVersion < GameProtocol.DEFAULT_BEDROCK_PROTOCOL) {
            this.session.getUpstream().getSession().setCodec(BedrockCompat.disconnectCompat(protocolVersion));
            this.session.disconnect(GeyserLocale.getLocaleStringLog("geyser.network.outdated.client", supportedVersions));
            return false;
         } else {
            throw new IllegalStateException("Default codec of protocol version " + protocolVersion + " should have been found");
         }
      } else {
         this.session.getUpstream().getSession().setCodec(packetCodec);
         return true;
      }
   }

   @Override
   public void onDisconnect(CharSequence reason) {
      if ("disconnect.closed".contentEquals(reason)) {
         this.session.getUpstream().getSession().setDisconnectReason(GeyserLocale.getLocaleStringLog("geyser.network.disconnect.closed_by_remote_peer"));
      } else if ("disconnect.timeout".contentEquals(reason)) {
         this.session.getUpstream().getSession().setDisconnectReason(GeyserLocale.getLocaleStringLog("geyser.network.disconnect.timed_out"));
      }

      this.session.disconnect(this.session.getUpstream().getSession().getDisconnectReason().toString());
   }

   @Override
   public PacketSignal handle(RequestNetworkSettingsPacket packet) {
      if (!this.setCorrectCodec(packet.getProtocolVersion())) {
         return PacketSignal.HANDLED;
      } else {
         NetworkSettingsPacket responsePacket = new NetworkSettingsPacket();
         responsePacket.setCompressionAlgorithm(PacketCompressionAlgorithm.ZLIB);
         responsePacket.setCompressionThreshold(512);
         this.session.sendUpstreamPacketImmediately(responsePacket);
         this.session.getUpstream().getSession().getPeer().setCompression(this.compressionStrategy);
         this.networkSettingsRequested = true;
         return PacketSignal.HANDLED;
      }
   }

   @Override
   public PacketSignal handle(LoginPacket loginPacket) {
      if (this.geyser.isShuttingDown() || this.geyser.isReloading()) {
         this.session.disconnect(GeyserLocale.getLocaleStringLog("geyser.core.shutdown.kick.message"));
         return PacketSignal.HANDLED;
      } else if (!this.networkSettingsRequested) {
         this.session.disconnect(GeyserLocale.getLocaleStringLog("geyser.network.outdated.client", GameProtocol.getAllSupportedBedrockVersions()));
         return PacketSignal.HANDLED;
      } else if (this.receivedLoginPacket) {
         this.session.disconnect("Received duplicate login packet!");
         this.session.forciblyCloseUpstream();
         return PacketSignal.HANDLED;
      } else {
         this.receivedLoginPacket = true;
         LoginEncryptionUtils.encryptPlayerConnection(this.session, loginPacket);
         Gate.login(this.session);
         if (this.session.isClosed()) {
            this.session.forciblyCloseUpstream();
            return PacketSignal.HANDLED;
         } else if (!this.geyser.getSessionManager().isXuidAlreadyPending(this.session.xuid())
            && this.geyser.getSessionManager().sessionByXuid(this.session.xuid()) == null) {
            this.session.setBlockMappings(BlockRegistries.BLOCKS.forVersion(loginPacket.getProtocolVersion()));
            this.session.setItemMappings(Registries.ITEMS.forVersion(loginPacket.getProtocolVersion()));
            this.geyser.getSessionManager().addPendingSession(this.session);
            this.geyser.eventBus().fire(new SessionInitializeEvent(this.session));
            PlayStatusPacket playStatus = new PlayStatusPacket();
            playStatus.setStatus(Status.LOGIN_SUCCESS);
            this.session.sendUpstreamPacket(playStatus);
            this.resourcePackLoadEvent = new SessionLoadResourcePacksEventImpl(this.session);
            this.geyser.eventBus().fireEventElseKick(this.resourcePackLoadEvent, this.session);
            if (this.session.isClosed()) {
               return PacketSignal.HANDLED;
            } else {
               this.session.integratedPackActive(this.resourcePackLoadEvent.isIntegratedPackActive());
               ResourcePacksInfoPacket resourcePacksInfo = new ResourcePacksInfoPacket();
               resourcePacksInfo.getResourcePackInfos().addAll(this.resourcePackLoadEvent.infoPacketEntries());
               resourcePacksInfo.setVibrantVisualsForceDisabled(!this.session.isAllowVibrantVisuals());
               resourcePacksInfo.setForcedToAccept(
                  GeyserImpl.getInstance().config().gameplay().forceResourcePacks() || this.resourcePackLoadEvent.isIntegratedPackActive()
               );
               resourcePacksInfo.setWorldTemplateId(new UUID(0L, 0L));
               resourcePacksInfo.setWorldTemplateVersion("");
               this.session.sendUpstreamPacket(resourcePacksInfo);
               GeyserLocale.loadGeyserLocale(this.session.locale());
               return PacketSignal.HANDLED;
            }
         } else {
            this.session.disconnect(GeyserLocale.getLocaleStringLog("geyser.auth.already_loggedin", this.session.bedrockUsername()));
            return PacketSignal.HANDLED;
         }
      }
   }

   @Override
   public PacketSignal handle(ResourcePackClientResponsePacket packet) {
      if (this.session.getUpstream().isClosed() || this.session.isClosed()) {
         return PacketSignal.HANDLED;
      } else if (this.finishedResourcePackSending) {
         this.session.disconnect("Illegal duplicate resource pack response packet received!");
         return PacketSignal.HANDLED;
      } else {
         switch (packet.getStatus()) {
            case COMPLETED:
               this.finishedResourcePackSending = true;
               if (this.geyser.config().java().authType() != AuthType.ONLINE) {
                  this.session.authenticate(this.session.getAuthData().name());
               } else if (!this.couldLoginUserByName(this.session.getAuthData().name())) {
                  this.session.connect();
               }

               this.geyser
                  .getLogger()
                  .info(
                     GeyserLocale.getLocaleStringLog("geyser.network.connect", this.session.getAuthData().name() + " (" + this.session.protocolVersion() + ")")
                  );
               break;
            case SEND_PACKS:
               if (!packet.getPackIds().isEmpty()) {
                  this.packsToSend.addAll(packet.getPackIds());
                  this.sendPackDataInfo(this.packsToSend.pop());
                  return PacketSignal.HANDLED;
               }
               break;
            case HAVE_ALL_PACKS:
               ResourcePackStackPacket stackPacket = new ResourcePackStackPacket();
               stackPacket.setExperimentsPreviouslyToggled(false);
               stackPacket.setForcedToAccept(false);
               stackPacket.setGameVersion(GameProtocol.is26_30orHigher(this.session.protocolVersion()) ? "*" : this.session.getClientData().getGameVersion());
               stackPacket.getResourcePacks().addAll(this.resourcePackLoadEvent.orderedPacks());
               if (this.session.isAllowVibrantVisuals() && !GameProtocol.is1_21_90orHigher(this.session)) {
                  stackPacket.getExperiments().add(new ExperimentData("experimental_graphics", true));
               }

               if (GameProtocol.is1_21_80(this.session)) {
                  stackPacket.getExperiments().add(new ExperimentData("y_2025_drop_2", true));
                  stackPacket.getExperiments().add(new ExperimentData("locator_bar", true));
               }

               if (GameProtocol.is1_21_100(this.session)) {
                  stackPacket.getExperiments().add(new ExperimentData("y_2025_drop_3", true));
               }

               this.session.sendUpstreamPacket(stackPacket);
               break;
            case REFUSED:
               this.session.disconnect("disconnectionScreen.resourcePack");
               break;
            default:
               GeyserImpl.getInstance().getLogger().debug("received unknown status packet: " + packet);
               this.session.disconnect("disconnectionScreen.resourcePack");
         }

         return PacketSignal.HANDLED;
      }
   }

   @Override
   public PacketSignal handle(ModalFormResponsePacket packet) {
      if (!this.session.getUpstream().isClosed() && !this.session.isClosed()) {
         this.session.executeInEventLoop(() -> this.session.getFormCache().handleResponse(packet));
         return PacketSignal.HANDLED;
      } else {
         return PacketSignal.HANDLED;
      }
   }

   private boolean couldLoginUserByName(String bedrockUsername) {
      if (this.geyser.config().savedUserLogins().contains(bedrockUsername)) {
         String authChain = this.geyser.authChainFor(bedrockUsername);
         if (authChain != null) {
            this.geyser.getLogger().info(GeyserLocale.getLocaleStringLog("geyser.auth.stored_credentials", this.session.getAuthData().name()));
            this.session.authenticateWithAuthChain(authChain);
            return true;
         }
      }

      PendingMicrosoftAuthentication.AuthenticationTask task = this.geyser.getPendingMicrosoftAuthentication().getTask(this.session.getAuthData().xuid());
      return task == null ? false : task.getAuthentication().isDone() && this.session.onMicrosoftLoginComplete(task);
   }

   @Override
   public PacketSignal handle(PlayerAuthInputPacket packet) {
      if (!this.session.isClosed() && this.session.isLoggingIn() && !packet.getMotion().equals(Vector2f.ZERO)) {
         SetTitlePacket titlePacket = new SetTitlePacket();
         titlePacket.setType(Type.ACTIONBAR);
         titlePacket.setText(GeyserLocale.getPlayerLocaleString("geyser.auth.login.wait", this.session.locale()));
         titlePacket.setXuid("");
         titlePacket.setPlatformOnlineId("");
         this.session.sendUpstreamPacket(titlePacket);
      }

      return this.translateAndDefault(packet);
   }

   @Override
   public PacketSignal handle(ResourcePackChunkRequestPacket packet) {
      if (!this.session.getUpstream().isClosed() && !this.session.isClosed()) {
         this.chunkRequestQueue.add(packet);
         if (!this.currentlySendingChunks) {
            this.currentlySendingChunks = true;
            this.processNextChunk();
         }

         return PacketSignal.HANDLED;
      } else {
         return PacketSignal.HANDLED;
      }
   }

   public void processNextChunk() {
      ResourcePackChunkRequestPacket packet = this.chunkRequestQueue.poll();
      if (packet != null && !this.session.isClosed()) {
         ResourcePackHolder holder = this.resourcePackLoadEvent.getPacks().get(packet.getPackId());
         if (holder == null) {
            GeyserImpl.getInstance()
               .getLogger()
               .debug("Client %s tried to request pack id %s not sent to it!", this.session.bedrockUsername(), packet.getPackId());
            this.chunkRequestQueue.clear();
            this.session.disconnect("disconnectionScreen.resourcePack");
         } else {
            PackCodec codec = holder.codec();
            if (codec instanceof GeyserUrlPackCodec urlPackCodec) {
               ResourcePackLoader.testRemotePack(this.session, urlPackCodec, holder);
               if (!this.resourcePackLoadEvent.value(holder.uuid(), ResourcePackOption.Type.FALLBACK, true)) {
                  this.session.disconnect("Unable to provide downloaded resource pack. Contact an administrator!");
                  this.chunkRequestQueue.clear();
                  return;
               }
            } else if (this.finishedResourcePackSending) {
               GeyserImpl.getInstance().getLogger().warning("Received resource pack chunk packet after stage completed! " + packet);
               this.session.disconnect("Duplicate resource pack packet received!");
               this.chunkRequestQueue.clear();
               return;
            }

            ResourcePackChunkDataPacket data = new ResourcePackChunkDataPacket();
            data.setChunkIndex(packet.getChunkIndex());
            data.setProgress((long)packet.getChunkIndex() * 262144L);
            data.setPackVersion(packet.getPackVersion());
            data.setPackId(packet.getPackId());
            int offset = packet.getChunkIndex() * 262144;
            long remainingSize = codec.size() - (long)offset;
            byte[] packData = new byte[(int)MathUtils.constrain((double)remainingSize, 0.0, 262144.0)];

            try (SeekableByteChannel channel = codec.serialize()) {
               channel.position((long)offset);
               channel.read(ByteBuffer.wrap(packData, 0, packData.length));
            } catch (IOException var14) {
               this.session.disconnect("disconnectionScreen.resourcePack");
               var14.printStackTrace();
            }

            data.setData(Unpooled.wrappedBuffer(packData));
            this.session.sendUpstreamPacketImmediately(data);
            this.session.scheduleInEventLoop(this::processNextChunk, 200L, TimeUnit.MILLISECONDS);
            if (remainingSize <= 262144L && !this.packsToSend.isEmpty()) {
               this.sendPackDataInfo(this.packsToSend.pop());
            }
         }
      } else {
         this.currentlySendingChunks = false;
      }
   }

   private void sendPackDataInfo(String id) {
      ResourcePackDataInfoPacket data = new ResourcePackDataInfoPacket();
      String[] packID = id.split("_");
      if (packID.length < 2) {
         GeyserImpl.getInstance()
            .getLogger()
            .debug("Client %s tried to request invalid pack id %s!", this.session.bedrockUsername(), Arrays.toString((Object[])packID));
         this.session.disconnect("disconnectionScreen.resourcePack");
      } else {
         UUID packId;
         try {
            packId = UUID.fromString(packID[0]);
         } catch (IllegalArgumentException var10) {
            GeyserImpl.getInstance().getLogger().debug("Client %s tried to request pack with an invalid id %s)", this.session.bedrockUsername(), id);
            this.session.disconnect("disconnectionScreen.resourcePack");
            return;
         }

         ResourcePackHolder holder = this.resourcePackLoadEvent.getPacks().get(packId);
         if (holder == null) {
            GeyserImpl.getInstance().getLogger().debug("Client %s tried to request pack id %s not sent to it!", this.session.bedrockUsername(), id);
            this.session.disconnect("disconnectionScreen.resourcePack");
         } else {
            ResourcePack pack = holder.pack();
            PackCodec codec = pack.codec();
            ResourcePackManifest.Header header = pack.manifest().header();
            data.setPackId(header.uuid());
            int chunkCount = (int)Math.ceil((double)codec.size() / 262144.0);
            data.setChunkCount((long)chunkCount);
            data.setCompressedPackSize(codec.size());
            data.setMaxChunkSize(262144L);
            data.setHash(codec.sha256());
            data.setPackVersion(packID[1]);
            data.setPremium(false);
            data.setType(ResourcePackType.RESOURCES);
            this.session.sendUpstreamPacket(data);
         }
      }
   }
}
