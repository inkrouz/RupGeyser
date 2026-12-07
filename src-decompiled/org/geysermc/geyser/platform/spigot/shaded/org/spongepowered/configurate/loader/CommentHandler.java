package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader;

import com.google.errorprone.annotations.Immutable;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.stream.Stream;
import org.checkerframework.checker.nullness.qual.Nullable;

@Immutable
public interface CommentHandler {
   @Nullable
   String extractHeader(BufferedReader reader) throws IOException;

   Stream<String> toComment(Stream<String> lines);
}
