package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.*;
import com.github.alexmodguy.alexscaves.server.entity.util.AlexsCavesBoat;
import com.github.alexmodguy.alexscaves.server.entity.util.GummyColors;
import com.github.alexmodguy.alexscaves.server.item.dispenser.NuclearBombDispenseBehavior;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexthe666.citadel.server.block.LecternBooks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Mob;

public class ACItemRegistry {
    private static Map<DeferredHolder<Item, ? extends Item>, ResourceKey<Biome>> creativeTabSpawnEggMap = new LinkedHashMap<>();
    
    // Custom item rarities - uses NeoForge extensible enum system
    // Defined in ACRarityEnumParams and registered via META-INF/enumextensions.json
    // Use lazy initialization via getter methods to ensure enum extensions are applied first
    private static Rarity RARITY_DEMONIC_CACHE = null;
    private static Rarity RARITY_NUCLEAR_CACHE = null;
    private static Rarity RARITY_SWEET_CACHE = null;
    private static Rarity RARITY_RAINBOW_CACHE = null;
    
    public static Rarity getRarityDemonic() {
        if (RARITY_DEMONIC_CACHE == null) {
            RARITY_DEMONIC_CACHE = Rarity.valueOf("ALEXSCAVES_DEMONIC");
        }
        return RARITY_DEMONIC_CACHE;
    }
    
    public static Rarity getRarityNuclear() {
        if (RARITY_NUCLEAR_CACHE == null) {
            RARITY_NUCLEAR_CACHE = Rarity.valueOf("ALEXSCAVES_NUCLEAR");
        }
        return RARITY_NUCLEAR_CACHE;
    }
    
    public static Rarity getRaritySweet() {
        if (RARITY_SWEET_CACHE == null) {
            RARITY_SWEET_CACHE = Rarity.valueOf("ALEXSCAVES_SWEET");
        }
        return RARITY_SWEET_CACHE;
    }
    
    public static Rarity getRarityRainbow() {
        if (RARITY_RAINBOW_CACHE == null) {
            RARITY_RAINBOW_CACHE = Rarity.valueOf("ALEXSCAVES_RAINBOW");
        }
        return RARITY_RAINBOW_CACHE;
    }
    
