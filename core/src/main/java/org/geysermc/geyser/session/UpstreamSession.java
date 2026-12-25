/*
 * Copyright (c) 2019-2022 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.session;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddItemEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.geysermc.geyser.network.bedrock.GeyserBedrockPeer;

import java.net.InetSocketAddress;
import java.util.ArrayDeque;
import java.util.Queue;

@RequiredArgsConstructor
public class UpstreamSession {
    @Getter private final BedrockServerSession session;
    @Getter @Setter
    private boolean initialized = false;
    private Queue<BedrockPacket> postStartGamePackets = new ArrayDeque<>();

    // RupGeyser diag: последние отправленные клиенту пакеты, чтобы видеть, на каком шаге он вылетел
    private final ArrayDeque<String> sentTrace = new ArrayDeque<>();
    private final long createdAt = System.currentTimeMillis();
    private int sentTraceCount;

    // счётчики по типам пакетов и по типам сущностей, которые двигаются (причина лавины MoveEntityDelta)
    private final java.util.Map<String, Integer> typeCounts = new java.util.HashMap<>();
    private final java.util.Map<String, Integer> moveByEntity = new java.util.HashMap<>();
    private long lastReport = System.currentTimeMillis();

    public void countEntityMove(String entityType) {
        synchronized (sentTrace) {
            moveByEntity.merge(entityType, 1, Integer::sum);
        }
    }

    private static String top(java.util.Map<String, Integer> map, int n) {
        return map.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
            .limit(n)
            .map(e -> e.getKey() + "=" + e.getValue())
            .collect(java.util.stream.Collectors.joining(", "));
    }

    public String statsDump() {
        synchronized (sentTrace) {
            return "пакетов всего " + sentTraceCount + "; по типам: " + top(typeCounts, 8)
                + "; движение сущностей по типам: " + top(moveByEntity, 8);
        }
    }

    private void record(BedrockPacket packet) {
        synchronized (sentTrace) {
            typeCounts.merge(packet.getClass().getSimpleName(), 1, Integer::sum);
            long now = System.currentTimeMillis();
            if (now - lastReport >= 3000 && now - createdAt < 60_000L) {
                lastReport = now;
                org.geysermc.geyser.GeyserImpl.getInstance().getLogger().info("[RupGeyser diag] +" + (now - createdAt) + "мс " + statsDump());
            }
            sentTraceCount++;
            if (sentTrace.size() >= 60) {
                sentTrace.removeFirst();
            }
            sentTrace.addLast("#" + sentTraceCount + " +" + (System.currentTimeMillis() - createdAt) + "мс "
                + packet.getClass().getSimpleName());
        }
    }

    public String traceDump() {
        synchronized (sentTrace) {
            return String.join("\n", sentTrace);
        }
    }

    public long ageMillis() {
        return System.currentTimeMillis() - createdAt;
    }

    private final java.util.Set<Class<?>> unsupportedPackets = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * Старые версии клиента (1.21.7x/1.21.8x) не знают часть пакетов Geyser 26.x.
     * Такие пакеты пропускаем, иначе кодек падает с NPE и игрока выкидывает.
     */
    private boolean isSupported(BedrockPacket packet) {
        var codec = session.getCodec();
        if (codec == null || codec.getPacketDefinition(packet.getClass()) != null) {
            return true;
        }
        if (unsupportedPackets.add(packet.getClass())) {
            org.geysermc.geyser.GeyserImpl.getInstance().getLogger().warning(
                "Пакет " + packet.getClass().getSimpleName() + " не поддерживается версией клиента (протокол "
                    + codec.getProtocolVersion() + "), пропускаю");
        }
        return false;
    }

    // типы EntityEvent, которые кодек этого клиента не умеет кодировать (например SHAKE_WETNESS_STOP у 1.21.70)
    private final java.util.Set<Object> unsupportedEntityEvents = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private boolean isEntityEventSupported(BedrockPacket packet) {
        if (!(packet instanceof org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket event)) {
            return true;
        }
        var codec = session.getCodec();
        if (codec == null || event.getType() == null) {
            return true;
        }
        if (unsupportedEntityEvents.contains(event.getType())) {
            return false;
        }
        io.netty.buffer.ByteBuf buf = io.netty.buffer.Unpooled.buffer();
        try {
            codec.tryEncode(session.getPeer().getCodecHelper(), buf, event);
            return true;
        } catch (Exception e) {
            unsupportedEntityEvents.add(event.getType());
            org.geysermc.geyser.GeyserImpl.getInstance().getLogger().warning(
                "EntityEvent " + event.getType() + " не поддерживается версией клиента (протокол "
                    + codec.getProtocolVersion() + "), пропускаю");
            return false;
        } finally {
            buf.release();
        }
    }

    // RupGeyser diag: что не отправлять клиентам старше 1.21.90 (файл rupdiag.txt, читается при каждом входе)
    private final java.util.Set<String> diagOff = readDiagFlags();

    private static java.util.Set<String> readDiagFlags() {
        try {
            var file = org.geysermc.geyser.GeyserImpl.getInstance().configDirectory().resolve("rupdiag.txt");
            if (java.nio.file.Files.exists(file)) {
                var flags = new java.util.HashSet<String>();
                for (String line : java.nio.file.Files.readAllLines(file)) {
                    for (String word : line.toLowerCase(java.util.Locale.ROOT).split("[\\s,]+")) {
                        if (!word.isEmpty()) {
                            flags.add(word);
                        }
                    }
                }
                org.geysermc.geyser.GeyserImpl.getInstance().getLogger().info("[RupGeyser diag] rupdiag.txt: " + flags);
                return flags;
            }
        } catch (Exception e) {
            org.geysermc.geyser.GeyserImpl.getInstance().getLogger().warning("[RupGeyser diag] не читается rupdiag.txt: " + e);
        }
        return java.util.Set.of();
    }

    private boolean isDisabledByDiag(BedrockPacket packet) {
        if (diagOff.isEmpty() || session.getCodec() == null || session.getCodec().getProtocolVersion() >= 818) {
            return false;
        }
        String name = packet.getClass().getSimpleName();
        if (packet instanceof org.cloudburstmc.protocol.bedrock.packet.CreativeContentPacket creative
            && diagOff.contains("creative")) {
            creative.getContents().clear();
            creative.getGroups().clear();
            return false;
        }
        return switch (name) {
            case "AddEntityPacket", "AddItemEntityPacket", "MoveEntityDeltaPacket",
                 "MoveEntityAbsolutePacket", "SetEntityMotionPacket" -> diagOff.contains("entities");
            case "CraftingDataPacket" -> diagOff.contains("recipes");
            case "SyncEntityPropertyPacket" -> diagOff.contains("properties");
            case "LevelChunkPacket" -> diagOff.contains("chunks");
            case "SetScorePacket", "SetDisplayObjectivePacket" -> diagOff.contains("scoreboard");
            default -> false;
        };
    }

    // флаги сущностей, которых нет в кодеке данной версии (например RENDER_WHEN_INVISIBLE у 1.21.50); считается один раз на протокол
    private static final java.util.Map<Integer, java.util.Set<EntityFlag>> UNSUPPORTED_FLAGS = new java.util.concurrent.ConcurrentHashMap<>();

    private java.util.Set<EntityFlag> findUnsupportedFlags(BedrockCodec codec) {
        var unsupported = java.util.EnumSet.noneOf(EntityFlag.class);
        io.netty.buffer.ByteBuf buf = io.netty.buffer.Unpooled.buffer();
        try {
            for (EntityFlag flag : EntityFlag.values()) {
                var probe = new SetEntityDataPacket();
                probe.getMetadata().setFlag(flag, true);
                try {
                    codec.tryEncode(session.getPeer().getCodecHelper(), buf.clear(), probe);
                } catch (Exception e) {
                    unsupported.add(flag);
                }
            }
        } finally {
            buf.release();
        }
        return unsupported;
    }

    /**
     * Убирает из метаданных флаги, неизвестные версии клиента, иначе кодек кидает
     * "No id found" и игрока выкидывает. Работает с копией: исходная карта принадлежит сущности.
     */
    private void stripUnsupportedFlags(BedrockPacket packet) {
        EntityDataMap metadata;
        if (packet instanceof AddEntityPacket add) {
            metadata = add.getMetadata();
        } else if (packet instanceof SetEntityDataPacket data) {
            metadata = data.getMetadata();
        } else if (packet instanceof AddPlayerPacket player) {
            metadata = player.getMetadata();
        } else if (packet instanceof AddItemEntityPacket item) {
            metadata = item.getMetadata();
        } else {
            return;
        }
        var codec = session.getCodec();
        var flags = metadata.getFlags();
        if (codec == null || flags == null) {
            return;
        }
        var unsupported = UNSUPPORTED_FLAGS.computeIfAbsent(codec.getProtocolVersion(), v -> findUnsupportedFlags(codec));
        if (!unsupported.isEmpty()) {
            var copy = new java.util.EnumMap<>(flags);
            copy.keySet().removeAll(unsupported);
            metadata.putFlags(copy);
        }
    }

    public void sendPacket(@NonNull BedrockPacket packet) {
        if (!isClosed() && isSupported(packet) && isEntityEventSupported(packet) && !isDisabledByDiag(packet)) {
            stripUnsupportedFlags(packet);
            record(packet);
            session.sendPacket(packet);
        }
    }

    public void sendPacketImmediately(@NonNull BedrockPacket packet) {
        if (!isClosed() && isSupported(packet) && isEntityEventSupported(packet) && !isDisabledByDiag(packet)) {
            stripUnsupportedFlags(packet);
            record(packet);
            session.sendPacketImmediately(packet);
        }
    }

    public void disconnect(String reason) {
        this.session.disconnect(reason);
    }

    /**
     * Queue a packet that must be delayed until after login.
     */
    public void queuePostStartGamePacket(BedrockPacket packet) {
        postStartGamePackets.add(packet);
    }

    public void sendPostStartGamePackets() {
        if (isClosed()) {
            return;
        }

        BedrockPacket packet;
        while ((packet = postStartGamePackets.poll()) != null) {
            if (isSupported(packet) && isEntityEventSupported(packet) && !isDisabledByDiag(packet)) {
                stripUnsupportedFlags(packet);
                record(packet);
                session.sendPacket(packet);
            }
        }
        postStartGamePackets = null;
    }

    public boolean isClosed() {
        return !session.getPeer().isConnected() && !session.getPeer().isConnecting();
    }

    public InetSocketAddress getAddress() {
        // Will always be an InetSocketAddress. See ProxyChannel#remoteAddress
        return (InetSocketAddress) ((GeyserBedrockPeer) session.getPeer()).getRealAddress();
    }

    public void setInetAddress(InetSocketAddress address) {
        ((GeyserBedrockPeer) session.getPeer()).setProxiedAddress(address);
    }

    /**
     * Gets the session's protocol version.
     *
     * @return the session's protocol version.
     */
    public int getProtocolVersion() {
        return this.session.getCodec().getProtocolVersion();
    }

    /**
     * Gets the codec helper for this session.
     *
     * @return the codec helper for this session
     */
    public BedrockCodecHelper getCodecHelper() {
        return this.session.getPeer().getCodecHelper();
    }

    public void forciblyClose() {
        this.session.getPeer().getCodecHelper();
        this.session.getPeer().getChannel().close();
    }
}