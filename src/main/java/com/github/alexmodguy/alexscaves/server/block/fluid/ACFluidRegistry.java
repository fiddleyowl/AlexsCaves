package com.github.alexmodguy.alexscaves.server.block.fluid;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACFluidRegistry {
    public static final DeferredRegister<Fluid> FLUID_DEF_REG = DeferredRegister.create(Registries.FLUID, AlexsCaves.MODID);

    private static Fluid.Properties acidProperties() {
        Fluid.Properties properties = Fluid.Properties.of().bucketItem(ACItemRegistry.ACID_BUCKET.key()).explosionResistance(1).fallDistanceMultiplier(0.5F);
        properties.getExtendedProperties().lightEmission(5);
        properties.getExtendedProperties().pathType(PathType.LAVA);
        properties.getExtendedProperties().adjacentPathType(PathType.DAMAGING_IN_NEIGHBOR);
        return properties;
    }

    private static Fluid.Properties purpleSodaProperties() {
        Fluid.Properties properties = Fluid.Properties.of().bucketItem(ACItemRegistry.PURPLE_SODA_BUCKET.key()).explosionResistance(1).fallDistanceMultiplier(0.5F);
        properties.getExtendedProperties().pathType(PathType.WATER);
        properties.getExtendedProperties().adjacentPathType(PathType.WATER_BORDER);
        return properties;
    }

    public static final DeferredHolder<Fluid, FlowingFluid> ACID_FLUID_SOURCE = FLUID_DEF_REG.register("acid", () -> new AcidFluidType(acidProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> PURPLE_SODA_FLUID_SOURCE = FLUID_DEF_REG.register("purple_soda", () -> new PurpleSodaFluidType(purpleSodaProperties()));

    public static void postInit() {
        FluidInteractionRegistry.addInteraction(ACID_FLUID_SOURCE.get(), new FluidInteractionRegistry.InteractionInformation(
                Fluids.WATER,
                fluidState -> Blocks.MUD.defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(ACID_FLUID_SOURCE.get(), new FluidInteractionRegistry.InteractionInformation(
                Fluids.LAVA,
                fluidState -> ACBlockRegistry.RADROCK.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.WATER, new FluidInteractionRegistry.InteractionInformation(
                ACID_FLUID_SOURCE.get(),
                fluidState -> Blocks.MUD.defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.LAVA, new FluidInteractionRegistry.InteractionInformation(
                ACID_FLUID_SOURCE.get(),
                fluidState -> ACBlockRegistry.RADROCK.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(PURPLE_SODA_FLUID_SOURCE.get(), new FluidInteractionRegistry.InteractionInformation(
                Fluids.WATER,
                fluidState -> ACBlockRegistry.BLUE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(PURPLE_SODA_FLUID_SOURCE.get(), new FluidInteractionRegistry.InteractionInformation(
                Fluids.LAVA,
                fluidState -> ACBlockRegistry.ORANGE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(PURPLE_SODA_FLUID_SOURCE.get(), new FluidInteractionRegistry.InteractionInformation(
                ACID_FLUID_SOURCE.get(),
                fluidState -> ACBlockRegistry.GREEN_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.WATER, new FluidInteractionRegistry.InteractionInformation(
                PURPLE_SODA_FLUID_SOURCE.get(),
                fluidState -> ACBlockRegistry.BLUE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.LAVA, new FluidInteractionRegistry.InteractionInformation(
                PURPLE_SODA_FLUID_SOURCE.get(),
                fluidState -> ACBlockRegistry.ORANGE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(ACID_FLUID_SOURCE.get(), new FluidInteractionRegistry.InteractionInformation(
                PURPLE_SODA_FLUID_SOURCE.get(),
                fluidState -> ACBlockRegistry.GREEN_ROCK_CANDY.get().defaultBlockState()
        ));
    }
}
