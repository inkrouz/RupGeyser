package org.geysermc.geyser.session.cache;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundCloseFormPacket;
import org.cloudburstmc.protocol.bedrock.packet.ModalFormRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ModalFormResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.geysermc.cumulus.component.Component;
import org.geysermc.cumulus.component.util.ComponentType;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.cumulus.form.Form;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.form.impl.FormDefinition;
import org.geysermc.cumulus.form.impl.FormDefinitions;
import org.geysermc.cumulus.form.util.FormCodec;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.session.GeyserSession;

public class FormCache {
   private static final Gson GSON_TEMP = new Gson();
   private static final long MAGIC_FORM_IMAGE_HACK_TIMESTAMP = -1234567890L;
   private final FormDefinitions formDefinitions = FormDefinitions.instance();
   private final AtomicInteger formIdCounter = new AtomicInteger(0);
   private final Int2ObjectMap<Form> forms = new Int2ObjectOpenHashMap<>();
   private final GeyserSession session;

   public boolean hasFormOpen() {
      return !this.forms.isEmpty();
   }

   public int addForm(Form form) {
      int formId = this.formIdCounter.getAndIncrement();
      this.forms.put(formId, form);
      return formId;
   }

   public void showForm(Form form) {
      int formId = this.addForm(form);
      if (this.session.getUpstream().isInitialized()) {
         this.sendForm(formId, form);
      }
   }

   private void sendForm(int formId, Form form) {
      String jsonData = this.formDefinitions.<FormCodec<Form, R>, Form>codecFor(form).jsonData(form);
      ModalFormRequestPacket formRequestPacket = new ModalFormRequestPacket();
      formRequestPacket.setFormId(formId);
      formRequestPacket.setFormData(jsonData);
      this.session.sendUpstreamPacket(formRequestPacket);
      if (form instanceof SimpleForm) {
         this.session.scheduleInEventLoop(() -> this.session.sendNetworkLatencyStackPacket(-1234567890L, false, () -> this.session.scheduleInEventLoop(() -> {
                  UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
                  attributesPacket.setRuntimeEntityId(this.session.getPlayerEntity().geyserId());
                  AttributeData attribute = this.session.getPlayerEntity().getAttributes().get(GeyserAttributeType.EXPERIENCE_LEVEL);
                  if (attribute != null) {
                     attributesPacket.setAttributes(Collections.singletonList(attribute));
                  } else {
                     attributesPacket.setAttributes(Collections.singletonList(GeyserAttributeType.EXPERIENCE_LEVEL.getAttribute(0.0F)));
                  }

                  this.session.sendUpstreamPacket(attributesPacket);
               }, 500L, TimeUnit.MILLISECONDS)), 500L, TimeUnit.MILLISECONDS);
      }
   }

   public void resendAllForms() {
      for (Int2ObjectMap.Entry<Form> entry : this.forms.int2ObjectEntrySet()) {
         this.sendForm(entry.getIntKey(), entry.getValue());
      }
   }

   public void handleResponse(ModalFormResponsePacket response) {
      Form form = this.forms.remove(response.getFormId());
      if (form != null) {
         String responseData = response.getFormData();
         if (form instanceof CustomForm customForm && GameProtocol.isTheOneVersionWithBrokenForms(this.session) && response.getCancelReason().isEmpty()) {
            IntList labelIndexes = new IntArrayList();

            for (int i = 0; i < customForm.content().size(); i++) {
               Component component = customForm.content().get(i);
               if (component != null && component.type() == ComponentType.LABEL) {
                  labelIndexes.add(i);
               }
            }

            if (!labelIndexes.isEmpty()) {
               if (responseData.startsWith("null")) {
                  List<Object> newResponse = new ArrayList<>();

                  for (int ix = 0; ix < labelIndexes.size(); ix++) {
                     newResponse.add(null);
                  }

                  responseData = GSON_TEMP.toJson(newResponse);
               } else {
                  JsonArray responseDataArray = (JsonArray)GSON_TEMP.fromJson(responseData, JsonArray.class);
                  List<Object> newResponse = new ArrayList<>();
                  int handledLabelCount = 0;

                  for (int ix = 0; ix < responseDataArray.size() + labelIndexes.size(); ix++) {
                     if (labelIndexes.contains(ix)) {
                        newResponse.add(null);
                        handledLabelCount++;
                     } else {
                        newResponse.add(responseDataArray.get(ix - handledLabelCount));
                     }
                  }

                  responseData = GSON_TEMP.toJson(newResponse);
               }
            }
         }

         try {
            this.formDefinitions.<FormDefinition<Form, I, R>, Form>definitionFor(form).handleFormResponse(form, responseData);
         } catch (Exception var10) {
            GeyserImpl.getInstance().getLogger().error("Error while processing form response!", var10);
         }
      }
   }

   public void closeForms() {
      if (!this.forms.isEmpty()) {
         Int2ObjectMap<Form> copy = new Int2ObjectOpenHashMap<>(this.forms);
         this.forms.clear();
         this.session.sendUpstreamPacket(new ClientboundCloseFormPacket());

         for (Form form : copy.values()) {
            try {
               this.formDefinitions.<FormDefinition<Form, I, R>, Form>definitionFor(form).handleFormResponse(form, "");
            } catch (Exception var5) {
               GeyserImpl.getInstance().getLogger().error("Error while closing form!", var5);
            }
         }
      }
   }

   @Generated
   public FormCache(final GeyserSession session) {
      this.session = session;
   }
}
