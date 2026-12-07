package org.geysermc.geyser.api.extension;

public interface ExtensionLogger {
   String prefix();

   void severe(String message);

   void severe(String message, Throwable error);

   void error(String message);

   void error(String message, Throwable error);

   void warning(String message);

   void info(String message);

   void debug(String message);

   boolean isDebug();
}
