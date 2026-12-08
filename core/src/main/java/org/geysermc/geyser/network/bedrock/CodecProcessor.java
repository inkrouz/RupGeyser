    private static <T extends BedrockPacket> void update(BedrockCodec.Builder builder, Class<T> packetClass, BedrockPacketSerializer<T> serializer) {
        try {
            builder.updateSerializer(packetClass, serializer);
        } catch (IllegalArgumentException ignored) {
            // пакета нет в этой версии кодека
        }
    }

    @SuppressWarnings("unchecked")
    static BedrockCodec processCodec(BedrockCodec codec) {
        BedrockCodec.Builder codecBuilder = codec.toBuilder();

        update(codecBuilder, PhotoTransferPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, LabTablePacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, CodeBuilderSourcePacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, CreatePhotoPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, NpcRequestPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, PhotoInfoRequestPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, ClientCheatAbilityPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, CraftingEventPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, ClientCacheBlobStatusPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, SubClientLoginPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, SubChunkRequestPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, GameTestRequestPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, DebugInfoPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, EditorNetworkPacket.class, ILLEGAL_SERIALIZER);
        update(codecBuilder, ScriptMessagePacket.class, ILLEGAL_SERIALIZER);

        update(codecBuilder, ClientToServerHandshakePacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, EntityFallPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, MapCreateLockedCopyPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, MapInfoRequestPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, SettingsCommandPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, AnvilDamagePacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, ClientCacheStatusPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, SimpleEventPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, MultiplayerSettingsPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, EmoteListPacket.class, IGNORED_SERIALIZER);
        update(codecBuilder, PlayerHotbarPacket.class, PLAYER_HOTBAR_SERIALIZER);
        update(codecBuilder, SetEntityDataPacket.class, SET_ENTITY_DATA_SERIALIZER);
        update(codecBuilder, SetEntityMotionPacket.class, SET_ENTITY_MOTION_SERIALIZER);
        update(codecBuilder, SetEntityLinkPacket.class, SET_ENTITY_LINK_SERIALIZER);

        boolean legacyReceiptPackets = Boolean.getBoolean("Geyser.ReceiptPackets");
        if (legacyReceiptPackets) {
            GeyserImpl.getInstance().getLogger().warning("You're using `-DGeyser.ReceiptPackets=true`," +
                " this is now deprecated. Please switch to using `-DGeyser.PartneredServerPackets=true`.");
        }

        if (!legacyReceiptPackets && !Boolean.getBoolean("Geyser.PartneredServerPackets")) {
            update(codecBuilder, RefreshEntitlementsPacket.class, IGNORED_SERIALIZER);
            update(codecBuilder, PurchaseReceiptPacket.class, IGNORED_SERIALIZER);
            update(codecBuilder, PartyChangedPacket.class, IGNORED_SERIALIZER);

            if (codec.getProtocolVersion() >= 2225) {
                update(codecBuilder, ClientboundMatchmakingStatePacket.class, IGNORED_SERIALIZER);
                update(codecBuilder, ServerboundMatchmakingCancelPacket.class, IGNORED_SERIALIZER);
            }
        }

        if (codec.getProtocolVersion() < 975) {
            update(codecBuilder, InventorySlotPacket.class, INVENTORY_SLOT_SERIALIZER_V748);
            update(codecBuilder, MoveEntityAbsolutePacket.class, MOVE_ENTITY_SERIALIZER_V291);
            update(codecBuilder, MobEquipmentPacket.class, MOB_EQUIPMENT_SERIALIZER_V291);
        } else {
            update(codecBuilder, InventorySlotPacket.class, INVENTORY_SLOT_SERIALIZER_V975);
            update(codecBuilder, MoveEntityAbsolutePacket.class, MOVE_ENTITY_SERIALIZER_V975);
            update(codecBuilder, MobEquipmentPacket.class, MOB_EQUIPMENT_SERIALIZER_V975);
        }

        if (codec.getProtocolVersion() < 1001) {
            update(codecBuilder, MobArmorEquipmentPacket.class, MOB_ARMOR_EQUIPMENT_SERIALIZER_V712);
            update(codecBuilder, InventoryContentPacket.class, INVENTORY_CONTENT_SERIALIZER_V748);
        } else {
            update(codecBuilder, MobArmorEquipmentPacket.class, MOB_ARMOR_EQUIPMENT_SERIALIZER_V1001);
            update(codecBuilder, InventoryContentPacket.class, INVENTORY_CONTENT_SERIALIZER_V1001);
        }

        if (codec.getProtocolVersion() < 2168) {
            update(codecBuilder, MovePlayerPacket.class, MOVE_PLAYER_SERIALIZER_V419);
            update(codecBuilder, PlayerSkinPacket.class, PLAYER_SKIN_SERIALIZER_V390);
        } else {
            update(codecBuilder, MovePlayerPacket.class, MOVE_PLAYER_SERIALIZER_V2168);
            update(codecBuilder, PlayerSkinPacket.class, PLAYER_SKIN_SERIALIZER_V2168);
        }

        if (codec.getProtocolVersion() < 1001) {
            update(codecBuilder, BossEventPacket.class, BOSS_EVENT_SERIALIZER_V776);
        } else if (codec.getProtocolVersion() < 2193) {
            update(codecBuilder, BossEventPacket.class, BOSS_EVENT_SERIALIZER_V1001);
        } else {
            update(codecBuilder, BossEventPacket.class, BOSS_EVENT_SERIALIZER_V2193);
        }

        if (codec.getProtocolVersion() < 800) {
            update(codecBuilder, RiderJumpPacket.class, ILLEGAL_SERIALIZER);
            update(codecBuilder, PlayerInputPacket.class, ILLEGAL_SERIALIZER);
        }

        return codecBuilder.build();
    }