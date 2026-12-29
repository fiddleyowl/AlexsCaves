package com.github.alexmodguy.alexscaves.client.render.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.util.Locale;

public enum DefaultMapBackgrounds {

    DEFAULT,
    BORDER,
    WATER,
    FROZEN_OCEAN,
    PLAINS,
    DESERT,
    FOREST,
    JUNGLE,
    TAIGA,
    SNOWY,
    SNOWY_TAIGA,
    BADLANDS,
    MOUNTAIN,
    SNOWY_MOUNTAIN,
    ROOFED_FOREST,
    MUSHROOM,
    SWAMP,
    SAVANNA,
    ICE_SPIKES,
    BEACH,
    STONY_SHORE,
    DRIPSTONE_CAVES,
    LUSH_CAVES,
    DEEP_DARK,
    MAGNETIC_CAVES,
    PRIMORDIAL_CAVES,
    TOXIC_CAVES,
    ABYSSAL_CHASM,
    FORLORN_HOLLOWS,
    CANDY_CAVITY;

    private Identifier texture;

    private NativeImage nativeImage;

    public int getMapColor(int u, int v) {
        if (texture == null) {
            texture = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/map/" + this.name().toLowerCase(Locale.ROOT) + "_background.png");
            try (InputStream stream = Minecraft.getInstance().getResourceManager().open(texture)) {
                nativeImage = NativeImage.read(stream);
            } catch (IOException e) {
                AlexsCaves.LOGGER.warn("Could not load cave map background {}", texture, e);
            }
        }
        return nativeImage == null ? 0 : nativeImage.getPixel(u % nativeImage.getWidth(), v % nativeImage.getHeight());
    }

    static void clear() {
        for (DefaultMapBackgrounds background : values()) {
            if (background.nativeImage != null) {
                background.nativeImage.close();
                background.nativeImage = null;
            }
            background.texture = null;
        }
    }
}
