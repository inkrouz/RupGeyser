package org.geysermc.geyser.platform.spigot.shaded.me.lucko.commodore.file;

public interface TokenStream {
   boolean hasNext();

   Token next();

   Token peek();

   ParseException createException(String var1);

   ParseException createException(Throwable var1);

   ParseException createException(String var1, Throwable var2);
}
