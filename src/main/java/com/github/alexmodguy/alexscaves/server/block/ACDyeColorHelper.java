package com.github.alexmodguy.alexscaves.server.block;

import net.minecraft.world.item.DyeColor;

public class ACDyeColorHelper {

    /**
     * Vanilla removed DyeColor#getTextColor in 26.4.1; keep the old table for dyed block and entity colors.
     */
    public static int getTextColor(DyeColor dyeColor) {
        return switch (dyeColor) {
            case WHITE -> 16777215;
            case ORANGE -> 16738335;
            case MAGENTA -> 16711935;
            case LIGHT_BLUE -> 10141901;
            case YELLOW -> 16776960;
            case LIME -> 12582656;
            case PINK -> 16738740;
            case GRAY -> 8421504;
            case LIGHT_GRAY -> 13882323;
            case CYAN -> 65535;
            case PURPLE -> 10494192;
            case BLUE -> 255;
            case BROWN -> 9127187;
            case GREEN -> 65280;
            case RED -> 16711680;
            case BLACK -> 0;
        };
    }
}
