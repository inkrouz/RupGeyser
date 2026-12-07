package org.geysermc.geyser;

public class BuildData {
   public static final String GIT_VERSION = "git-master-916f0fb";
   public static final String VERSION = "2.11.3-SNAPSHOT (git-master-916f0fb)";
   public static final String BUILD_NUMBER = "-1";
   public static final String BRANCH = "master";
   public static final String COMMIT = "916f0fb873d2e2624dbb7934b47ec6d41cfdace9";
   public static final String REPOSITORY = "";
   private static final String DEV = "true";

   public static boolean isDevBuild() {
      return Boolean.parseBoolean("true");
   }
}
