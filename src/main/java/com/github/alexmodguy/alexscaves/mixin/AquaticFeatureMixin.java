package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry;
import com.github.alexmodguy.alexscaves.server.level.feature.FeaturePositionValidator;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FeaturePlacer.class)
public class AquaticFeatureMixin {

    // These features now use shared block columns, selectors and patches. Check their keys after placement modifiers run.
    @WrapOperation(method = "place(Lnet/minecraft/world/level/levelgen/placement/PlacedFeature;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Z)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/feature/Feature;place(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean ac_place(Feature feature, WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin,
                             Operation<Boolean> original, PlacedFeature placedFeature) {
        Holder<Feature> holder = placedFeature.feature();
        if ((holder.is(AquaticFeatures.KELP) || holder.is(AquaticFeatures.WARM_OCEAN_VEGETATION)
                || holder.is(AquaticFeatures.SEAGRASS_SHORT) || holder.is(AquaticFeatures.SEAGRASS_SLIGHTLY_LESS_SHORT)
                || holder.is(AquaticFeatures.SEAGRASS_MID) || holder.is(AquaticFeatures.SEAGRASS_TALL))
                && FeaturePositionValidator.isBiome(level, origin, ACBiomeRegistry.ABYSSAL_CHASM)) {
            return false;
        }
        return original.call(feature, level, generator, random, origin);
    }
}
