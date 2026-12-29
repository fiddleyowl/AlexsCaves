package com.github.alexmodguy.alexscaves.server.level.surface;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry;
import com.github.alexthe666.citadel.server.generation.SurfaceRulesManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public class ACSurfaceRules {

    public static void setup() {
        SurfaceRulesManager.registerOverworldSurfaceRule(ACSurfaceRuleConditionRegistry.isBiome(ACBiomeRegistry.MAGNETIC_CAVES), createMagneticCavesRules());
        SurfaceRulesManager.registerOverworldSurfaceRule(ACSurfaceRuleConditionRegistry.isBiome(ACBiomeRegistry.PRIMORDIAL_CAVES), createPrimordialCavesRules());
        SurfaceRulesManager.registerOverworldSurfaceRule(ACSurfaceRuleConditionRegistry.isBiome(ACBiomeRegistry.TOXIC_CAVES), createToxicCavesRules());
        SurfaceRulesManager.registerOverworldSurfaceRule(ACSurfaceRuleConditionRegistry.isBiome(ACBiomeRegistry.ABYSSAL_CHASM), createAbyssalChasmRules());
        SurfaceRulesManager.registerOverworldSurfaceRule(ACSurfaceRuleConditionRegistry.isBiome(ACBiomeRegistry.FORLORN_HOLLOWS), createForlornHollowsRules());
        SurfaceRulesManager.registerOverworldSurfaceRule(ACSurfaceRuleConditionRegistry.isBiome(ACBiomeRegistry.CANDY_CAVITY), createCandyCavityRules());
    }

    public static MaterialRule createMagneticCavesRules() {
        MaterialRule galena = MaterialRules.state(ACBlockRegistry.GALENA.get().defaultBlockState());
        MaterialRule scarlet = MaterialRules.state(ACBlockRegistry.ENERGIZED_GALENA_SCARLET.get().defaultBlockState());
        MaterialRule azure = MaterialRules.state(ACBlockRegistry.ENERGIZED_GALENA_AZURE.get().defaultBlockState());
        MaterialRule neutral = MaterialRules.state(ACBlockRegistry.ENERGIZED_GALENA_NEUTRAL.get().defaultBlockState());
        MaterialCondition azureCondition = ACSurfaceRuleConditionRegistry.simplexCondition(-0.025F, 0.025F, 90, 1F, 0);
        MaterialCondition scarletCondition = ACSurfaceRuleConditionRegistry.simplexCondition(-0.025F, 0.025F, 90, 1F, 1);
        return MaterialRules.sequence(bedrock(), MaterialRules.ifTrue(azureCondition, MaterialRules.ifTrue(scarletCondition, neutral)), MaterialRules.ifTrue(scarletCondition, scarlet), MaterialRules.ifTrue(azureCondition, azure), galena);
    }

    public static MaterialRule createPrimordialCavesRules() {
        MaterialRule limestone = MaterialRules.state(ACBlockRegistry.LIMESTONE.get().defaultBlockState());
        MaterialRule grass = MaterialRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
        MaterialRule dirt = MaterialRules.state(Blocks.DIRT.defaultBlockState());
        MaterialRule packedMud = MaterialRules.state(Blocks.PACKED_MUD.defaultBlockState());
        MaterialRule dirtOrPackedMud = MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.GRAVEL, -0.12D, 0.2D), packedMud), dirt);
        MaterialCondition isUnderwater = MaterialRules.waterBlockCheck(0, 0);
        MaterialRule grassWaterChecked = MaterialRules.sequence(MaterialRules.ifTrue(isUnderwater, grass), dirtOrPackedMud);
        MaterialRule floorRules = MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), grassWaterChecked), MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, true, CaveSurface.FLOOR), dirtOrPackedMud));
        return MaterialRules.sequence(bedrock(), floorRules, createBands(15, 1, 20, Blocks.SANDSTONE.defaultBlockState()), limestone);
    }

    public static MaterialRule createToxicCavesRules() {
        MaterialRule radrock = MaterialRules.state(ACBlockRegistry.RADROCK.get().defaultBlockState());
        return MaterialRules.sequence(bedrock(), radrock);
    }

    public static MaterialRule createAbyssalChasmRules() {
        MaterialRule abyssmarine = MaterialRules.state(ACBlockRegistry.ABYSSMARINE.get().defaultBlockState());
        MaterialRule deepslate = MaterialRules.state(Blocks.DEEPSLATE.defaultBlockState());
        MaterialRule stone = MaterialRules.state(Blocks.STONE.defaultBlockState());
        MaterialCondition normalDeepslateCondition = MaterialRules.verticalGradient("deepslate", VerticalAnchor.absolute(0), VerticalAnchor.absolute(8));
        MaterialRule stoneOrDeepslate = MaterialRules.sequence(MaterialRules.ifTrue(normalDeepslateCondition, deepslate), stone);
        return MaterialRules.sequence(bedrock(), MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, true, 6, CaveSurface.FLOOR), stoneOrDeepslate), MaterialRules.ifTrue(MaterialRules.abovePreliminarySurface(), deepslate), abyssmarine);
    }

    public static MaterialRule createForlornHollowsRules() {
        MaterialRule mud = MaterialRules.state(Blocks.PACKED_MUD.defaultBlockState());
        MaterialRule guanostone = MaterialRules.state(ACBlockRegistry.GUANOSTONE.get().defaultBlockState());
        MaterialRule corpolith = MaterialRules.state(ACBlockRegistry.COPROLITH.get().defaultBlockState());
        MaterialCondition corpolithCondition = ACSurfaceRuleConditionRegistry.simplexCondition(-0.2F, 0.4F, 40, 6F, 3);
        return MaterialRules.sequence(bedrock(), MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), mud), MaterialRules.ifTrue(corpolithCondition, corpolith), guanostone);
    }

    public static MaterialRule createCandyCavityRules() {
        MaterialRule chocolate = MaterialRules.state(ACBlockRegistry.BLOCK_OF_CHOCOLATE.get().defaultBlockState());
        MaterialRule frostedChocolate = MaterialRules.state(ACBlockRegistry.BLOCK_OF_FROSTED_CHOCOLATE.get().defaultBlockState());
        MaterialRule cake = MaterialRules.state(ACBlockRegistry.CAKE_LAYER.get().defaultBlockState());
        MaterialCondition isUnderwater = MaterialRules.waterBlockCheck(0, 0);
        MaterialRule frostedChocolateWaterChecked = MaterialRules.ifTrue(isUnderwater, frostedChocolate);
        MaterialRule floorRules = MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), frostedChocolateWaterChecked), MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, true, CaveSurface.FLOOR), chocolate));
        return MaterialRules.sequence(bedrock(), floorRules, createBands(20, 2, 10, ACBlockRegistry.BLOCK_OF_CHOCOLATE.get().defaultBlockState()), cake);
    }

    private static MaterialRule bedrock() {
        MaterialRule bedrock = MaterialRules.state(Blocks.BEDROCK.defaultBlockState());
        MaterialCondition bedrockCondition = MaterialRules.verticalGradient("bedrock", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5));
        return MaterialRules.ifTrue(bedrockCondition, bedrock);
    }

    private static MaterialRule createBands(int layers, int layerThickness, int layerDistance, BlockState state) {
        MaterialRule sandstone = MaterialRules.state(state);
        MaterialRule[] ruleSources = new MaterialRule[layers];
        for (int i = 1; i <= layers; i++) {
            int yDown = i * layerDistance;
            int extra = i % 3 == 0 ? 1 : 0;
            MaterialCondition layer1 = MaterialRules.yBlockCheck(VerticalAnchor.absolute(62 - yDown), 0);
            MaterialCondition layer2 = MaterialRules.yBlockCheck(VerticalAnchor.absolute(62 + extra + layerThickness - yDown), 0);
            ruleSources[i - 1] = MaterialRules.ifTrue(layer1, MaterialRules.ifTrue(MaterialRules.not(layer2), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.ICE, -0.7D, 0.8D), sandstone)));
        }
        return MaterialRules.sequence(ruleSources);
    }

}
