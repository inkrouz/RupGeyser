package org.geysermc.geyser.api.pack.exception;

public class ResourcePackException extends IllegalArgumentException {
   private static final long serialVersionUID = 1L;
   private final ResourcePackException.Cause cause;

   public ResourcePackException(ResourcePackException.Cause cause) {
      super(cause.message());
      this.cause = cause;
   }

   public ResourcePackException(ResourcePackException.Cause cause, String message) {
      super(message);
      this.cause = cause;
   }

   public ResourcePackException.Cause cause() {
      return this.cause;
   }

   public static enum Cause {
      DUPLICATE("A resource pack with this UUID was already registered!"),
      INVALID_PACK("This resource pack is not a valid Bedrock edition resource pack!"),
      INVALID_PACK_OPTION("Attempted to register an invalid resource pack option!"),
      PACK_NOT_FOUND("No resource pack was found!"),
      UNKNOWN_IMPLEMENTATION("Use the resource pack codecs to create resource packs.");

      private final String message;

      public String message() {
         return this.message;
      }

      private Cause(String message) {
         this.message = message;
      }
   }
}
