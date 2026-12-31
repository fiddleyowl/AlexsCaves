package com.github.alexmodguy.alexscaves.server.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Helper for map decoration types.
 */
public class ACVanillaMapUtil {

    // Identifier for the custom AC underground cabin map decoration
    public static final Identifier UNDERGROUND_CABIN_MAP_DECORATION_ID = Identifier
            .fromNamespaceAndPath(AlexsCaves.MODID, "underground_cabin");

    // ResourceKey for registry lookup
    public static final ResourceKey<MapDecorationType> UNDERGROUND_CABIN_MAP_KEY = ResourceKey.create(
            Registries.MAP_DECORATION_TYPE, UNDERGROUND_CABIN_MAP_DECORATION_ID);

    public static void registerMapDecorations(RegisterEvent event) {
        // Use the mansion sprite as a fallback for renderers that don't draw our custom icon.
        event.register(Registries.MAP_DECORATION_TYPE, UNDERGROUND_CABIN_MAP_DECORATION_ID,
                () -> new MapDecorationType(MapDecorationTypes.WOODLAND_MANSION.value().assetId(), true, false));
    }

    public static Holder<MapDecorationType> getUndergroundCabinDecoration() {
        return BuiltInRegistries.MAP_DECORATION_TYPE.getOrThrow(UNDERGROUND_CABIN_MAP_KEY);
    }

    /**
     * Gets the render ordinal for a map icon based on its type.
     * In 1.21, MapDecorationType uses Holder, so we check by resource location.
     */
    public static byte getMapIconRenderOrdinal(Holder<MapDecorationType> typeHolder) {
        if (typeHolder == null)
            return -1;

        // Check if this is our custom type by comparing the key's location
        if (typeHolder.is(UNDERGROUND_CABIN_MAP_DECORATION_ID)) {
            return 0;
        }
        return -1;
    }

    /**
     * Checks if a map decoration type holder matches our underground cabin type.
     */
    public static boolean isUndergroundCabinDecoration(Holder<MapDecorationType> typeHolder) {
        if (typeHolder == null)
            return false;
        return typeHolder.is(UNDERGROUND_CABIN_MAP_DECORATION_ID);
    }
}
