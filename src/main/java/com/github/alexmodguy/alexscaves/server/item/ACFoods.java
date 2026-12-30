package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import java.util.IdentityHashMap;
import java.util.Map;

public class ACFoods {
    private static final Map<FoodProperties, Consumable> CONSUMABLES = new IdentityHashMap<>();

    public static final FoodProperties TRILOCARIS_TAIL = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties TRILOCARIS_TAIL_COOKED = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.5F).build();
    public static final FoodProperties PINE_NUTS = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.175F).build();
    public static final FoodProperties DINOSAUR_NUGGETS = (new FoodProperties.Builder()).nutrition(3).saturationModifier(0.3F).build();
    public static final FoodProperties SERENE_SALAD = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.35F).build();
    public static final FoodProperties SEETHING_STEW = withEffects((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.6F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.RAGE, 2200), 1.0F));
    public static final FoodProperties PRIMORDIAL_SOUP = withEffects((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.6F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 800), 1.0F));
    public static final FoodProperties RADGILL = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.IRRADIATED, 2000), 1.0F));
    public static final FoodProperties RADGILL_COOKED = withEffects((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.3F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.IRRADIATED, 1000), 0.1F));
    public static final FoodProperties SPELUNKIE = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties SLAM = withEffects((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.5F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.STRENGTH, 400), 1.0F));
    public static final FoodProperties SOYLENT_GREEN = withConsumable((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.35F).alwaysEdible().build(), Consumables.defaultDrink().sound(SoundEvents.HONEY_DRINK).build());
    public static final FoodProperties LANTERNFISH = (new FoodProperties.Builder()).nutrition(1).saturationModifier(0.175F).build();
    public static final FoodProperties LANTERNFISH_COOKED = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties TRIPODFISH = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build();
    public static final FoodProperties TRIPODFISH_COOKED = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.34F).build();
    public static final FoodProperties SEA_PIG = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 1200), 0.7F));
    public static final FoodProperties MUSSEL_COOKED = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.3F).build();
    public static final FoodProperties DEEP_SEA_SUSHI_ROLL = (new FoodProperties.Builder()).nutrition(7).saturationModifier(0.4F).build();
    public static final FoodProperties STINKY_FISH = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.STUNNED, 100), 1.0F));
    public static final FoodProperties VESPER_WING = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 1200), 1.0F));
    public static final FoodProperties VESPER_SOUP = withEffects((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.3F).alwaysEdible().build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400), 1.0F));
    public static final FoodProperties DARKENED_APPLE = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.35F).alwaysEdible().build();

    public static final FoodProperties BLOCK_OF_CHOCOLATE = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties BLOCK_OF_FROSTING = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties SWEET_PUFF = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties CAKE_LAYER = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties COOKIE = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties COOKIE_HALF = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.05F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties DOUGH = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties LICOROOT = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 200), 0.1F));
    public static final FoodProperties LICOROOT_VINE = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 200), 0.1F));
    public static final FoodProperties SMALL_PEPPERMINT = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.15F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties LARGE_PEPPERMINT = withEffects((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.15F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties VANILLA_ICE_CREAM = withEffects((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.03F));
    public static final FoodProperties CHOCOLATE_ICE_CREAM = withEffects((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.03F));
    public static final FoodProperties SWEETBERRY_ICE_CREAM = withEffects((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.03F));
    public static final FoodProperties SUNDAE = withEffects((new FoodProperties.Builder()).nutrition(12).saturationModifier(0.35F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 400), 0.2F));
    public static final FoodProperties SPRINKLES = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GIANT_SWEETBERRY = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.2F).build();
    public static final FoodProperties CANDY_CANE = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties CANDY_CANE_POLE = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties LOLLIPOP_BUNCH = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties FROSTMINT = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties SUGAR_GLASS = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties SUNDROP = withEffects((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.05F));
    public static final FoodProperties GUMMY_RING = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.15F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties ROCK_CANDY = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties JELLY_BEAN = withConsumable((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.05F).build(), Consumables.defaultDrink().consumeSeconds(0.8F).sound(SoundEvents.GENERIC_EAT).build());
    public static final FoodProperties GINGERBREAD = withEffects((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GINGERBREAD_HALF = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GINGERBREAD_CRUMBS = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties PURPLE_SODA_BOTTLE = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), Consumables.defaultDrink().consumeSeconds(2.0F), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties SWEETISH_FISH = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GELATIN = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.25F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties HOT_CHOCOLATE_BOTTLE = withEffects((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.25F).build(), Consumables.defaultDrink().consumeSeconds(2.0F), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties PEPPERMINT_POWDER = withEffects((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties CARAMEL = withEffects((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.04F));
    public static final FoodProperties CARAMEL_APPLE = withEffects((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties GUMBALL_PILE = withEffects((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.2F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties ALEX_MEAL = withEffects((new FoodProperties.Builder()).nutrition(40).saturationModifier(5.0F).build(), Consumables.defaultFood(), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 200), 1.0F), new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 48000), 1.0F));
    public static final FoodProperties BIOME_TREAT = withConsumable((new FoodProperties.Builder()).nutrition(20).saturationModifier(0.1F).build(), Consumables.defaultDrink().sound(SoundEvents.GENERIC_EAT).build());
    public static final FoodProperties BIOME_TREAT_DONE = (new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build();

    private static FoodProperties withEffects(FoodProperties foodProperties, Consumable.Builder consumable, ConsumeEffect... effects) {
        for (ConsumeEffect effect : effects) {
            consumable.onConsume(effect);
        }
        CONSUMABLES.put(foodProperties, consumable.build());
        return foodProperties;
    }

    private static FoodProperties withConsumable(FoodProperties foodProperties, Consumable consumable) {
        CONSUMABLES.put(foodProperties, consumable);
        return foodProperties;
    }

    public static Consumable consumableFor(FoodProperties foodProperties) {
        return CONSUMABLES.getOrDefault(foodProperties, Consumables.DEFAULT_FOOD);
    }
}
