package org.geysermc.geyser.session.auth;

import java.util.UUID;

public record AuthData(String name, UUID uuid, String xuid, long issuedAt, String playFabId) {
}
