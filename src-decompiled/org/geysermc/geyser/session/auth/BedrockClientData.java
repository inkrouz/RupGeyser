package org.geysermc.geyser.session.auth;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.Generated;
import org.geysermc.floodgate.util.DeviceOs;
import org.geysermc.floodgate.util.InputMode;
import org.geysermc.floodgate.util.UiProfile;
import org.jspecify.annotations.Nullable;

public final class BedrockClientData {
   @SerializedName("GameVersion")
   private String gameVersion;
   @SerializedName("ServerAddress")
   private String serverAddress;
   @SerializedName("ThirdPartyName")
   private String username;
   @SerializedName("LanguageCode")
   private String languageCode;
   @SerializedName("SkinId")
   private String skinId;
   @SerializedName("SkinData")
   @JsonAdapter(BedrockClientData.StringToByteDeserializer.class)
   private byte[] skinData;
   @SerializedName("SkinImageHeight")
   private int skinImageHeight;
   @SerializedName("SkinImageWidth")
   private int skinImageWidth;
   @SerializedName("CapeId")
   private String capeId;
   @SerializedName("CapeData")
   @JsonAdapter(BedrockClientData.StringToByteDeserializer.class)
   private byte[] capeData;
   @SerializedName("CapeImageHeight")
   private int capeImageHeight;
   @SerializedName("CapeImageWidth")
   private int capeImageWidth;
   @SerializedName("CapeOnClassicSkin")
   private boolean capeOnClassicSkin;
   @SerializedName("SkinResourcePatch")
   @JsonAdapter(BedrockClientData.StringToByteDeserializer.class)
   private byte[] geometryName;
   @SerializedName("SkinGeometryData")
   @JsonAdapter(BedrockClientData.StringToByteDeserializer.class)
   private byte[] geometryData;
   @SerializedName("PersonaSkin")
   private boolean personaSkin;
   @SerializedName("PremiumSkin")
   private boolean premiumSkin;
   @SerializedName("ProfileHash")
   private String profileHash;
   @SerializedName("DeviceId")
   private String deviceId;
   @SerializedName("DeviceModel")
   private String deviceModel;
   @SerializedName("DeviceOS")
   @JsonAdapter(BedrockClientData.IntToEnumTypeFactory.class)
   private DeviceOs deviceOs;
   @SerializedName("UIProfile")
   @JsonAdapter(BedrockClientData.IntToEnumTypeFactory.class)
   private UiProfile uiProfile;
   @SerializedName("GuiScale")
   private int guiScale;
   @SerializedName("CurrentInputMode")
   @JsonAdapter(BedrockClientData.IntToEnumTypeFactory.class)
   private InputMode currentInputMode;
   @SerializedName("DefaultInputMode")
   @JsonAdapter(BedrockClientData.IntToEnumTypeFactory.class)
   private InputMode defaultInputMode;
   @SerializedName("PlatformOnlineId")
   private String platformOnlineId;
   @SerializedName("PlatformOfflineId")
   private String platformOfflineId;
   @SerializedName("SelfSignedId")
   @Nullable
   private String selfSignedId;
   @SerializedName("ClientRandomId")
   private long clientRandomId;
   @SerializedName("ArmSize")
   private String armSize;
   @SerializedName("SkinAnimationData")
   private String skinAnimationData;
   @SerializedName("SkinColor")
   private String skinColor;
   @SerializedName("ThirdPartyNameOnly")
   private boolean thirdPartyNameOnly;
   @SerializedName("Waterdog_IP")
   private String waterdogIp;
   @SerializedName("Waterdog_XUID")
   private String waterdogXuid;
   @SerializedName("PartyId")
   private String partyId;
   @SerializedName("IsPartyLeader")
   private boolean isPartyLeader;
   private transient String originalString = null;

   public DeviceOs getDeviceOs() {
      return this.deviceOs != null ? this.deviceOs : DeviceOs.UNKNOWN;
   }

   public InputMode getCurrentInputMode() {
      return this.currentInputMode != null ? this.currentInputMode : InputMode.UNKNOWN;
   }

