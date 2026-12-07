package org.geysermc.geyser.network.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.AddBehaviorTreePacket;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddHangingEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddItemEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPaintingPacket;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.AnimateEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.packet.AnvilDamagePacket;
import org.cloudburstmc.protocol.bedrock.packet.AutomationClientConnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.AvailableCommandsPacket;
import org.cloudburstmc.protocol.bedrock.packet.AvailableEntityIdentifiersPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacketHandler;
import org.cloudburstmc.protocol.bedrock.packet.BiomeDefinitionListPacket;
import org.cloudburstmc.protocol.bedrock.packet.BlockEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.BlockEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.BlockPickRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.BookEditPacket;
import org.cloudburstmc.protocol.bedrock.packet.BossEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.CameraInstructionPacket;
import org.cloudburstmc.protocol.bedrock.packet.CameraPacket;
import org.cloudburstmc.protocol.bedrock.packet.CameraPresetsPacket;
import org.cloudburstmc.protocol.bedrock.packet.CameraShakePacket;
import org.cloudburstmc.protocol.bedrock.packet.ChangeDimensionPacket;
import org.cloudburstmc.protocol.bedrock.packet.ChunkRadiusUpdatedPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheBlobStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheMissResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientToServerHandshakePacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundMapItemDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.CodeBuilderPacket;
import org.cloudburstmc.protocol.bedrock.packet.CommandBlockUpdatePacket;
import org.cloudburstmc.protocol.bedrock.packet.CommandOutputPacket;
import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.CompletedUsingItemPacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerSetDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.CorrectPlayerMovePredictionPacket;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.CreativeContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.DebugInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.EducationSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.EmoteListPacket;
import org.cloudburstmc.protocol.bedrock.packet.EmotePacket;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.EntityPickRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.EventPacket;
import org.cloudburstmc.protocol.bedrock.packet.ExplodePacket;
import org.cloudburstmc.protocol.bedrock.packet.FilterTextPacket;
import org.cloudburstmc.protocol.bedrock.packet.GameRulesChangedPacket;
import org.cloudburstmc.protocol.bedrock.packet.GuiDataPickItemPacket;
import org.cloudburstmc.protocol.bedrock.packet.HurtArmorPacket;
import org.cloudburstmc.protocol.bedrock.packet.InteractPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventorySlotPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemComponentPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.LabTablePacket;
import org.cloudburstmc.protocol.bedrock.packet.LecternUpdatePacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventGenericPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEvent1Packet;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEvent2Packet;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.LoginPacket;
import org.cloudburstmc.protocol.bedrock.packet.MapCreateLockedCopyPacket;
import org.cloudburstmc.protocol.bedrock.packet.MapInfoRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobArmorEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.ModalFormRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ModalFormResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.MotionPredictionHintsPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovementPredictionSyncPacket;
import org.cloudburstmc.protocol.bedrock.packet.MultiplayerSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkChunkPublisherUpdatePacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkStackLatencyPacket;
import org.cloudburstmc.protocol.bedrock.packet.NpcRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.OnScreenTextureAnimationPacket;
import org.cloudburstmc.protocol.bedrock.packet.PacketViolationWarningPacket;
import org.cloudburstmc.protocol.bedrock.packet.PartyChangedPacket;
import org.cloudburstmc.protocol.bedrock.packet.PhotoTransferPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerActionPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerArmorDamagePacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerEnchantOptionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerFogPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerHotbarPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerSkinPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerUpdateEntityOverridesPacket;
import org.cloudburstmc.protocol.bedrock.packet.PositionTrackingDBClientRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.PositionTrackingDBServerBroadcastPacket;
import org.cloudburstmc.protocol.bedrock.packet.PurchaseReceiptPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveObjectivePacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestAbilityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestChunkRadiusPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestNetworkSettingsPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestPermissionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackChunkRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackClientResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackDataInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePacksInfoPacket;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;
import org.cloudburstmc.protocol.bedrock.packet.RiderJumpPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerSettingsRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerSettingsResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerToClientHandshakePacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetCommandsEnabledPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDefaultGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDisplayObjectivePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetHealthPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetLastHurtByPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetLocalPlayerAsInitializedPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerInventoryOptionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetScorePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetScoreboardIdentityPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SettingsCommandPacket;
import org.cloudburstmc.protocol.bedrock.packet.ShowCreditsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ShowProfilePacket;
import org.cloudburstmc.protocol.bedrock.packet.ShowStoreOfferPacket;
import org.cloudburstmc.protocol.bedrock.packet.SimpleEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.SpawnExperienceOrbPacket;
import org.cloudburstmc.protocol.bedrock.packet.SpawnParticleEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.cloudburstmc.protocol.bedrock.packet.StopSoundPacket;
import org.cloudburstmc.protocol.bedrock.packet.StructureBlockUpdatePacket;
import org.cloudburstmc.protocol.bedrock.packet.StructureTemplateDataRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.StructureTemplateDataResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.SubChunkRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.SubClientLoginPacket;
import org.cloudburstmc.protocol.bedrock.packet.TakeItemEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.packet.TickSyncPacket;
import org.cloudburstmc.protocol.bedrock.packet.ToggleCrafterSlotRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.TransferPacket;
import org.cloudburstmc.protocol.bedrock.packet.TrimDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPropertiesPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockSyncedPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateClientOptionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateEquipPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdatePlayerGameTypePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateSoftEnumPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateTradePacket;
import org.cloudburstmc.protocol.bedrock.packet.VideoStreamConnectPacket;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.session.GeyserSession;

