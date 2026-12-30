package com.github.alexmodguy.alexscaves.server.recipe;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterRecipePropertiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Optional;

@EventBusSubscriber(modid = AlexsCaves.MODID)
public class ACRecipeRegistry {
    public static final DeferredRegister<RecipeType<?>> TYPE_DEF_REG = DeferredRegister.create(Registries.RECIPE_TYPE, AlexsCaves.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> DEF_REG = DeferredRegister.create(Registries.RECIPE_SERIALIZER, AlexsCaves.MODID);
    public static final ResourceKey<RecipePropertySet> NUCLEAR_FURNACE_INPUT = ResourceKey.create(RecipePropertySet.TYPE_KEY, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "nuclear_furnace_input"));

    public static final DeferredHolder<RecipeType<?>, RecipeType<NuclearFurnaceRecipe>> NUCLEAR_FURNACE_TYPE = TYPE_DEF_REG.register("nuclear_furnace", () -> new RecipeType<>() {
    });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RecipeCaveMap>> CAVE_MAP = DEF_REG.register("cave_map", () -> RecipeCaveMap.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NuclearFurnaceRecipe>> NUCLEAR_FURNACE = DEF_REG.register("nuclear_furnace", () -> NuclearFurnaceRecipe.SERIALIZER);

    @SubscribeEvent
    public static void registerRecipeProperties(RegisterRecipePropertiesEvent event) {
        event.register(NUCLEAR_FURNACE_INPUT, recipe -> recipe instanceof NuclearFurnaceRecipe nuclearFurnaceRecipe ? Optional.of(nuclearFurnaceRecipe.input()) : Optional.empty());
    }

    @SubscribeEvent
    public static void syncNuclearFurnaceRecipes(OnDatapackSyncEvent event) {
        event.sendRecipes(NUCLEAR_FURNACE_TYPE.get());
    }
}
