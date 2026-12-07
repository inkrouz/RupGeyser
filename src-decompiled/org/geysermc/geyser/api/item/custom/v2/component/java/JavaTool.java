package org.geysermc.geyser.api.item.custom.v2.component.java;

import java.util.List;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Holders;

public interface JavaTool {
   List<JavaTool.Rule> rules();

   @Positive
   float defaultMiningSpeed();

   boolean canDestroyBlocksInCreative();

   static JavaTool.Builder builder() {
      return GeyserApi.api().provider(JavaTool.Builder.class);
   }

   static JavaTool of(boolean canDestroyBlocksInCreative) {
      return builder().canDestroyBlocksInCreative(canDestroyBlocksInCreative).build();
   }

   public interface Builder extends GenericBuilder<JavaTool> {
      @This
      JavaTool.Builder rule(JavaTool.Rule rule);

      @This
      JavaTool.Builder defaultMiningSpeed(@Positive float defaultMiningSpeed);

      @This
      JavaTool.Builder canDestroyBlocksInCreative(boolean canDestroyBlocksInCreative);

      JavaTool build();
   }

   public interface Rule {
      Holders blocks();

      float speed();

      static JavaTool.Rule.Builder builder() {
         return GeyserApi.api().provider(JavaTool.Rule.Builder.class);
      }

      static JavaTool.Rule of(Holders blocks, @Positive float speed) {
         return builder().blocks(blocks).speed(speed).build();
      }

      public interface Builder extends GenericBuilder<JavaTool.Rule> {
         @This
         JavaTool.Rule.Builder blocks(Holders blocks);

         @This
         JavaTool.Rule.Builder speed(@Positive float speed);

         JavaTool.Rule build();
      }
   }
}
