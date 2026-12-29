package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.level.feature.config.FillBiomeAboveConfiguration;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.feature.Feature;


public class FillBiomeAboveFeature implements Feature {

    final FillBiomeAboveConfiguration config;

    public FillBiomeAboveFeature(FillBiomeAboveConfiguration config) {
        this.config = config;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.FILL_BIOME_ABOVE.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int startY = level.getSeaLevel() + this.config.yAboveSeaLevel;
        pos.set(origin.getX(), startY, origin.getZ());
        ChunkAccess chunkAccess = level.getChunk(pos);
        if (chunkAccess != null) {
            int lastSectionIndex = -1;
            while (pos.getY() <= level.getMaxY()) {
                pos.move(0, 8, 0);
                if (pos.getY() >> 4 != lastSectionIndex) {
                    lastSectionIndex = pos.getY() >> 4;
                    int sectionIndex = chunkAccess.getSectionIndex(pos.getY());
                    if (sectionIndex >= 0 && sectionIndex < chunkAccess.getSections().length) {
                        LevelChunkSection section = chunkAccess.getSection(sectionIndex);
                        section.fillBiome((x, y, z) -> this.config.newBiome, chunkAccess.getPos().getMinBlockX(),
                                lastSectionIndex << 4, chunkAccess.getPos().getMinBlockZ());
                    }
                }
            }
        }

        return true;
    }

}
