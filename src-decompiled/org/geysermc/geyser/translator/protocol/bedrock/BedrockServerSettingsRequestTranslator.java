package org.geysermc.geyser.translator.protocol.bedrock;

import java.util.concurrent.TimeUnit;
import org.cloudburstmc.protocol.bedrock.packet.ServerSettingsRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerSettingsResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.impl.FormDefinitions;
import org.geysermc.cumulus.form.util.FormCodec;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.FormCache;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.SettingsUtils;
import org.geysermc.mcprotocollib.protocol.data.game.setting.Difficulty;

@Translator(
   packet = ServerSettingsRequestPacket.class
)
public class BedrockServerSettingsRequestTranslator extends PacketTranslator<ServerSettingsRequestPacket> {
   private final FormDefinitions formDefinitions = FormDefinitions.instance();

   public void translate(GeyserSession session, ServerSettingsRequestPacket packet) {
      if (session.isLoggedIn()) {
         if (session.getWorldCache().getDifficulty() == Difficulty.PEACEFUL) {
            SetDifficultyPacket setDifficultyPacket = new SetDifficultyPacket();
            setDifficultyPacket.setDifficulty(Difficulty.PEACEFUL.ordinal());
            session.sendUpstreamPacket(setDifficultyPacket);
         }

         FormCache formCache = session.getFormCache();
         formCache.closeForms();
         CustomForm form = SettingsUtils.buildForm(session);
         int formId = formCache.addForm(form);
         String jsonData = this.formDefinitions.<FormCodec<CustomForm, R>, CustomForm>codecFor(form).jsonData(form);
         session.scheduleInEventLoop(() -> {
            ServerSettingsResponsePacket serverSettingsResponsePacket = new ServerSettingsResponsePacket();
            serverSettingsResponsePacket.setFormData(jsonData);
            serverSettingsResponsePacket.setFormId(formId);
            session.sendUpstreamPacket(serverSettingsResponsePacket);
         }, 1L, TimeUnit.SECONDS);
      }
   }
}
