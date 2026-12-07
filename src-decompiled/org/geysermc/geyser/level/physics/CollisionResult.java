package org.geysermc.geyser.level.physics;

import org.cloudburstmc.math.vector.Vector3d;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.TriState;

public record CollisionResult(Vector3d correctedMovement, TriState onGround) {
}
