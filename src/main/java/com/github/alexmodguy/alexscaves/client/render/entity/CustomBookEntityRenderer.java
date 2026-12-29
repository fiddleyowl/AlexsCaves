package com.github.alexmodguy.alexscaves.client.render.entity;

import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

public interface CustomBookEntityRenderer {
    ContextKey<Boolean> STRAIGHTEN = new ContextKey<>(Identifier.parse("alexscaves:straighten"));

    void setSepiaFlag(boolean sepiaFlag);
}
