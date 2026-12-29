package com.github.alexmodguy.alexscaves.client.render.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.awt.*;
import java.awt.image.BufferedImage;

public class BlockColorFinder {

    public static final Object2IntMap<String> TEXTURES_TO_COLOR = new Object2IntOpenHashMap<>();

    public static int getBlockColor(BlockState blockState, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        String blockName = blockState.toString();
        int colorizer = -1;
        if(!blockState.is(ACBlockRegistry.BLOCK_OF_FROSTED_CHOCOLATE.get())){
            try{
                BlockTintSource tint = Minecraft.getInstance().getBlockColors().getTintSource(blockState, 0);
                if (tint != null) {
                    colorizer = level != null && pos != null ? tint.colorInWorld(blockState, level, pos) : tint.color(blockState);
                }
            }catch (Exception e){
                AlexsCaves.LOGGER.warn("Another mod did not use block colorizers correctly.");
            }
        }
        if (TEXTURES_TO_COLOR.containsKey(blockName)) {
            if(colorizer == -1){
                return TEXTURES_TO_COLOR.getInt(blockName);
            }else{
                return colorizer;
            }
        } else {
            int color = 0XFFFFFF;
            if(colorizer == -1){
                try {
                    Color texColour = getAverageColour(getTextureAtlas(blockState));
                    color = texColour.getRGB();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
            }else{
                color = colorizer;
            }
            TEXTURES_TO_COLOR.put(blockName, color);
            return color;
        }
    }

    private static Color getAverageColour(TextureAtlasSprite image) {
        float red = 0;
        float green = 0;
        float blue = 0;
        float count = 0;
        int uMax = image.contents().width();
        int vMax = image.contents().height();
        for (float i = 0; i < uMax; i++)
            for (float j = 0; j < vMax; j++) {
                int pixel = image.getPixelARGB(0, (int) i, (int) j);
                int alpha = ARGB.alpha(pixel);
                if (alpha == 0) {
                    continue;
                }
                red += ARGB.red(pixel);
                green += ARGB.green(pixel);
                blue += ARGB.blue(pixel);
                count++;
            }
        //Average color
        return new Color((int) (red / count), (int) (green / count), (int) (blue / count));
    }

    private static TextureAtlasSprite getTextureAtlas(BlockState state) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().getParticleMaterial(state, BlockAndTintGetter.EMPTY, BlockPos.ZERO).sprite();
    }
}
