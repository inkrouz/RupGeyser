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

package org.geysermc.geyser.util;

import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.geysermc.geyser.session.GeyserSession;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/**
 * Открывает большой сундук через невидимую сущность вместо фейк-блока.
 * Включается, если название окна с Java-сервера начинается с {@link #MARKER}
 * (три невидимых символа: U+200B U+200C U+200B). Остальные окна работают как раньше.
 * Размер окна задаёт ресурспак InventoryUI по префиксу в имени сущности.
 */
public final class InventoryEntityHolder {
    public static final String MARKER = "\u200B\u200C\u200B";
    public static final String ENTITY_ID = "inventoryui:inventoryui";

    private InventoryEntityHolder() {}

    /**
     * Позиция-«пустышка» для окон на сущности. Клиент ищет контейнер по позиции блока, поэтому если отдать ему
     * позицию игрока, окно может склеиться с настоящим сундуком/шалкером/бочкой рядом. Берём позицию далеко
     * под миром, где блока с инвентарём быть не может: окно привязано только к сущности.
     */
    public static org.cloudburstmc.math.vector.Vector3i isolatedPosition(GeyserSession session) {
        org.cloudburstmc.math.vector.Vector3i p = session.getPlayerEntity().position().toInt();
        if (!org.geysermc.geyser.rupgeyser.RupGeyserSettings.get().isolateInventoryEntity()) {
            return p;
        }
        return org.cloudburstmc.math.vector.Vector3i.from(p.getX(), -512, p.getZ());
    }

    public static boolean isMarked(String title) {
        // перед маркером могут стоять коды цвета (§r и т.п.)
        return title != null && title.replaceAll("§.", "").startsWith(MARKER);
    }

    /** Убирает невидимые символы: Bedrock рисует их квадратиками «ZWSP»/«ZWNJ». */
    public static String stripMarker(String title) {
        return title == null ? null : title.replaceAll("[\\u200B-\\u200D\\u2060\\uFEFF]", "");
    }

    /**
     * Название для клиента. Маркер остаётся только у сундуков, открываемых на сущности
     * (там он снимается перед отправкой), у всех остальных окон невидимых символов нет.
     */
    public static String windowTitle(String title, boolean chest) {
        String clean = stripMarker(title);
        return chest && isMarked(title) ? MARKER + clean : clean;
    }

    /** Отправляет сущность, привязывает к игроку и возвращает её id. */
    public static long spawn(GeyserSession session, String markedTitle, int slots) {
        long eid = session.getEntityCache().nextEntityId();
        int rows = Math.min(6, (slots + 8) / 9);
        String title = stripMarker(markedTitle);

        EnumMap<EntityFlag, Boolean> flags = new EnumMap<>(EntityFlag.class);
        flags.put(EntityFlag.INVISIBLE, true);

        AddEntityPacket add = new AddEntityPacket();
        add.setIdentifier(ENTITY_ID);
        add.setRuntimeEntityId(eid);
        add.setUniqueEntityId(eid);
        add.setPosition(session.getPlayerEntity().position());
        add.setMotion(Vector3f.ZERO);
        add.setRotation(Vector2f.ZERO);
        add.setHeadRotation(0f);
        add.setBodyRotation(0f);
        add.getMetadata().putFlags(flags);
        add.getMetadata().put(EntityDataTypes.NAME, "§" + rows + "§0§r§r§r§r§r§r§r§r§r" + title);
        add.getMetadata().put(EntityDataTypes.WIDTH, 0f);
        add.getMetadata().put(EntityDataTypes.HEIGHT, 0f);
        add.getMetadata().put(EntityDataTypes.CONTAINER_TYPE, (byte) 0);
        add.getMetadata().put(EntityDataTypes.CONTAINER_SIZE, slots);
        session.sendUpstreamPacket(add);

        SetEntityLinkPacket link = new SetEntityLinkPacket();
        link.setEntityLink(new EntityLinkData(session.getPlayerEntity().geyserId(), eid, EntityLinkData.Type.RIDER, true, true, 0f));
        session.sendUpstreamPacket(link);
        return eid;
    }

    public static void remove(GeyserSession session, long eid) {
        SetEntityLinkPacket link = new SetEntityLinkPacket();
        link.setEntityLink(new EntityLinkData(session.getPlayerEntity().geyserId(), eid, EntityLinkData.Type.REMOVE, true, true, 0f));
        session.sendUpstreamPacket(link);

        RemoveEntityPacket rm = new RemoveEntityPacket();
        rm.setUniqueEntityId(eid);
        session.sendUpstreamPacket(rm);
    }

    /** Добавляет inventoryui:inventoryui в список сущностей, который получает клиент. */
    public static NbtMap withIdentifier(NbtMap identifiers) {
        List<NbtMap> idlist = new ArrayList<>(identifiers.getList("idlist", NbtType.COMPOUND));
        for (NbtMap e : idlist) {
            if (ENTITY_ID.equals(e.getString("id"))) return identifiers;
        }
        int rid = 100000;
        for (NbtMap e : idlist) rid = Math.max(rid, e.getInt("rid") + 1);
        idlist.add(NbtMap.builder()
                .putBoolean("hasSpawnEgg", false)
                .putString("id", ENTITY_ID)
                .putBoolean("summonable", false)
                .putString("bid", "")
                .putInt("rid", rid)
                .putBoolean("experimental", false)
                .build());
        return identifiers.toBuilder().putList("idlist", NbtType.COMPOUND, idlist).build();
    }
}
