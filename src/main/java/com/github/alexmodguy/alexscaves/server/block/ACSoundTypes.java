package com.github.alexmodguy.alexscaves.server.block;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

public class ACSoundTypes {

    public static final ResourceKey<BlockSoundSet> NEODYMIUM = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "neodymium"));
    public static final ResourceKey<BlockSoundSet> METAL_SWARF = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "metal_swarf"));
    public static final ResourceKey<BlockSoundSet> SCRAP_METAL = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "scrap_metal"));
    public static final ResourceKey<BlockSoundSet> METAL_SCAFFOLDING = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "metal_scaffolding"));
    public static final ResourceKey<BlockSoundSet> AMBER = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "amber"));
    public static final ResourceKey<BlockSoundSet> AMBER_MONOLITH = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "amber_monolith"));
    public static final ResourceKey<BlockSoundSet> PEWEN_BRANCH = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "pewen_branch"));
    public static final ResourceKey<BlockSoundSet> FLOOD_BASALT = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "flood_basalt"));
    public static final ResourceKey<BlockSoundSet> RADROCK = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "radrock"));
    public static final ResourceKey<BlockSoundSet> SULFUR = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "sulfur"));
    public static final ResourceKey<BlockSoundSet> URANIUM = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "uranium"));
    public static final ResourceKey<BlockSoundSet> HAZMAT_BLOCK = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "hazmat_block"));
    public static final ResourceKey<BlockSoundSet> CINDER_BLOCK = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "cinder_block"));
    public static final ResourceKey<BlockSoundSet> UNREFINED_WASTE = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "unrefined_waste"));
    public static final ResourceKey<BlockSoundSet> NUCLEAR_BOMB = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "nuclear_bomb"));
    public static final ResourceKey<BlockSoundSet> TUBE_WORM = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "tube_worm"));
    public static final ResourceKey<BlockSoundSet> THORNWOOD_BRANCH = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "thornwood_branch"));
    public static final ResourceKey<BlockSoundSet> PEERING_COPROLITH = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "peering_coprolith"));
    public static final ResourceKey<BlockSoundSet> MOTH_BALL = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "moth_ball"));
    public static final ResourceKey<BlockSoundSet> BEHOLDER = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "beholder"));
    public static final ResourceKey<BlockSoundSet> SOFT_CANDY = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "soft_candy"));
    public static final ResourceKey<BlockSoundSet> DENSE_CANDY = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "dense_candy"));
    public static final ResourceKey<BlockSoundSet> HARD_CANDY = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "hard_candy"));
    public static final ResourceKey<BlockSoundSet> SQUISHY_CANDY = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "squishy_candy"));

    public static void gatherSoundSets(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.BLOCK_SOUND_SET, context -> {
            context.register(NEODYMIUM, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.NEODYMIUM_BREAK), Optional.of(ACSoundRegistry.NEODYMIUM_STEP), Optional.of(ACSoundRegistry.NEODYMIUM_PLACE), Optional.of(ACSoundRegistry.NEODYMIUM_BREAKING), Optional.of(ACSoundRegistry.NEODYMIUM_STEP)));
            context.register(METAL_SWARF, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.METAL_SWARF_BREAK), Optional.of(ACSoundRegistry.METAL_SWARF_STEP), Optional.of(ACSoundRegistry.METAL_SWARF_PLACE), Optional.of(ACSoundRegistry.METAL_SWARF_BREAKING), Optional.of(ACSoundRegistry.METAL_SWARF_STEP)));
            context.register(SCRAP_METAL, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.SCRAP_METAL_BREAK), Optional.of(ACSoundRegistry.SCRAP_METAL_STEP), Optional.of(ACSoundRegistry.SCRAP_METAL_PLACE), Optional.of(ACSoundRegistry.SCRAP_METAL_BREAKING), Optional.of(ACSoundRegistry.SCRAP_METAL_STEP)));
            context.register(METAL_SCAFFOLDING, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.SCRAP_METAL_BREAK), Optional.of(ACSoundRegistry.METAL_SCAFFOLDING_CLIMB), Optional.of(ACSoundRegistry.SCRAP_METAL_PLACE), Optional.of(ACSoundRegistry.SCRAP_METAL_BREAKING), Optional.of(ACSoundRegistry.METAL_SCAFFOLDING_CLIMB)));
            context.register(AMBER, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.AMBER_BREAK), Optional.of(ACSoundRegistry.AMBER_STEP), Optional.of(ACSoundRegistry.AMBER_PLACE), Optional.of(ACSoundRegistry.AMBER_BREAKING), Optional.of(ACSoundRegistry.AMBER_STEP)));
            context.register(AMBER_MONOLITH, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.AMBER_BREAK), Optional.of(ACSoundRegistry.AMBER_STEP), Optional.of(ACSoundRegistry.AMBER_MONOLITH_PLACE), Optional.of(ACSoundRegistry.AMBER_BREAKING), Optional.of(ACSoundRegistry.AMBER_STEP)));
            context.register(PEWEN_BRANCH, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.PEWEN_BRANCH_BREAK), SoundEvents.CHERRY_WOOD.stepSound(), SoundEvents.CHERRY_WOOD.placeSound(), SoundEvents.CHERRY_WOOD.hitSound(), SoundEvents.CHERRY_WOOD.fallSound()));
            context.register(FLOOD_BASALT, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.FLOOD_BASALT_BREAK), Optional.of(ACSoundRegistry.FLOOD_BASALT_STEP), Optional.of(ACSoundRegistry.FLOOD_BASALT_PLACE), Optional.of(ACSoundRegistry.FLOOD_BASALT_BREAKING), Optional.of(ACSoundRegistry.FLOOD_BASALT_STEP)));
            context.register(RADROCK, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.RADROCK_BREAK), Optional.of(ACSoundRegistry.RADROCK_STEP), Optional.of(ACSoundRegistry.RADROCK_PLACE), Optional.of(ACSoundRegistry.RADROCK_BREAKING), Optional.of(ACSoundRegistry.RADROCK_STEP)));
            context.register(SULFUR, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.SULFUR_BREAK), Optional.of(ACSoundRegistry.SULFUR_STEP), Optional.of(ACSoundRegistry.SULFUR_PLACE), Optional.of(ACSoundRegistry.SULFUR_BREAKING), Optional.of(ACSoundRegistry.SULFUR_STEP)));
            context.register(URANIUM, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.URANIUM_BREAK), Optional.of(ACSoundRegistry.URANIUM_STEP), Optional.of(ACSoundRegistry.URANIUM_PLACE), Optional.of(ACSoundRegistry.URANIUM_BREAKING), Optional.of(ACSoundRegistry.URANIUM_STEP)));
            context.register(HAZMAT_BLOCK, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.HAZMAT_BLOCK_BREAK), Optional.of(ACSoundRegistry.HAZMAT_BLOCK_STEP), Optional.of(ACSoundRegistry.HAZMAT_BLOCK_PLACE), Optional.of(ACSoundRegistry.HAZMAT_BLOCK_BREAKING), Optional.of(ACSoundRegistry.HAZMAT_BLOCK_STEP)));
            context.register(CINDER_BLOCK, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.CINDER_BLOCK_BREAK), Optional.of(ACSoundRegistry.CINDER_BLOCK_STEP), Optional.of(ACSoundRegistry.CINDER_BLOCK_PLACE), Optional.of(ACSoundRegistry.CINDER_BLOCK_BREAKING), Optional.of(ACSoundRegistry.CINDER_BLOCK_STEP)));
            context.register(UNREFINED_WASTE, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.UNREFINED_WASTE_BREAK), Optional.of(ACSoundRegistry.UNREFINED_WASTE_STEP), Optional.of(ACSoundRegistry.UNREFINED_WASTE_PLACE), Optional.of(ACSoundRegistry.UNREFINED_WASTE_BREAKING), Optional.of(ACSoundRegistry.UNREFINED_WASTE_STEP)));
            context.register(NUCLEAR_BOMB, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.NUCLEAR_BOMB_BREAK), Optional.of(ACSoundRegistry.NUCLEAR_BOMB_STEP), Optional.of(ACSoundRegistry.NUCLEAR_BOMB_PLACE), Optional.of(ACSoundRegistry.NUCLEAR_BOMB_BREAKING), Optional.of(ACSoundRegistry.NUCLEAR_BOMB_STEP)));
            context.register(TUBE_WORM, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.TUBE_WORM_BREAK), Optional.of(ACSoundRegistry.TUBE_WORM_STEP), Optional.of(ACSoundRegistry.TUBE_WORM_PLACE), Optional.of(ACSoundRegistry.TUBE_WORM_BREAKING), Optional.of(ACSoundRegistry.TUBE_WORM_STEP)));
            context.register(THORNWOOD_BRANCH, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.THORNWOOD_BRANCH_BREAK), SoundEvents.MANGROVE_ROOTS.stepSound(), SoundEvents.MANGROVE_ROOTS.placeSound(), SoundEvents.MANGROVE_ROOTS.hitSound(), SoundEvents.MANGROVE_ROOTS.fallSound()));
            context.register(PEERING_COPROLITH, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.PEERING_COPROLITH_BREAK), Optional.of(ACSoundRegistry.PEERING_COPROLITH_STEP), Optional.of(ACSoundRegistry.PEERING_COPROLITH_PLACE), Optional.of(ACSoundRegistry.PEERING_COPROLITH_BREAKING), Optional.of(ACSoundRegistry.PEERING_COPROLITH_STEP)));
            context.register(MOTH_BALL, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.MOTH_BALL_PLACE), SoundEvents.WOOL.stepSound(), Optional.of(ACSoundRegistry.MOTH_BALL_PLACE), SoundEvents.WOOL.hitSound(), SoundEvents.WOOL.stepSound()));
            context.register(BEHOLDER, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.BEHOLDER_BREAK), Optional.of(ACSoundRegistry.BEHOLDER_STEP), Optional.of(ACSoundRegistry.BEHOLDER_PLACE), Optional.of(ACSoundRegistry.BEHOLDER_BREAKING), Optional.of(ACSoundRegistry.BEHOLDER_STEP)));
            context.register(SOFT_CANDY, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.SOFT_CANDY_BREAK), Optional.of(ACSoundRegistry.SOFT_CANDY_STEP), Optional.of(ACSoundRegistry.SOFT_CANDY_PLACE), Optional.of(ACSoundRegistry.SOFT_CANDY_BREAKING), Optional.of(ACSoundRegistry.SOFT_CANDY_STEP)));
            context.register(DENSE_CANDY, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.DENSE_CANDY_BREAK), Optional.of(ACSoundRegistry.DENSE_CANDY_STEP), Optional.of(ACSoundRegistry.DENSE_CANDY_PLACE), Optional.of(ACSoundRegistry.DENSE_CANDY_BREAKING), Optional.of(ACSoundRegistry.DENSE_CANDY_STEP)));
            context.register(HARD_CANDY, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.HARD_CANDY_BREAK), Optional.of(ACSoundRegistry.HARD_CANDY_STEP), Optional.of(ACSoundRegistry.HARD_CANDY_PLACE), Optional.of(ACSoundRegistry.HARD_CANDY_BREAKING), Optional.of(ACSoundRegistry.HARD_CANDY_STEP)));
            context.register(SQUISHY_CANDY, new BlockSoundSet(1.0F, 1.0F, Optional.of(ACSoundRegistry.SQUISHY_CANDY_BREAK), Optional.of(ACSoundRegistry.SQUISHY_CANDY_STEP), Optional.of(ACSoundRegistry.SQUISHY_CANDY_PLACE), Optional.of(ACSoundRegistry.SQUISHY_CANDY_BREAKING), Optional.of(ACSoundRegistry.SQUISHY_CANDY_STEP)));
        });
    }
}
