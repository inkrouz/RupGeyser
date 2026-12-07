package org.geysermc.geyser;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class GeyserMain {
   public void displayMessage() {
      String message = this.createMessage();
      if (System.console() == null && !this.isHeadless()) {
         JOptionPane.showMessageDialog(null, message, "GeyserMC Plugin: " + this.getPluginType(), 0);
      }

      this.printMessage(message);
   }

   private String createMessage() {
      StringBuilder message = new StringBuilder();
      InputStream helpStream = GeyserMain.class.getClassLoader().getResourceAsStream("languages/run-help/" + Locale.getDefault().toString() + ".txt");
      if (helpStream == null) {
         helpStream = GeyserMain.class.getClassLoader().getResourceAsStream("languages/run-help/en_US.txt");
      }

      Scanner help = new Scanner(Objects.requireNonNull(helpStream), StandardCharsets.UTF_8).useDelimiter("\\Z");

      while (help.hasNext()) {
         String line = help.next();
         line = line.replace("${plugin_type}", this.getPluginType());
         line = line.replace("${plugin_folder}", this.getPluginFolder());
         message.append(line).append("\n");
      }

      return message.toString();
   }

   private boolean isHeadless() {
      try {
         Class<?> graphicsEnvironment = Class.forName("java.awt.GraphicsEnvironment");
         Method isHeadless = graphicsEnvironment.getDeclaredMethod("isHeadless");
         return (Boolean)isHeadless.invoke(null);
      } catch (Exception var3) {
         return true;
      }
   }

   private void printMessage(String message) {
      System.out.print(message);
   }

   public String getPluginType() {
      return "unknown";
   }

   public String getPluginFolder() {
      return "unknown";
   }
}
