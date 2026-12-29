package com.github.alexmodguy.alexscaves.server.level.surface;


import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACSurfaceRuleConditionRegistry {

    public static final DeferredRegister<MapCodec<? extends MaterialCondition>> DEF_REG = DeferredRegister.create(Registries.MATERIAL_CONDITION_TYPE, AlexsCaves.MODID);

    public static final DeferredHolder<MapCodec<? extends MaterialCondition>, MapCodec<SimplexConditionSource>> AC_SIMPLEX_CONDITION = DEF_REG.register("ac_simplex", () -> SimplexConditionSource.CODEC);

    public static final DeferredHolder<MapCodec<? extends MaterialCondition>, MapCodec<BiomeKeyCondition>> AC_BIOME_CONDITION = DEF_REG.register("ac_biome", () -> BiomeKeyCondition.CODEC);

    // Surface rules are registered before the server binds its dynamic biome holders.
    public static MaterialCondition isBiome(ResourceKey<Biome> biome) {
        return new BiomeKeyCondition(biome);
    }

    private record BiomeKeyCondition(ResourceKey<Biome> biome) implements MaterialCondition {
        private static final MapCodec<BiomeKeyCondition> CODEC = ResourceKey.codec(Registries.BIOME).fieldOf("biome").xmap(BiomeKeyCondition::new, BiomeKeyCondition::biome);

        @Override
        public MapCodec<BiomeKeyCondition> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(MaterialRuleContext context) {
            return () -> context.getBiome().is(biome);
        }
    }

    public static MaterialCondition simplexCondition(float noiseMin, float noiseMax, float noiseScale, float yScale, int offsetType) {
        return new SimplexConditionSource(noiseMin, noiseMax, noiseScale, yScale, offsetType);
    }

    private record SimplexConditionSource(float noiseMin, float noiseMax, float noiseScale, float yScale,
                                          int offsetType) implements MaterialCondition {
        private static final MapCodec<SimplexConditionSource> CODEC = RecordCodecBuilder.mapCodec((group) -> {
            return group.group(Codec.floatRange(-1F, 1F).fieldOf("noise_min").forGetter(SimplexConditionSource::noiseMin), Codec.floatRange(-1F, 1F).fieldOf("noise_max").forGetter(SimplexConditionSource::noiseMax), Codec.floatRange(1F, 10000F).fieldOf("noise_scale").forGetter(SimplexConditionSource::noiseScale), Codec.floatRange(0F, 10000F).fieldOf("y_scale").forGetter(SimplexConditionSource::yScale), Codec.intRange(0, 128).fieldOf("offset_type").forGetter(SimplexConditionSource::offsetType)).apply(group, SimplexConditionSource::new);
        });

        @Override
        public MapCodec<? extends MaterialCondition> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(MaterialRuleContext context) {
            return () -> {
                double f = ACMath.sampleNoise3D(context.blockX() + (offsetType * 1000), (int) ((context.blockY() * yScale + offsetType * 2000)), context.blockZ() - (offsetType * 3000), noiseScale);
                return f > noiseMin && f <= noiseMax;
            };
        }
    }
}
