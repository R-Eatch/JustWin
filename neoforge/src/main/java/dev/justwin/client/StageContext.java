package dev.justwin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;

/** Only valid during the AFTER_ENTITIES callback. The level renderer owns these buffers. */
record StageContext(PoseStack matrixStack, MultiBufferSource consumers, Camera camera) {}
