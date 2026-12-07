package org.geysermc.geyser.platform.spigot.shaded.me.lucko.commodore.file;

import com.mojang.brigadier.arguments.ArgumentType;

public interface ArgumentTypeParser {
   boolean canParse(String var1, String var2);

   ArgumentType<?> parse(String var1, String var2, TokenStream var3) throws ParseException;
}
