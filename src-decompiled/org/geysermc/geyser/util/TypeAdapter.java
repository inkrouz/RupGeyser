package org.geysermc.geyser.util;

import java.util.function.Function;

public record TypeAdapter<T>(Class<T> type, Function<Object, T> parser) {
   public static final TypeAdapter<Boolean> BOOLEAN = new TypeAdapter<>(
      Boolean.class, object -> object instanceof Boolean ? (Boolean)object : Boolean.parseBoolean(object.toString())
   );
   public static final TypeAdapter<Integer> INTEGER = new TypeAdapter<>(
      Integer.class, object -> object instanceof Integer ? (Integer)object : Integer.parseInt(object.toString())
   );
}