   public InputMode getDefaultInputMode() {
      return this.defaultInputMode != null ? this.defaultInputMode : InputMode.UNKNOWN;
   }

   public UiProfile getUiProfile() {
      return this.uiProfile != null ? this.uiProfile : UiProfile.CLASSIC;
   }

   @Generated
   public String getGameVersion() {
      return this.gameVersion;
   }

   @Generated
   public String getServerAddress() {
      return this.serverAddress;
   }

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   public String getLanguageCode() {
      return this.languageCode;
   }

   @Generated
   public String getSkinId() {
      return this.skinId;
   }

   @Generated
   public byte[] getSkinData() {
      return this.skinData;
   }

   @Generated
   public int getSkinImageHeight() {
      return this.skinImageHeight;
   }

   @Generated
   public int getSkinImageWidth() {
      return this.skinImageWidth;
   }

   @Generated
   public String getCapeId() {
      return this.capeId;
   }

   @Generated
   public byte[] getCapeData() {
      return this.capeData;
   }

   @Generated
   public int getCapeImageHeight() {
      return this.capeImageHeight;
   }

   @Generated
   public int getCapeImageWidth() {
      return this.capeImageWidth;
   }

   @Generated
   public boolean isCapeOnClassicSkin() {
      return this.capeOnClassicSkin;
   }

   @Generated
   public byte[] getGeometryName() {
      return this.geometryName;
   }

   @Generated
   public byte[] getGeometryData() {
      return this.geometryData;
   }

   @Generated
   public boolean isPersonaSkin() {
      return this.personaSkin;
   }

   @Generated
   public boolean isPremiumSkin() {
      return this.premiumSkin;
   }

   @Generated
   public String getProfileHash() {
      return this.profileHash;
   }

   @Generated
   public String getDeviceId() {
      return this.deviceId;
   }

   @Generated
   public String getDeviceModel() {
      return this.deviceModel;
   }

   @Generated
   public int getGuiScale() {
      return this.guiScale;
   }

   @Generated
   public String getPlatformOnlineId() {
      return this.platformOnlineId;
   }

   @Generated
   public String getPlatformOfflineId() {
      return this.platformOfflineId;
   }

   @Generated
   @Nullable
   public String getSelfSignedId() {
      return this.selfSignedId;
   }

   @Generated
   public long getClientRandomId() {
      return this.clientRandomId;
   }

   @Generated
   public String getArmSize() {
      return this.armSize;
   }

   @Generated
   public String getSkinAnimationData() {
      return this.skinAnimationData;
   }

   @Generated
   public String getSkinColor() {
      return this.skinColor;
   }

   @Generated
   public boolean isThirdPartyNameOnly() {
      return this.thirdPartyNameOnly;
   }

   @Generated
   public String getWaterdogIp() {
      return this.waterdogIp;
   }

   @Generated
   public String getWaterdogXuid() {
      return this.waterdogXuid;
   }

   @Generated
   public String getPartyId() {
      return this.partyId;
   }

   @Generated
   public boolean isPartyLeader() {
      return this.isPartyLeader;
   }

   @Generated
   public String getOriginalString() {
      return this.originalString;
   }

   @Generated
   public void setOriginalString(final String originalString) {
      this.originalString = originalString;
   }

   private static final class IntToEnumTypeFactory implements TypeAdapterFactory {
      public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
         Class<T> rawType = type.getRawType();
         if (!rawType.isEnum()) {
            return null;
         } else {
            final T[] constants = rawType.getEnumConstants();
            return new TypeAdapter<T>() {
               public void write(JsonWriter out, T value) {
               }

               public T read(JsonReader in) throws IOException {
                  int ordinal = in.nextInt();
                  return ordinal >= 0 && ordinal < constants.length ? constants[ordinal] : null;
               }
            };
         }
      }
   }

   private static final class StringToByteDeserializer implements JsonDeserializer<byte[]> {
      public byte[] deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         return Base64.getDecoder().decode(json.getAsString().getBytes(StandardCharsets.UTF_8));
      }
   }
}
