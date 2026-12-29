package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.level.feature.config.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACFeatureRegistry {
    public static final DeferredRegister<MapCodec<? extends Feature>> DEF_REG = DeferredRegister.create(Registries.FEATURE_TYPE, AlexsCaves.MODID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GalenaHexagonFeature>> GALENA_HEXAGON = DEF_REG.register("galena_hexagon", () -> GalenaHexagonFeatureConfiguration.CODEC.fieldOf("config").xmap(GalenaHexagonFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MagneticNodeFeature>> MAGNETIC_NODE = DEF_REG.register("magnetic_node", () -> MagneticNodeFeatureConfiguration.CODEC.fieldOf("config").xmap(MagneticNodeFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<UndergroundRuinsFeature>> UNDERGROUND_RUINS = DEF_REG.register("underground_ruins", () -> UndergroundRuinsFeatureConfiguration.CODEC.fieldOf("config").xmap(UndergroundRuinsFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<FloatingOrbFeature>> FLOATING_ORB = DEF_REG.register("floating_orb", () -> FloatingOrbFeatureConfig.CODEC.fieldOf("config").xmap(FloatingOrbFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<TeslaBulbFeature>> TESLA_BULB = DEF_REG.register("tesla_bulb", () -> MapCodec.unit(TeslaBulbFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CoveredBlockBlobFeature>> COVERED_BLOCK_BLOB = DEF_REG.register("covered_block_blob", () -> CoveredBlockBlobConfiguration.CODEC.fieldOf("config").xmap(CoveredBlockBlobFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AmbersolFeature>> AMBERSOL = DEF_REG.register("ambersol", () -> MapCodec.unit(AmbersolFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<PewenTreeFeature>> PEWEN_TREE = DEF_REG.register("pewen_tree", () -> MapCodec.unit(PewenTreeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AncientTreeFeature>> ANCIENT_TREE = DEF_REG.register("ancient_tree", () -> MapCodec.unit(AncientTreeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GiantAncientTreeFeature>> GIANT_ANCIENT_TREE = DEF_REG.register("giant_ancient_tree", () -> MapCodec.unit(GiantAncientTreeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CycadFeature>> CYCAD = DEF_REG.register("cycad", () -> MapCodec.unit(CycadFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AmberMonolithFeature>> AMBER_MONOLITH = DEF_REG.register("amber_monolith", () -> MapCodec.unit(AmberMonolithFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SubterranodonRoostFeature>> SUBTERRANODON_ROOST = DEF_REG.register("subterranodon_roost", () -> MapCodec.unit(SubterranodonRoostFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<VolcanoBoulderFeature>> VOLCANO_BOULDER = DEF_REG.register("volcano_boulder", () -> MapCodec.unit(VolcanoBoulderFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AcidVentFeature>> ACID_VENT = DEF_REG.register("acid_vent", () -> MapCodec.unit(AcidVentFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SulfurStackFeature>> SULFUR_STACK = DEF_REG.register("sulfur_stack", () -> MapCodec.unit(SulfurStackFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<NuclearSirenFeature>> NUCLEAR_SIREN = DEF_REG.register("nuclear_siren", () -> MapCodec.unit(NuclearSirenFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<FillBiomeAboveFeature>> FILL_BIOME_ABOVE = DEF_REG.register("fill_biome_above", () -> FillBiomeAboveConfiguration.CODEC.fieldOf("config").xmap(FillBiomeAboveFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<FillInBubblesWithWaterFeature>> FILL_IN_BUBBLES_WITH_WATER = DEF_REG.register("fill_in_bubbles_with_water", () -> MapCodec.unit(FillInBubblesWithWaterFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<BlackVentFeature>> BLACK_VENT = DEF_REG.register("black_vent", () -> MapCodec.unit(BlackVentFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<TubeWormFeature>> TUBE_WORM = DEF_REG.register("tube_worm", () -> MapCodec.unit(TubeWormFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<WhalefallFeature>> WHALEFALL = DEF_REG.register("whalefall", () -> WhalefallFeatureConfiguration.CODEC.fieldOf("config").xmap(WhalefallFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<PingPongSpongeFeature>> PING_PONG_SPONGE = DEF_REG.register("ping_pong_sponge", () -> MapCodec.unit(PingPongSpongeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AbyssalFloraFeature>> ABYSSAL_FLORA = DEF_REG.register("abyssal_flora", () -> AbyssalFloraFeatureConfiguration.CODEC.fieldOf("config").xmap(AbyssalFloraFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AbyssalBoulderFeature>> ABYSSAL_BOULDER = DEF_REG.register("abyssal_boulder", () -> MapCodec.unit(AbyssalBoulderFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MusselFeature>> MUSSEL = DEF_REG.register("mussel", () -> MapCodec.unit(MusselFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<DeepOnesRuinsFeature>> DEEP_ONE_RUINS = DEF_REG.register("deep_one_ruins", () -> UndergroundRuinsFeatureConfiguration.CODEC.fieldOf("config").xmap(DeepOnesRuinsFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<PeeringCoprolithFeature>> PEERING_COPROLITH = DEF_REG.register("peering_coprolith", () -> MapCodec.unit(PeeringCoprolithFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ThornwoodTreeFeature>> THORNWOOD_TREE = DEF_REG.register("thornwood_tree", () -> MapCodec.unit(ThornwoodTreeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ThornwoodTreeWithBranchesFeature>> THORNWOOD_TREE_WITH_BRANCHES = DEF_REG.register("thornwood_tree_with_branches", () -> MapCodec.unit(ThornwoodTreeWithBranchesFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ThornwoodRootsFeature>> THORNWOOD_ROOTS = DEF_REG.register("thornwood_roots", () -> MapCodec.unit(ThornwoodRootsFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GuanoPileFeature>> GUANO_PILE = DEF_REG.register("guano_pile", () -> MapCodec.unit(GuanoPileFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ForlornRuinsFeature>> FORLORN_RUINS = DEF_REG.register("forlorn_ruins", () -> UndergroundRuinsFeatureConfiguration.CODEC.fieldOf("config").xmap(ForlornRuinsFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<PeppermintPileFeature>> PEPPERMINT_PILE = DEF_REG.register("peppermint_patch", () -> MapCodec.unit(PeppermintPileFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<EncrustedPeppermintFeature>> ENCRUSTED_PEPPERMINT = DEF_REG.register("encrusted_peppermint", () -> MapCodec.unit(EncrustedPeppermintFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<LicorootTreeFeature>> LICOROOT_TREE = DEF_REG.register("licoroot_tree", () -> MapCodec.unit(LicorootTreeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<LicorootTreeWithSproutsFeature>> LICOROOT_TREE_WITH_SPROUTS = DEF_REG.register("licoroot_tree_with_sprouts", () -> MapCodec.unit(LicorootTreeWithSproutsFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SpilledIceCreamConeFeature>> SPILLED_ICE_CREAM_CONE = DEF_REG.register("spilled_ice_cream_cone", () -> MapCodec.unit(SpilledIceCreamConeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<IceCreamScoopFeature>> ICE_CREAM_SCOOP = DEF_REG.register("ice_cream_scoop", () -> IceCreamScoopFeatureConfiguration.CODEC.fieldOf("config").xmap(IceCreamScoopFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CeilingIceCreamConeFeature>> CEILING_ICE_CREAM_CONE = DEF_REG.register("ceiling_ice_cream_cone", () -> MapCodec.unit(CeilingIceCreamConeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SweetPuffFeature>> SWEET_PUFF = DEF_REG.register("sweet_puff", () -> MapCodec.unit(SweetPuffFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SprinklesPileFeature>> SPRINKLES_PILE = DEF_REG.register("sprinkles_pile", () -> MapCodec.unit(SprinklesPileFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CandyCaneFeature>> CANDY_CANE = DEF_REG.register("candy_cane", () -> MapCodec.unit(CandyCaneFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SundropPatchFeature>> SUNDROP_PATCH = DEF_REG.register("sundrop_patch", () -> MapCodec.unit(SundropPatchFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<LollipopFeature>> LOLLIPOP = DEF_REG.register("lollipop", () -> LollipopFeatureConfiguration.CODEC.fieldOf("config").xmap(LollipopFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CookieShelfFeature>> COOKIE_SHELF = DEF_REG.register("cookie_shelf", () -> MapCodec.unit(CookieShelfFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CandyRuinsFeature>> CANDY_RUINS = DEF_REG.register("candy_ruins", () -> UndergroundRuinsFeatureConfiguration.CODEC.fieldOf("config").xmap(CandyRuinsFeature::new, feature -> feature.config));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GobstopperGeodeFeature>> GOBSTOPPER_GEODE = DEF_REG.register("gobstopper_geode", () -> MapCodec.unit(GobstopperGeodeFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CeilingFrostmintFeature>> CEILING_FROSTMINT = DEF_REG.register("ceiling_frostmint", () -> MapCodec.unit(CeilingFrostmintFeature::new));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<FloatingGummyRingFeature>> FLOATING_GUMMY_RING = DEF_REG.register("floating_gummy_ring", () -> MapCodec.unit(FloatingGummyRingFeature::new));

}
