package com.github.alexmodguy.alexscaves.client.model;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

public abstract class ACBoatModel extends AdvancedEntityModel<AbstractBoat> {

    public abstract AdvancedModelBox getWaterMask();

    public void setupPaddleAnims(float leftTime, float rightTime, AdvancedModelBox leftPaddle, AdvancedModelBox rightPaddle) {
        animatePaddle(leftTime, 0, leftPaddle);
        animatePaddle(rightTime, 1, rightPaddle);
    }

    private static void animatePaddle(float f, int i, AdvancedModelBox paddle) {
        float f1 = i == 1 ? -1 : 1;
        paddle.rotateAngleZ = -f1 * Mth.clampedLerp((Mth.sin(-f) + 1.0F) / 2.0F, (-(float) Math.PI / 3F), -0.2617994F);
        paddle.rotateAngleY = f1 * Mth.clampedLerp((Mth.sin(-f + 1.0F) + 1.0F) / 2.0F, (-(float) Math.PI / 4F), ((float) Math.PI / 4F));
    }
}
