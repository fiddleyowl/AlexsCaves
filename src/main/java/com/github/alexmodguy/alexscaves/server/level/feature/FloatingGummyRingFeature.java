package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.FrostmintBlock;
import com.github.alexmodguy.alexscaves.server.block.GummyRingBlock;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class FloatingGummyRingFeature implements Feature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.FLOATING_GUMMY_RING.get();
    }

    public boolean place(WorldGenLevel worldgenlevel, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        boolean aboveSoda = false;
        BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos();
        for (scanPos.set(origin); scanPos.getY() > worldgenlevel.getMinY(); scanPos.move(0, -1, 0)) {
            if (worldgenlevel.getFluidState(scanPos).getType() == ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE.get()) {
                aboveSoda = true;
                break;
            }
        }
        if (aboveSoda) {
            boolean sunk = randomsource.nextBoolean();
            if(sunk){
                while(scanPos.getY() > worldgenlevel.getMinY() && worldgenlevel.getFluidState(scanPos).getType() == ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE.get()){
                    scanPos.move(0, -1, 0);
                }
            }
            scanPos.move(0, 1, 0);
            if(worldgenlevel.getBlockState(scanPos).canBeReplaced()){
                BlockState state;
                switch (randomsource.nextInt(4)){
                    case 4:
                        state = ACBlockRegistry.GUMMY_RING_PINK.get().defaultBlockState();
                        break;
                    case 3:
                        state = ACBlockRegistry.GUMMY_RING_BLUE.get().defaultBlockState();
                        break;
                    case 2:
                        state = ACBlockRegistry.GUMMY_RING_YELLOW.get().defaultBlockState();
                        break;
                    case 1:
                        state = ACBlockRegistry.GUMMY_RING_GREEN.get().defaultBlockState();
                        break;
                    default:
                        state = ACBlockRegistry.GUMMY_RING_RED.get().defaultBlockState();
                        break;
                }
                if(sunk){
                    state = state.setValue(GummyRingBlock.LIQUID_LOGGED, 2);
                }else{
                    state = state.setValue(GummyRingBlock.FLOATING, true);
                }
                worldgenlevel.setBlock(scanPos, state, 3);
                return true;
            }
        }
        return false;
    }

}