    public static final ACArmorMaterial PRIMORDIAL_ARMOR_MATERIAL = new ACArmorMaterial("primordial", 20, new int[]{3, 4, 3, 2}, 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0F);
    public static final ACArmorMaterial HAZMAT_SUIT_ARMOR_MATERIAL = new ACArmorMaterial("hazmat_suit", 20, new int[]{2, 4, 5, 2}, 25, SoundEvents.ARMOR_EQUIP_IRON, 0.5F);
    public static final ACArmorMaterial DIVING_SUIT_ARMOR_MATERIAL = new ACArmorMaterial("diving_suit", 20, new int[]{2, 6, 5, 2}, 25, SoundEvents.ARMOR_EQUIP_IRON, 0.0F);
    public static final ACArmorMaterial DARKNESS_ARMOR_MATERIAL = new ACArmorMaterial("darkness", 15, new int[]{4, 5, 1, 1}, 40, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F);
    public static final ACArmorMaterial RAINBOUNCE_ARMOR_MATERIAL = new ACArmorMaterial("rainbounce", 6, new int[]{2, 2, 1, 2}, 40, SoundEvents.ARMOR_EQUIP_GENERIC, 0.0F);
    public static final ACArmorMaterial GINGERBREAD_ARMOR_MATERIAL = new ACArmorMaterial("gingerbread", 10, new int[]{2, 4, 5, 2}, 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F);
    public static final DeferredRegister.Items DEF_REG = DeferredRegister.createItems(AlexsCaves.MODID);
    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPE_DEF_REG = DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, AlexsCaves.MODID);
    public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<NuclearBombDispenseBehavior>> NUCLEAR_BOMB_DISPENSE_BEHAVIOR_TYPE = DISPENSE_BEHAVIOR_TYPE_DEF_REG.register("spawn_nuclear_bomb", () -> NuclearBombDispenseBehavior.MAP_CODEC);
    public static final ResourceKey<List<DispenseBehavior>> NUCLEAR_BOMB_DISPENSE_BEHAVIOR = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "nuclear_bomb"));
    public static final TagKey<Item> RESISTOR_SHIELD_REPAIR_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "repairs_resistor_shield"));
    public static final DeferredHolder<Item, Item> ADVANCEMENT_TAB_ICON = DEF_REG.registerItem("advancement_tab_icon", props -> new Item(props.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> CAVE_TABLET = DEF_REG.registerItem("cave_tablet", props -> new CaveInfoItem(props, true));
    public static final DeferredHolder<Item, Item> CAVE_CODEX = DEF_REG.registerItem("cave_codex", props -> new CaveInfoItem(props, false));
    public static final DeferredHolder<Item, Item> CAVE_BOOK = DEF_REG.registerItem("cave_book", CaveBookItem::new);
    public static final DeferredHolder<Item, Item> CAVE_MAP = DEF_REG.registerItem("cave_map", props -> new CaveMapItem(props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> CAVE_MAP_SPRITE = DEF_REG.registerItem("cave_map_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> CAVE_MAP_LOADING_SPRITE = DEF_REG.registerItem("cave_map_loading", props -> new Item(props));
    public static final DeferredHolder<Item, Item> CAVE_MAP_FILLED_SPRITE = DEF_REG.registerItem("cave_map_filled", props -> new Item(props));
    public static final DeferredHolder<Item, Item> RAW_SCARLET_NEODYMIUM = DEF_REG.registerItem("raw_scarlet_neodymium", props -> new Item(props));
    public static final DeferredHolder<Item, Item> RAW_AZURE_NEODYMIUM = DEF_REG.registerItem("raw_azure_neodymium", props -> new Item(props));
    public static final DeferredHolder<Item, Item> SCARLET_NEODYMIUM_INGOT = DEF_REG.registerItem("scarlet_neodymium_ingot", props -> new Item(props));
    public static final DeferredHolder<Item, Item> AZURE_NEODYMIUM_INGOT = DEF_REG.registerItem("azure_neodymium_ingot", props -> new Item(props));
    public static final DeferredHolder<Item, Item> TELECORE = DEF_REG.registerItem("telecore", props -> new Item(props));
    public static final DeferredHolder<Item, Item> NOTOR_COMPONENT = DEF_REG.registerItem("notor_gizmo", props -> new Item(props));
    public static final DeferredHolder<Item, Item> HEAVYWEIGHT = DEF_REG.registerItem("heavyweight", props -> new Item(props));
    public static final DeferredHolder<Item, Item> FERROUSLIME_BALL = DEF_REG.registerItem("ferrouslime_ball", props -> new Item(props));
    public static final DeferredHolder<Item, Item> QUARRY_SMASHER = DEF_REG.registerItem("quarry_smasher", props -> new QuarrySmasherItem(props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> HOLOCODER = DEF_REG.registerItem("holocoder", props -> new HolocoderItem(props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEEKING_ARROW = DEF_REG.registerItem("seeking_arrow", SeekingArrowItem::new);
    public static final DeferredHolder<Item, Item> GALENA_GAUNTLET = DEF_REG.registerItem("galena_gauntlet", GalenaGauntletItem::new);
    public static final DeferredHolder<Item, Item> RESISTOR_SHIELD = DEF_REG.registerItem("resistor_shield", ResistorShieldItem::new);
    public static final DeferredHolder<Item, Item> POLARITY_ARMOR_TRIM_SMITHING_TEMPLATE = DEF_REG.registerItem("polarity_armor_trim_smithing_template", props -> SmithingTemplateItem.createArmorTrimTemplate(props));
    public static final DeferredHolder<Item, Item> PEWEN_DOOR = DEF_REG.registerItem("pewen_door", props -> new DoubleHighBlockItem(ACBlockRegistry.PEWEN_DOOR.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> PEWEN_SIGN = DEF_REG.registerItem("pewen_sign", props -> new StandingAndWallBlockItem(ACBlockRegistry.PEWEN_SIGN.get(), ACBlockRegistry.PEWEN_WALL_SIGN.get(), Direction.DOWN, props.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> PEWEN_HANGING_SIGN = DEF_REG.registerItem("pewen_hanging_sign", props -> new HangingSignItem(ACBlockRegistry.PEWEN_HANGING_SIGN.get(), ACBlockRegistry.PEWEN_WALL_HANGING_SIGN.get(), props.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> PEWEN_BOAT = DEF_REG.registerItem("pewen_boat", props -> new CaveBoatItem(false, AlexsCavesBoat.Type.PEWEN, props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> PEWEN_CHEST_BOAT = DEF_REG.registerItem("pewen_chest_boat", props -> new CaveBoatItem(true, AlexsCavesBoat.Type.PEWEN, props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> TRILOCARIS_BUCKET = DEF_REG.registerItem("trilocaris_bucket", props -> new ModFishBucketItem(ACEntityRegistry.TRILOCARIS, () -> Fluids.WATER, props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> TRILOCARIS_TAIL = DEF_REG.registerItem("trilocaris_tail", props -> new Item(props.food(ACFoods.TRILOCARIS_TAIL)));
    public static final DeferredHolder<Item, Item> COOKED_TRILOCARIS_TAIL = DEF_REG.registerItem("cooked_trilocaris_tail", props -> new Item(props.food(ACFoods.TRILOCARIS_TAIL_COOKED)));
    public static final DeferredHolder<Item, Item> PINE_NUTS = DEF_REG.registerItem("pine_nuts", props -> new Item(props.food(ACFoods.PINE_NUTS).compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM)));
    public static final DeferredHolder<Item, Item> PEWEN_SAP = DEF_REG.registerItem("pewen_sap", props -> new Item(props.compostable(ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "compostable/chance_20")))));
    public static final DeferredHolder<Item, Item> AMBER_CURIOSITY = DEF_REG.registerItem("amber_curiosity", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DINOSAUR_NUGGET = DEF_REG.registerItem("dinosaur_nugget", props -> new Item(props.food(ACFoods.DINOSAUR_NUGGETS)));
    public static final DeferredHolder<Item, Item> SERENE_SALAD = DEF_REG.registerItem("serene_salad", props -> new PrehistoricMixtureItem(props.stacksTo(1).food(ACFoods.SERENE_SALAD)));
    public static final DeferredHolder<Item, Item> SEETHING_STEW = DEF_REG.registerItem("seething_stew", props -> new PrehistoricMixtureItem(props.stacksTo(1).food(ACFoods.SEETHING_STEW, ACFoods.consumableFor(ACFoods.SEETHING_STEW))));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_SOUP = DEF_REG.registerItem("primordial_soup", props -> new PrehistoricMixtureItem(props.stacksTo(1).food(ACFoods.PRIMORDIAL_SOUP, ACFoods.consumableFor(ACFoods.PRIMORDIAL_SOUP))));
    public static final DeferredHolder<Item, Item> TOUGH_HIDE = DEF_REG.registerItem("tough_hide", props -> new Item(props));
    public static final DeferredHolder<Item, Item> HEAVY_BONE = DEF_REG.registerItem("heavy_bone", props -> new Item(props.stacksTo(16)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_CLUB = DEF_REG.registerItem("primitive_club", props -> new PrimitiveClubItem(props.durability(120).enchantable(1).repairable(HEAVY_BONE.get())));
    public static final DeferredHolder<Item, Item> PRIMITIVE_CLUB_SPRITE = DEF_REG.registerItem("primitive_club_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_HELMET = DEF_REG.registerItem("primordial_helmet", properties -> new PrimordialArmorItem(properties, PRIMORDIAL_ARMOR_MATERIAL, ArmorType.HELMET));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_TUNIC = DEF_REG.registerItem("primordial_tunic", properties -> new PrimordialArmorItem(properties, PRIMORDIAL_ARMOR_MATERIAL, ArmorType.CHESTPLATE));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_PANTS = DEF_REG.registerItem("primordial_pants", properties -> new PrimordialArmorItem(properties, PRIMORDIAL_ARMOR_MATERIAL, ArmorType.LEGGINGS));
    public static final DeferredHolder<Item, Item> LIMESTONE_SPEAR = DEF_REG.registerItem("limestone_spear", props -> new LimestoneSpearItem(props.stacksTo(16)));
    public static final DeferredHolder<Item, Item> LIMESTONE_SPEAR_SPRITE = DEF_REG.registerItem("limestone_spear_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> OMINOUS_CATALYST = DEF_REG.registerItem("ominous_catalyst", props -> new Item(props.rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredHolder<Item, Item> TECTONIC_SHARD = DEF_REG.registerItem("tectonic_shard", props -> new Item(props.rarity(getRarityDemonic()).fireResistant()));
    public static final DeferredHolder<Item, Item> EXTINCTION_SPEAR = DEF_REG.registerItem("extinction_spear", props -> new ExtinctionSpearItem(props.durability(1300).rarity(getRarityDemonic()).fireResistant().enchantable(1).repairable(TECTONIC_SHARD.get())));
    public static final DeferredHolder<Item, Item> EXTINCTION_SPEAR_SPRITE = DEF_REG.registerItem("extinction_spear_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DINOSAUR_POTTERY_SHERD = DEF_REG.registerItem("dinosaur_pottery_sherd", props -> new Item(props));
    public static final DeferredHolder<Item, Item> FOOTPRINT_POTTERY_SHERD = DEF_REG.registerItem("footprint_pottery_sherd", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DINOSAUR_TRAIN = DEF_REG.registerItem("dinosaur_train", props -> new Item(props.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> ACID_BUCKET = DEF_REG.registerItem("acid_bucket", props -> new BucketItem(ACFluidRegistry.ACID_FLUID_SOURCE.get(), props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> RADGILL_BUCKET = DEF_REG.registerItem("radgill_bucket", props -> new ModFishBucketItem(ACEntityRegistry.RADGILL, ACFluidRegistry.ACID_FLUID_SOURCE::get, props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> RADGILL = DEF_REG.registerItem("radgill", props -> new Item(props.food(ACFoods.RADGILL, ACFoods.consumableFor(ACFoods.RADGILL))));
    public static final DeferredHolder<Item, Item> COOKED_RADGILL = DEF_REG.registerItem("cooked_radgill", props -> new Item(props.food(ACFoods.RADGILL_COOKED, ACFoods.consumableFor(ACFoods.RADGILL_COOKED))));
    public static final DeferredHolder<Item, Item> URANIUM = DEF_REG.registerItem("uranium", props -> new RadioactiveItem(props, 0.001F));
    public static final DeferredHolder<Item, Item> URANIUM_SHARD = DEF_REG.registerItem("uranium_shard", props -> new RadioactiveItem(props, 0.001F));
    public static final DeferredHolder<Item, Item> SULFUR_DUST = DEF_REG.registerItem("sulfur_dust", props -> new Item(props));
    public static final DeferredHolder<Item, Item> RADON_BOTTLE = DEF_REG.registerItem("radon_bottle", props -> new Item(props.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)));
    public static final DeferredHolder<Item, Item> CINDER_BRICK = DEF_REG.registerItem("cinder_brick", props -> new ThrownProjectileItem(props.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE), player -> new CinderBrickEntity(player.level(), player), (level, x, y, z) -> new CinderBrickEntity(level, x, y, z), -20.0F, 0.65F, 0.9F));
    public static final DeferredHolder<Item, Item> SPELUNKIE = DEF_REG.registerItem("spelunkie", props -> new RadiationRemovingFoodItem(props.food(ACFoods.SPELUNKIE)));
    public static final DeferredHolder<Item, Item> SLAM = DEF_REG.registerItem("slam", props -> new RadiationRemovingFoodItem(props.food(ACFoods.SLAM, ACFoods.consumableFor(ACFoods.SLAM))));
    public static final DeferredHolder<Item, Item> GREEN_SOYLENT = DEF_REG.registerItem("green_soylent", props -> new RadiationRemovingFoodItem(props.food(ACFoods.SOYLENT_GREEN, ACFoods.consumableFor(ACFoods.SOYLENT_GREEN))));
    public static final DeferredHolder<Item, Item> TOXIC_PASTE = DEF_REG.registerItem("toxic_paste", props -> new Item(props));
    public static final DeferredHolder<Item, Item> POLYMER_PLATE = DEF_REG.registerItem("polymer_plate", props -> new Item(props));
    public static final DeferredHolder<Item, Item> HAZMAT_MASK = DEF_REG.registerItem("hazmat_mask", properties -> new HazmatArmorItem(properties, HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.HELMET));
    public static final DeferredHolder<Item, Item> HAZMAT_CHESTPLATE = DEF_REG.registerItem("hazmat_chestplate", properties -> new HazmatArmorItem(properties, HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.CHESTPLATE));
    public static final DeferredHolder<Item, Item> HAZMAT_LEGGINGS = DEF_REG.registerItem("hazmat_leggings", properties -> new HazmatArmorItem(properties, HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.LEGGINGS));
    public static final DeferredHolder<Item, Item> HAZMAT_BOOTS = DEF_REG.registerItem("hazmat_boots", properties -> new HazmatArmorItem(properties, HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.BOOTS));
    public static final DeferredHolder<Item, Item> FISSILE_CORE = DEF_REG.registerItem("fissile_core", props -> new RadioactiveItem(props.rarity(Rarity.UNCOMMON), 0.001F));
    public static final DeferredHolder<Item, Item> CHARRED_REMNANT = DEF_REG.registerItem("charred_remnant", props -> new RadioactiveItem(props, 0.0005F));
    public static final DeferredHolder<Item, Item> REMOTE_DETONATOR = DEF_REG.registerItem("remote_detonator", RemoteDetonatorItem::new);
    public static final DeferredHolder<Item, Item> RAYGUN = DEF_REG.registerItem("raygun", RaygunItem::new);
    public static final DeferredHolder<Item, Item> MUSIC_DISC_FUSION_FRAGMENT = DEF_REG.registerItem("disc_fragment_fusion", props -> new DiscFragmentItem(props));
    // Music discs - in 1.21+, use jukeboxPlayable component in item properties
    // The jukebox songs are data-driven and defined in data/alexscaves/jukebox_song/
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_FUSION = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "fusion"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_FUSION = DEF_REG.registerItem("music_disc_fusion", props -> new Item(props.stacksTo(1).rarity(getRarityNuclear()).jukeboxPlayable(JUKEBOX_SONG_FUSION)));
    public static final DeferredHolder<Item, Item> LANTERNFISH_BUCKET = DEF_REG.registerItem("lanternfish_bucket", props -> new ModFishBucketItem(ACEntityRegistry.LANTERNFISH, () -> Fluids.WATER, props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> LANTERNFISH = DEF_REG.registerItem("lanternfish", props -> new Item(props.food(ACFoods.LANTERNFISH)));
    public static final DeferredHolder<Item, Item> COOKED_LANTERNFISH = DEF_REG.registerItem("cooked_lanternfish", props -> new Item(props.food(ACFoods.LANTERNFISH_COOKED)));
    public static final DeferredHolder<Item, Item> TRIPODFISH_BUCKET = DEF_REG.registerItem("tripodfish_bucket", props -> new ModFishBucketItem(ACEntityRegistry.TRIPODFISH, () -> Fluids.WATER, props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> TRIPODFISH = DEF_REG.registerItem("tripodfish", props -> new Item(props.food(ACFoods.TRIPODFISH)));
    public static final DeferredHolder<Item, Item> COOKED_TRIPODFISH = DEF_REG.registerItem("cooked_tripodfish", props -> new Item(props.food(ACFoods.TRIPODFISH_COOKED)));
    public static final DeferredHolder<Item, Item> SEA_PIG_BUCKET = DEF_REG.registerItem("sea_pig_bucket", props -> new ModFishBucketItem(ACEntityRegistry.SEA_PIG, () -> Fluids.WATER, props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> SEA_PIG = DEF_REG.registerItem("sea_pig", props -> new Item(props.food(ACFoods.SEA_PIG, ACFoods.consumableFor(ACFoods.SEA_PIG))));
    public static final DeferredHolder<Item, Item> MARINE_SNOW = DEF_REG.registerItem("marine_snow", MarineSnowItem::new);
    public static final DeferredHolder<Item, Item> GOSSAMER_WORM_BUCKET = DEF_REG.registerItem("gossamer_worm_bucket", props -> new ModFishBucketItem(ACEntityRegistry.GOSSAMER_WORM, () -> Fluids.WATER, props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> BIOLUMINESSCENCE = DEF_REG.registerItem("bioluminesscence", props -> new Item(props));
    public static final DeferredHolder<Item, Item> PEARL = DEF_REG.registerItem("pearl", props -> new Item(props));
    public static final DeferredHolder<Item, Item> COOKED_MUSSEL = DEF_REG.registerItem("cooked_mussel", props -> new Item(props.food(ACFoods.MUSSEL_COOKED)));
    public static final DeferredHolder<Item, Item> DEEP_SEA_SUSHI_ROLL = DEF_REG.registerItem("deep_sea_sushi_roll", props -> new Item(props.food(ACFoods.DEEP_SEA_SUSHI_ROLL)));
    public static final DeferredHolder<Item, Item> SEA_GLASS_SHARDS = DEF_REG.registerItem("sea_glass_shards", props -> new Item(props));
    public static final DeferredHolder<Item, Item> SUBMARINE = DEF_REG.registerItem("submarine", props -> new SubmarineItem(props.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> DIVING_HELMET = DEF_REG.registerItem("diving_helmet", properties -> new DivingArmorItem(properties, DIVING_SUIT_ARMOR_MATERIAL, ArmorType.HELMET));
    public static final DeferredHolder<Item, Item> DIVING_CHESTPLATE = DEF_REG.registerItem("diving_chestplate", properties -> new DivingArmorItem(properties, DIVING_SUIT_ARMOR_MATERIAL, ArmorType.CHESTPLATE));
    public static final DeferredHolder<Item, Item> DIVING_LEGGINGS = DEF_REG.registerItem("diving_leggings", properties -> new DivingArmorItem(properties, DIVING_SUIT_ARMOR_MATERIAL, ArmorType.LEGGINGS));
    public static final DeferredHolder<Item, Item> DIVING_BOOTS = DEF_REG.registerItem("diving_boots", properties -> new DivingArmorItem(properties, DIVING_SUIT_ARMOR_MATERIAL, ArmorType.BOOTS));
    public static final DeferredHolder<Item, Item> FLOATER = DEF_REG.registerItem("floater", FloaterItem::new);
    public static final DeferredHolder<Item, Item> GAZING_PEARL = DEF_REG.registerItem("gazing_pearl", GazingPearlItem::new);
    public static final DeferredHolder<Item, Item> INK_BOMB = DEF_REG.registerItem("ink_bomb", props -> new InkBombItem(props.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE), false));
    public static final DeferredHolder<Item, Item> GLOW_INK_BOMB = DEF_REG.registerItem("glow_ink_bomb", props -> new InkBombItem(props.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE), true));
    public static final DeferredHolder<Item, Item> MAGIC_CONCH = DEF_REG.registerItem("magic_conch", props -> new MagicConchItem(props.durability(5).rarity(Rarity.UNCOMMON).enchantable(1)));
    public static final DeferredHolder<Item, Item> SEA_STAFF = DEF_REG.registerItem("sea_staff", props -> new SeaStaffItem(props.durability(850).rarity(Rarity.UNCOMMON).enchantable(1)));
    public static final DeferredHolder<Item, Item> SEA_STAFF_SPRITE = DEF_REG.registerItem("sea_staff_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> ORTHOLANCE = DEF_REG.registerItem("ortholance", props -> new OrtholanceItem(props.durability(340).rarity(Rarity.UNCOMMON).enchantable(1)));
    public static final DeferredHolder<Item, Item> ORTHOLANCE_SPRITE = DEF_REG.registerItem("ortholance_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DEPTH_CHARGE = DEF_REG.registerItem("depth_charge", props -> new ThrownProjectileItem(props, player -> new DepthChargeEntity(player.level(), player), (level, x, y, z) -> new DepthChargeEntity(level, x, y, z), -10.0F, 0.65F, 1.5F));
    public static final DeferredHolder<Item, Item> GUARDIAN_POTTERY_SHERD = DEF_REG.registerItem("guardian_pottery_sherd", props -> new Item(props));
    public static final DeferredHolder<Item, Item> HERO_POTTERY_SHERD = DEF_REG.registerItem("hero_pottery_sherd", props -> new Item(props));
    public static final DeferredHolder<Item, Item> BIOLUMINESCENT_TORCH = DEF_REG.registerItem("bioluminescent_torch", props -> new StandingAndWallBlockItem(ACBlockRegistry.BIOLUMINESCENT_TORCH.get(), ACBlockRegistry.BIOLUMINESCENT_WALL_TORCH.get(), Direction.DOWN, props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> GAME_CONTROLLER = DEF_REG.registerItem("game_controller", props -> new Item(props.rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> STINKY_FISH = DEF_REG.registerItem("stinky_fish", props -> new Item(props.rarity(Rarity.RARE).food(ACFoods.STINKY_FISH, ACFoods.consumableFor(ACFoods.STINKY_FISH))));
    public static final DeferredHolder<Item, Item> IMMORTAL_EMBRYO = DEF_REG.registerItem("immortal_embryo", props -> new Item(props.rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> GUANO = DEF_REG.registerItem("guano", props -> new ThrownProjectileItem(props.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE), player -> new GuanoEntity(player.level(), player), (level, x, y, z) -> new GuanoEntity(level, x, y, z), 0.0F, 1.0F, 1.0F));
    public static final DeferredHolder<Item, Item> MOTH_DUST = DEF_REG.registerItem("moth_dust", MothDustItem::new);
    public static final DeferredHolder<Item, Item> FERTILIZER = DEF_REG.registerItem("fertilizer", FertilizerItem::new);
    public static final DeferredHolder<Item, Item> DARK_TATTERS = DEF_REG.registerItem("dark_tatters", props -> new Item(props));
    public static final DeferredHolder<Item, Item> OCCULT_GEM = DEF_REG.registerItem("occult_gem", OccultGemItem::new);
    public static final DeferredHolder<Item, Item> TOTEM_OF_POSSESSION = DEF_REG.registerItem("totem_of_possession", TotemOfPossessionItem::new);
    public static final DeferredHolder<Item, Item> DESOLATE_DAGGER = DEF_REG.registerItem("desolate_dagger", DesolateDaggerItem::new);
    public static final DeferredHolder<Item, Item> CORRODENT_TEETH = DEF_REG.registerItem("corrodent_teeth", props -> new Item(props));
    public static final DeferredHolder<Item, Item> BURROWING_ARROW = DEF_REG.registerItem("burrowing_arrow", BurrowingArrowItem::new);
    public static final DeferredHolder<Item, Item> VESPER_WING = DEF_REG.registerItem("vesper_wing", props -> new Item(props.food(ACFoods.VESPER_WING, ACFoods.consumableFor(ACFoods.VESPER_WING))));
    public static final DeferredHolder<Item, Item> VESPER_STEW = DEF_REG.registerItem("vesper_stew", props -> new Item(props.food(ACFoods.VESPER_SOUP, ACFoods.consumableFor(ACFoods.VESPER_SOUP)).usingConvertsTo(Items.BOWL).stacksTo(1)));
    public static final DeferredHolder<Item, Item> PURE_DARKNESS = DEF_REG.registerItem("pure_darkness", props -> new Item(props.rarity(getRarityDemonic())));
    public static final DeferredHolder<Item, Item> SHADOW_SILK = DEF_REG.registerItem("shadow_silk", props -> new Item(props));
    public static final DeferredHolder<Item, Item> HOOD_OF_DARKNESS = DEF_REG.registerItem("hood_of_darkness", properties -> new DarknessArmorItem(properties, DARKNESS_ARMOR_MATERIAL, ArmorType.HELMET));
    public static final DeferredHolder<Item, Item> CLOAK_OF_DARKNESS = DEF_REG.registerItem("cloak_of_darkness", properties -> new DarknessArmorItem(properties, DARKNESS_ARMOR_MATERIAL, ArmorType.CHESTPLATE));
    public static final DeferredHolder<Item, Item> DARKENED_APPLE = DEF_REG.registerItem("darkened_apple", DarkenedAppleItem::new);
    public static final DeferredHolder<Item, Item> DREADBOW = DEF_REG.registerItem("dreadbow", DreadbowItem::new);
    public static final DeferredHolder<Item, Item> DREADBOW_SPRITE = DEF_REG.registerItem("dreadbow_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DREADBOW_PULLING_0_SPRITE = DEF_REG.registerItem("dreadbow_pulling_0_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DREADBOW_PULLING_1_SPRITE = DEF_REG.registerItem("dreadbow_pulling_1_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> DREADBOW_PULLING_2_SPRITE = DEF_REG.registerItem("dreadbow_pulling_2_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> THORNWOOD_DOOR = DEF_REG.registerItem("thornwood_door", props -> new DoubleHighBlockItem(ACBlockRegistry.THORNWOOD_DOOR.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> THORNWOOD_SIGN = DEF_REG.registerItem("thornwood_sign", props -> new StandingAndWallBlockItem(ACBlockRegistry.THORNWOOD_SIGN.get(), ACBlockRegistry.THORNWOOD_WALL_SIGN.get(), Direction.DOWN, props.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> THORNWOOD_HANGING_SIGN = DEF_REG.registerItem("thornwood_hanging_sign", props -> new HangingSignItem(ACBlockRegistry.THORNWOOD_HANGING_SIGN.get(), ACBlockRegistry.THORNWOOD_WALL_HANGING_SIGN.get(), props.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> THORNWOOD_BOAT = DEF_REG.registerItem("thornwood_boat", props -> new CaveBoatItem(false, AlexsCavesBoat.Type.THORNWOOD, props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> THORNWOOD_CHEST_BOAT = DEF_REG.registerItem("thornwood_chest_boat", props -> new CaveBoatItem(true, AlexsCavesBoat.Type.THORNWOOD, props.stacksTo(1)));
    public static final DeferredHolder<Item, Item> PURPLE_SODA_BUCKET = DEF_REG.registerItem("purple_soda_bucket", props -> new BucketItem(ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE.get(), props.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET)));
    public static final DeferredHolder<Item, Item> PURPLE_SODA_BOTTLE = DEF_REG.registerItem("purple_soda_bottle", props -> new DrinkableBottledItem(props.stacksTo(16).food(ACFoods.PURPLE_SODA_BOTTLE, ACFoods.consumableFor(ACFoods.PURPLE_SODA_BOTTLE))));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_RED_BUCKET = DEF_REG.registerItem("sweetish_fish_red_bucket", props -> new SweetishFishBucketItem(GummyColors.RED, props));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_GREEN_BUCKET = DEF_REG.registerItem("sweetish_fish_green_bucket", props -> new SweetishFishBucketItem(GummyColors.GREEN, props));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_BLUE_BUCKET = DEF_REG.registerItem("sweetish_fish_blue_bucket", props -> new SweetishFishBucketItem(GummyColors.BLUE, props));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_YELLOW_BUCKET = DEF_REG.registerItem("sweetish_fish_yellow_bucket", props -> new SweetishFishBucketItem(GummyColors.YELLOW, props));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_PINK_BUCKET = DEF_REG.registerItem("sweetish_fish_pink_bucket", props -> new SweetishFishBucketItem(GummyColors.PINK, props));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_RED = DEF_REG.registerItem("sweetish_fish_red", props -> new Item(props.food(ACFoods.SWEETISH_FISH, ACFoods.consumableFor(ACFoods.SWEETISH_FISH))));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_GREEN = DEF_REG.registerItem("sweetish_fish_green", props -> new Item(props.food(ACFoods.SWEETISH_FISH, ACFoods.consumableFor(ACFoods.SWEETISH_FISH))));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_BLUE = DEF_REG.registerItem("sweetish_fish_blue", props -> new Item(props.food(ACFoods.SWEETISH_FISH, ACFoods.consumableFor(ACFoods.SWEETISH_FISH))));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_YELLOW = DEF_REG.registerItem("sweetish_fish_yellow", props -> new Item(props.food(ACFoods.SWEETISH_FISH, ACFoods.consumableFor(ACFoods.SWEETISH_FISH))));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_PINK = DEF_REG.registerItem("sweetish_fish_pink", props -> new Item(props.food(ACFoods.SWEETISH_FISH, ACFoods.consumableFor(ACFoods.SWEETISH_FISH))));
    public static final DeferredHolder<Item, Item> GELATIN_RED = DEF_REG.registerItem("gelatin_red", props -> new Item(props.food(ACFoods.GELATIN, ACFoods.consumableFor(ACFoods.GELATIN))));
    public static final DeferredHolder<Item, Item> GELATIN_GREEN = DEF_REG.registerItem("gelatin_green", props -> new Item(props.food(ACFoods.GELATIN, ACFoods.consumableFor(ACFoods.GELATIN))));
    public static final DeferredHolder<Item, Item> GELATIN_BLUE = DEF_REG.registerItem("gelatin_blue", props -> new Item(props.food(ACFoods.GELATIN, ACFoods.consumableFor(ACFoods.GELATIN))));
    public static final DeferredHolder<Item, Item> GELATIN_YELLOW = DEF_REG.registerItem("gelatin_yellow", props -> new Item(props.food(ACFoods.GELATIN, ACFoods.consumableFor(ACFoods.GELATIN))));
    public static final DeferredHolder<Item, Item> GELATIN_PINK = DEF_REG.registerItem("gelatin_pink", props -> new Item(props.food(ACFoods.GELATIN, ACFoods.consumableFor(ACFoods.GELATIN))));
    public static final DeferredHolder<Item, Item> HOT_CHOCOLATE_BOTTLE = DEF_REG.registerItem("hot_chocolate_bottle", HotChocolateBottleItem::new);
    public static final DeferredHolder<Item, Item> VANILLA_ICE_CREAM_SCOOP = DEF_REG.registerItem("vanilla_ice_cream_scoop", props -> new ThrownProjectileItem(props, player -> new ThrownIceCreamScoopEntity(player.level(), player), (level, x, y, z) -> new ThrownIceCreamScoopEntity(level, x, y, z), -10.0F, 1.0F, 0.2F));
    public static final DeferredHolder<Item, Item> CHOCOLATE_ICE_CREAM_SCOOP = DEF_REG.registerItem("chocolate_ice_cream_scoop", props -> new ThrownProjectileItem(props, player -> new ThrownIceCreamScoopEntity(player.level(), player), (level, x, y, z) -> new ThrownIceCreamScoopEntity(level, x, y, z), -10.0F, 1.0F, 0.2F));
    public static final DeferredHolder<Item, Item> SWEETBERRY_ICE_CREAM_SCOOP = DEF_REG.registerItem("sweetberry_ice_cream_scoop", props -> new ThrownProjectileItem(props, player -> new ThrownIceCreamScoopEntity(player.level(), player), (level, x, y, z) -> new ThrownIceCreamScoopEntity(level, x, y, z), -10.0F, 1.0F, 0.2F));
    public static final DeferredHolder<Item, Item> SUNDAE = DEF_REG.registerItem("sundae", props -> new Item(props.food(ACFoods.SUNDAE, ACFoods.consumableFor(ACFoods.SUNDAE)).usingConvertsTo(Items.BOWL).rarity(getRaritySweet()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> SHARPENED_CANDY_CANE = DEF_REG.registerItem("sharpened_candy_cane", props -> new SharpenedCandyCaneItem(props.food(ACFoods.CANDY_CANE, ACFoods.consumableFor(ACFoods.CANDY_CANE))));
    public static final DeferredHolder<Item, Item> PEPPERMINT_POWDER = DEF_REG.registerItem("peppermint_powder", props -> new Item(props.food(ACFoods.PEPPERMINT_POWDER, ACFoods.consumableFor(ACFoods.PEPPERMINT_POWDER))));
    public static final DeferredHolder<Item, Item> RAINBOUNCE_BOOTS = DEF_REG.registerItem("rainbounce_boots", properties -> new RainbounceBootsItem(properties, RAINBOUNCE_ARMOR_MATERIAL));
    public static final DeferredHolder<Item, Item> GUMBALL_PILE = DEF_REG.registerItem("gumball_pile", props -> new Item(props.food(ACFoods.GUMBALL_PILE, ACFoods.consumableFor(ACFoods.GUMBALL_PILE))));
    public static final DeferredHolder<Item, Item> SHOT_GUM = DEF_REG.registerItem("shot_gum", ShotGumItem::new);
    public static final DeferredHolder<Item, Item> CARAMEL = DEF_REG.registerItem("caramel", props -> new Item(props.food(ACFoods.CARAMEL, ACFoods.consumableFor(ACFoods.CARAMEL))));
    public static final DeferredHolder<Item, Item> CARAMEL_APPLE = DEF_REG.registerItem("caramel_apple", props -> new Item(props.food(ACFoods.CARAMEL_APPLE, ACFoods.consumableFor(ACFoods.CARAMEL_APPLE))));
    public static final DeferredHolder<Item, Item> CANDY_CANE_HOOK = DEF_REG.registerItem("candy_cane_hook", CandyCaneHookItem::new);
    public static final DeferredHolder<Item, Item> SWEET_TOOTH = DEF_REG.registerItem("sweet_tooth", props -> new Item(props.rarity(getRaritySweet())));
    public static final DeferredHolder<Item, Item> RADIANT_ESSENCE = DEF_REG.registerItem("radiant_essence", RadiantEssenceItem::new);
    public static final DeferredHolder<Item, Item> LICOWITCH_RADIANT_ESSENCE = DEF_REG.registerItem("licowitch_radiant_essence", RadiantEssenceItem::new);
    public static final DeferredHolder<Item, Item> SACK_OF_SATING = DEF_REG.registerItem("sack_of_sating", SackOfSatingItem::new);
    public static final DeferredHolder<Item, Item> SUGAR_STAFF = DEF_REG.registerItem("sugar_staff", props -> new SugarStaffItem(props.durability(100).rarity(Rarity.UNCOMMON).enchantable(1)));
    public static final DeferredHolder<Item, Item> SUGAR_STAFF_SPRITE = DEF_REG.registerItem("sugar_staff_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> GINGERBREAD_CRUMBS = DEF_REG.registerItem("gingerbread_crumbs", props -> new Item(props.food(ACFoods.GINGERBREAD_CRUMBS, ACFoods.consumableFor(ACFoods.GINGERBREAD_CRUMBS))));
    public static final DeferredHolder<Item, Item> GINGERBREAD_HELMET = DEF_REG.registerItem("gingerbread_helmet", properties -> new GingerbreadArmorItem(properties, GINGERBREAD_ARMOR_MATERIAL, ArmorType.HELMET));
    public static final DeferredHolder<Item, Item> GINGERBREAD_CHESTPLATE = DEF_REG.registerItem("gingerbread_chestplate", properties -> new GingerbreadArmorItem(properties, GINGERBREAD_ARMOR_MATERIAL, ArmorType.CHESTPLATE));
    public static final DeferredHolder<Item, Item> GINGERBREAD_LEGGINGS = DEF_REG.registerItem("gingerbread_leggings", properties -> new GingerbreadArmorItem(properties, GINGERBREAD_ARMOR_MATERIAL, ArmorType.LEGGINGS));
    public static final DeferredHolder<Item, Item> GINGERBREAD_BOOTS = DEF_REG.registerItem("gingerbread_boots", properties -> new GingerbreadArmorItem(properties, GINGERBREAD_ARMOR_MATERIAL, ArmorType.BOOTS));
    public static final DeferredHolder<Item, Item> PURPLE_SODA_BOTTLE_ROCKET = DEF_REG.registerItem("purple_soda_bottle_rocket", SodaBottleRocketItem::new);
    public static final DeferredHolder<Item, Item> FROSTMINT_SPEAR = DEF_REG.registerItem("frostmint_spear", props -> new FrostmintSpearItem(props.stacksTo(16)));
    public static final DeferredHolder<Item, Item> FROSTMINT_SPEAR_SPRITE = DEF_REG.registerItem("frostmint_spear_inventory", props -> new Item(props));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_TASTY_FRAGMENT = DEF_REG.registerItem("disc_fragment_tasty", props -> new DiscFragmentItem(props));
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_TASTY = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "tasty"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_TASTY = DEF_REG.registerItem("music_disc_tasty", props -> new Item(props.stacksTo(1).rarity(getRaritySweet()).jukeboxPlayable(JUKEBOX_SONG_TASTY)));
    public static final DeferredHolder<Item, Item> ALEX_MEAL = DEF_REG.registerItem("alex_meal", AlexMealItem::new);
    public static final DeferredHolder<Item, Item> BIOME_TREAT = DEF_REG.registerItem("biome_treat", BiomeTreatItem::new);
    public static final DeferredHolder<Item, Item> JELLY_BEAN = DEF_REG.registerItem("jelly_bean", JellyBeanItem::new);

    static {
        spawnEgg("teletor", ACEntityRegistry.TELETOR, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("magnetron", ACEntityRegistry.MAGNETRON, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("boundroid", ACEntityRegistry.BOUNDROID, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("ferrouslime", ACEntityRegistry.FERROUSLIME, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("notor", ACEntityRegistry.NOTOR, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("subterranodon", ACEntityRegistry.SUBTERRANODON, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("vallumraptor", ACEntityRegistry.VALLUMRAPTOR, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("grottoceratops", ACEntityRegistry.GROTTOCERATOPS, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("trilocaris", ACEntityRegistry.TRILOCARIS, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("tremorsaurus", ACEntityRegistry.TREMORSAURUS, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("relicheirus", ACEntityRegistry.RELICHEIRUS, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("luxtructosaurus", ACEntityRegistry.LUXTRUCTOSAURUS, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("atlatitan", ACEntityRegistry.ATLATITAN, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("nucleeper", ACEntityRegistry.NUCLEEPER, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("radgill", ACEntityRegistry.RADGILL, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("brainiac", ACEntityRegistry.BRAINIAC, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("gammaroach", ACEntityRegistry.GAMMAROACH, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("raycat", ACEntityRegistry.RAYCAT, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("tremorzilla", ACEntityRegistry.TREMORZILLA, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("lanternfish", ACEntityRegistry.LANTERNFISH, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("sea_pig", ACEntityRegistry.SEA_PIG, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("hullbreaker", ACEntityRegistry.HULLBREAKER, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("gossamer_worm", ACEntityRegistry.GOSSAMER_WORM, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("tripodfish", ACEntityRegistry.TRIPODFISH, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("deep_one", ACEntityRegistry.DEEP_ONE, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("deep_one_knight", ACEntityRegistry.DEEP_ONE_KNIGHT, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("deep_one_mage", ACEntityRegistry.DEEP_ONE_MAGE, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("mine_guardian", ACEntityRegistry.MINE_GUARDIAN, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("gloomoth", ACEntityRegistry.GLOOMOTH, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("underzealot", ACEntityRegistry.UNDERZEALOT, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("watcher", ACEntityRegistry.WATCHER, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("corrodent", ACEntityRegistry.CORRODENT, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("vesper", ACEntityRegistry.VESPER, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("forsaken", ACEntityRegistry.FORSAKEN, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("sweetish_fish", ACEntityRegistry.SWEETISH_FISH, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("caniac", ACEntityRegistry.CANIAC, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gumbeeper", ACEntityRegistry.GUMBEEPER, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("candicorn", ACEntityRegistry.CANDICORN, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gum_worm", ACEntityRegistry.GUM_WORM, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("caramel_cube", ACEntityRegistry.CARAMEL_CUBE, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gummy_bear", ACEntityRegistry.GUMMY_BEAR, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("licowitch", ACEntityRegistry.LICOWITCH, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gingerbread_man", ACEntityRegistry.GINGERBREAD_MAN, ACBiomeRegistry.CANDY_CAVITY);
    }

    private static void spawnEgg(String entityName, Supplier<? extends EntityType<? extends Mob>> type, ResourceKey<Biome> biomeTab) {
        DeferredHolder<Item, Item> item = DEF_REG.registerItem("spawn_egg_" + entityName, SpawnEggItem::new,
                properties -> properties.spawns(type.get()).dispensed(DispenseBehaviorIds.SPAWN_EGG));
        creativeTabSpawnEggMap.put(item, biomeTab);
    }

    public static void setup() {
        LecternBooks.BOOKS.put(CAVE_BOOK.getId(), new LecternBooks.BookData(0X81301C, 0XFDF8EC));
        // Compostables are registered via the COMPOSTABLE item component

    }

    public static List<DeferredHolder<Item, Item>> getSpawnEggsForTab(ResourceKey<Biome> tabName) {
        List<DeferredHolder<Item, Item>> list = new ArrayList<>();
        for (Map.Entry<DeferredHolder<Item, ? extends Item>, ResourceKey<Biome>> entry : creativeTabSpawnEggMap.entrySet()) {
            if (entry.getValue().equals(tabName)) {
                list.add((DeferredHolder<Item, Item>) entry.getKey());
            }
        }
        return list;
    }

    public static Item getSpawnEggFor(EntityType type) {
        for (Map.Entry<DeferredHolder<Item, ? extends Item>, ResourceKey<Biome>> entry : creativeTabSpawnEggMap.entrySet()) {
            if (entry.getKey().get() instanceof SpawnEggItem spawnEggItem && SpawnEggItem.spawnsEntity(spawnEggItem.getDefaultInstance(), type)) {
                return spawnEggItem;
            }
        }
        return Items.AIR;
    }
}
