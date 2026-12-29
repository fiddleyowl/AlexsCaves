package com.github.alexmodguy.alexscaves.server.entity.util;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Registry for NeoForge Attachment Types used by Alex's Caves.
 * Attachments are used to store custom data on entities without requiring
 * SynchedEntityData (which causes ID conflicts with vanilla entities in 1.21).
 * 
 * Magnetic data is synced manually via UpdateMagneticDataMessage.
 */
public class ACAttachmentRegistry {
    
    public static final DeferredRegister<AttachmentType<?>> DEF_REG = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AlexsCaves.MODID);
    
    public static final Supplier<AttachmentType<Integer>> FALL_BLOCK_TIME = DEF_REG.register(
        "fall_block_time",
        () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build()
    );

    /**
     * Attachment for magnetic entity data (delta movement and attachment direction).
     * This replaces the old SynchedEntityData-based approach that caused ID conflicts.
     * Sync is handled manually via network packets to match 1.20's SynchedEntityData behavior.
     */
    public static final Supplier<AttachmentType<MagneticEntityData>> MAGNETIC_DATA = DEF_REG.register(
        "magnetic_data",
        () -> AttachmentType.builder(() -> new MagneticEntityData(0f, 0f, 0f, Direction.DOWN))
            .serialize(MagneticEntityData.CODEC)
            .copyOnDeath()
            .build()
    );
}