public class LoggingPacketHandler implements BedrockPacketHandler {
   protected final GeyserImpl geyser;
   protected final GeyserSession session;

   LoggingPacketHandler(GeyserImpl geyser, GeyserSession session) {
      this.geyser = geyser;
      this.session = session;
   }

   PacketSignal defaultHandler(BedrockPacket packet) {
      this.geyser.getLogger().debug("Handled packet: " + packet.getClass().getSimpleName());
      return PacketSignal.HANDLED;
   }

   @Override
   public PacketSignal handle(LoginPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ResourcePackClientResponsePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AnimatePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(BlockEntityDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(BlockPickRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(BookEditPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ClientCacheBlobStatusPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ClientCacheMissResponsePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ClientCacheStatusPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ClientToServerHandshakePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CameraPresetsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CameraInstructionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CommandBlockUpdatePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CommandRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ContainerClosePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(EntityEventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(EntityPickRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(EventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(InteractPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(InventoryContentPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(InventorySlotPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(InventoryTransactionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LabTablePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LecternUpdatePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LevelEventGenericPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LevelSoundEventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MapInfoRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MobArmorEquipmentPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MobEquipmentPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ModalFormResponsePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MoveEntityAbsolutePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MovePlayerPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(NetworkStackLatencyPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PhotoTransferPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerActionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerHotbarPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerInputPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerSkinPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PurchaseReceiptPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RequestChunkRadiusPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RequestPermissionsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ResourcePackChunkRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RiderJumpPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ServerSettingsRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetDefaultGameTypePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetLocalPlayerAsInitializedPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetPlayerGameTypePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SubChunkRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SubClientLoginPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(TextPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AddBehaviorTreePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AddEntityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AddHangingEntityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AddItemEntityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AddPaintingPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AddPlayerPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AvailableCommandsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(BlockEventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(BossEventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CameraPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ChangeDimensionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ChunkRadiusUpdatedPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ClientboundMapItemDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CommandOutputPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ContainerOpenPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ContainerSetDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CraftingDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(DisconnectPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ExplodePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LevelChunkPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(GameRulesChangedPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(GuiDataPickItemPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(HurtArmorPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AutomationClientConnectPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LevelEventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MapCreateLockedCopyPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MobEffectPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ModalFormRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MoveEntityDeltaPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(NpcRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(OnScreenTextureAnimationPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerListPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlaySoundPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayStatusPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RemoveEntityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RemoveObjectivePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ResourcePackChunkDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ResourcePackDataInfoPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ResourcePacksInfoPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ResourcePackStackPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RespawnPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ServerSettingsResponsePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ServerToClientHandshakePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetCommandsEnabledPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetDifficultyPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetDisplayObjectivePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetEntityDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetEntityLinkPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetEntityMotionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetHealthPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetLastHurtByPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetPlayerInventoryOptionsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetScoreboardIdentityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetScorePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetSpawnPositionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetTimePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SetTitlePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ShowCreditsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ShowProfilePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ShowStoreOfferPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SimpleEventPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SpawnExperienceOrbPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(StartGamePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(StopSoundPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(StructureBlockUpdatePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(StructureTemplateDataRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(StructureTemplateDataResponsePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(TakeItemEntityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(TransferPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateAttributesPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateBlockPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateBlockPropertiesPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateBlockSyncedPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateEquipPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateSoftEnumPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateTradePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AvailableEntityIdentifiersPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(BiomeDefinitionListPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LevelSoundEvent2Packet packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(NetworkChunkPublisherUpdatePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SpawnParticleEffectPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(VideoStreamConnectPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(EmotePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(TickSyncPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AnvilDamagePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(NetworkSettingsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerAuthInputPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(SettingsCommandPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(EducationSettingsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CompletedUsingItemPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MultiplayerSettingsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(DebugInfoPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(EmoteListPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CodeBuilderPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CreativeContentPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ItemStackRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(LevelSoundEvent1Packet packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ItemStackResponsePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerArmorDamagePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerEnchantOptionsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdatePlayerGameTypePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PacketViolationWarningPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PositionTrackingDBClientRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PositionTrackingDBServerBroadcastPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MotionPredictionHintsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(AnimateEntityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CameraShakePacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerFogPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(CorrectPlayerMovePredictionPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ItemComponentPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(FilterTextPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RequestAbilityPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(RequestNetworkSettingsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ToggleCrafterSlotRequestPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(TrimDataPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(MovementPredictionSyncPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(ServerboundDiagnosticsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(UpdateClientOptionsPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PlayerUpdateEntityOverridesPacket packet) {
      return this.defaultHandler(packet);
   }

   @Override
   public PacketSignal handle(PartyChangedPacket packet) {
      return this.defaultHandler(packet);
   }
}
