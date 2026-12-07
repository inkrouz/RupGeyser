package org.geysermc.geyser.api.entity.data;

import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.api.entity.data.types.Hitbox;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.ApiStatus.Internal;

@Experimental
public final class GeyserEntityDataTypes {
   @Experimental
   public static final GeyserEntityDataType<Byte> COLOR = GeyserEntityDataType.create(Identifier.of("color"), Byte.class);
   @Experimental
   public static final GeyserEntityDataType<Integer> VARIANT = GeyserEntityDataType.create(Identifier.of("variant"), Integer.class);
   @Experimental
   public static final GeyserEntityDataType<Float> WIDTH = GeyserEntityDataType.create(Identifier.of("geysermc", "width"), Float.class);
   @Experimental
   public static final GeyserEntityDataType<Float> HEIGHT = GeyserEntityDataType.create(Identifier.of("geysermc", "height"), Float.class);
   @Experimental
   public static final GeyserEntityDataType<Float> VERTICAL_OFFSET = GeyserEntityDataType.create(Identifier.of("geysermc", "vertical_offset"), Float.class);
   @Experimental
   public static final GeyserEntityDataType<Float> SCALE = GeyserEntityDataType.create(Identifier.of("scale"), Float.class);
   @Experimental
   public static final GeyserListEntityDataType<Hitbox> HITBOXES = GeyserListEntityDataType.createList(Identifier.of("custom_hit_test"), Hitbox.class);
   @Experimental
   public static final GeyserEntityDataType<Vector3f> SEAT_OFFSET = GeyserEntityDataType.create(Identifier.of("geysermc", "seat_offset"), Vector3f.class);
   @Experimental
   public static final GeyserEntityDataType<Boolean> ROTATION_LOCKED_TO_VEHICLE = GeyserEntityDataType.create(
      Identifier.of("rotation_locked_to_vehicle"), Boolean.class
   );
   @Experimental
   public static final GeyserEntityDataType<Float> SEAT_LOCK_RIDER_ROTATION_DEGREES = GeyserEntityDataType.create(
      Identifier.of("seat_lock_rider_rotation_degrees"), Float.class
   );
   @Experimental
   public static final GeyserEntityDataType<Boolean> SEAT_HAS_ROTATION = GeyserEntityDataType.create(
      Identifier.of("geysermc", "seat_has_rotation"), Boolean.class
   );
   @Experimental
   public static final GeyserEntityDataType<Float> ROTATE_RIDER_DEGREES = GeyserEntityDataType.create(Identifier.of("rotate_rider_by"), Float.class);

   @Internal
   private GeyserEntityDataTypes() {
   }
}
