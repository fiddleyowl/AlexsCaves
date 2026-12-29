package com.github.alexmodguy.alexscaves.server.level.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Validates feature placement positions to prevent unwanted generation in AlexsCaves biomes.
 */
public class FeaturePositionValidator {

    /**
     * Check if the feature placement is in the specified biome (at ocean floor - 30 blocks depth).
     * Returns true on error to conservatively prevent generation.
     */
    public static boolean isBiome(WorldGenLevel level, BlockPos origin, ResourceKey<Biome> biomeResourceKey) {
        try {
            int oceanFloorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR, origin.getX(), origin.getZ());
            int checkY = Math.min(level.getMinY(), oceanFloorY - 30);
            return level.getBiome(origin.atY(checkY)).is(biomeResourceKey);
        } catch (Exception e) {
            return true;
        }
    }
}
