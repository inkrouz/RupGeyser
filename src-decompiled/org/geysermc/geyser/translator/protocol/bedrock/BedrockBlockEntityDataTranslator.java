package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.packet.BlockEntityDataPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.geyser.util.SignUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSetJigsawBlockPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundSignUpdatePacket;

@Translator(
   packet = BlockEntityDataPacket.class
)
public class BedrockBlockEntityDataTranslator extends PacketTranslator<BlockEntityDataPacket> {
   public void translate(GeyserSession session, BlockEntityDataPacket packet) {
      NbtMap tag = packet.getData();
      String id = tag.getString("id");
      if (id.endsWith("Sign")) {
         int widthMax = SignUtils.getSignWidthMax(id.startsWith("Hanging"));
         String text = MessageTranslator.convertIncomingToPlainText(
            tag.getCompound(session.getWorldCache().isEditingSignOnFront() ? "FrontText" : "BackText").getString("Text")
         );
         StringBuilder newMessage = new StringBuilder();
         String[] lines = new String[]{"", "", "", ""};
         int iterator = 0;
         int widthCount = 0;

         for (char character : text.toCharArray()) {
            widthCount += SignUtils.getCharacterWidth(character);
            if (character != '\n' && widthCount <= widthMax) {
               newMessage.append(character);
            } else {
               boolean wentOverMax = widthCount > widthMax && character != '\n';
               widthCount = 0;
               String word = null;
               if (wentOverMax && iterator < lines.length - 1) {
                  int index = newMessage.lastIndexOf(" ");
                  if (index != -1) {
                     word = newMessage.substring(index + 1);
                     newMessage.delete(index, newMessage.length());
                  }
               }

               lines[iterator] = newMessage.toString();
               if (++iterator > lines.length - 1) {
                  break;
               }

               newMessage = new StringBuilder();
               if (wentOverMax) {
                  if (word != null) {
                     newMessage.append(word);

                     for (char wordCharacter : word.toCharArray()) {
                        widthCount += SignUtils.getCharacterWidth(wordCharacter);
                     }
                  }

                  newMessage.append(character);
                  widthCount += SignUtils.getCharacterWidth(character);
               }
            }
         }

         if (iterator < lines.length) {
            lines[iterator] = newMessage.toString();
         }

         Vector3i pos = Vector3i.from(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
         ServerboundSignUpdatePacket signUpdatePacket = new ServerboundSignUpdatePacket(pos, lines, session.getWorldCache().isEditingSignOnFront());
         session.sendDownstreamGamePacket(signUpdatePacket);
      } else if (id.equals("JigsawBlock")) {
         Vector3i pos = Vector3i.from(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
         String name = tag.getString("name");
         String target = tag.getString("target");
         String pool = tag.getString("target_pool");
         String finalState = tag.getString("final_state");
         String joint = tag.getString("joint");
         ServerboundSetJigsawBlockPacket jigsawPacket = new ServerboundSetJigsawBlockPacket(
            pos, MinecraftKey.key(name), MinecraftKey.key(target), MinecraftKey.key(pool), finalState, joint, 0, 0
         );
         session.sendDownstreamGamePacket(jigsawPacket);
      }
   }
}
