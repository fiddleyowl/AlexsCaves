package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.config.BiomeGenerationConfig;
import com.github.alexmodguy.alexscaves.server.config.BiomeGenerationNoiseCondition;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRarity;
import com.github.alexmodguy.alexscaves.server.level.biome.BiomeSourceAccessor;
import com.github.alexmodguy.alexscaves.server.level.biome.MultiNoiseBiomeSourceAccessor;
import com.github.alexmodguy.alexscaves.server.misc.VoronoiGenerator;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Map;

@Mixin(value = MultiNoiseBiomeSource.class, priority = -69420)
public class MultiNoiseBiomeSourceMixin implements MultiNoiseBiomeSourceAccessor {

    private long lastSampledWorldSeed;

    private ResourceKey<Level> lastSampledDimension;

    @Inject(at = @At("RETURN"),
            method = "createResolver",
            cancellable = true
    )
    private void ac_wrapResolver(Climate.Sampler sampler, CallbackInfoReturnable<NoiseBiomeResolver> cir) {
        NoiseBiomeResolver original = cir.getReturnValue();
        cir.setReturnValue((x, y, z) -> {
            Holder<Biome> override = ac_getNoiseBiomeCoords(x, y, z, sampler);
            return override != null ? override : original.getNoiseBiome(x, y, z);
        });
    }

    @Inject(at = @At("RETURN"),
            method = "createResolverForChunk",
            cancellable = true
    )
    private void ac_wrapResolverForChunk(Climate.Sampler sampler, int minQuartX, int minQuartY, int minQuartZ, int quartSizeX, int quartSizeY, int quartSizeZ, CallbackInfoReturnable<NoiseBiomeResolver> cir) {
        NoiseBiomeResolver original = cir.getReturnValue();
        cir.setReturnValue((x, y, z) -> {
            Holder<Biome> override = ac_getNoiseBiomeCoords(x, y, z, sampler);
            return override != null ? override : original.getNoiseBiome(x, y, z);
        });
    }

    @Nullable
    private Holder<Biome> ac_getNoiseBiomeCoords(int x, int y, int z, Climate.Sampler sampler) {
        VoronoiGenerator.VoronoiInfo voronoiInfo = ACBiomeRarity.getRareBiomeInfoForQuad(lastSampledWorldSeed, x, z);
        if(voronoiInfo != null){
            float unquantizedDepth = Climate.unquantizeCoord(sampler.sample(x, y, z).depth());
            int foundRarityOffset = ACBiomeRarity.getRareBiomeOffsetId(voronoiInfo);
            for (Map.Entry<ResourceKey<Biome>, BiomeGenerationNoiseCondition> condition : BiomeGenerationConfig.BIOMES.entrySet()) {
                if (foundRarityOffset == condition.getValue().getRarityOffset() && condition.getValue().test(x, y, z, unquantizedDepth, sampler, lastSampledDimension, voronoiInfo)) {
                    return ((BiomeSourceAccessor)this).getResourceKeyMap().get(condition.getKey());
                }
            }
        }
        return null;
    }

    @Override
    public void setLastSampledSeed(long seed) {
        lastSampledWorldSeed = seed;
    }

    @Override
    public void setLastSampledDimension(ResourceKey<Level> dimension) {
        lastSampledDimension = dimension;
    }
}
