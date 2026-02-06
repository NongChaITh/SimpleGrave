package com.devdroggy.simplegrave;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;

public class GraveBlockRenderer implements BlockEntityRenderer<GraveBlockEntity> {
    public GraveBlockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(GraveBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {
        String name = pBlockEntity.getOwnerName();
        if (name == null || name.isEmpty()) return;

        pPoseStack.pushPose();
        pPoseStack.translate(0.5D, 1.5D, 0.5D);
        pPoseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        float scale = -0.025f;
        pPoseStack.scale(scale, scale, scale);

        Font font = Minecraft.getInstance().font;
        Component text = Component.literal(name);
        float width = (float)(-font.width(text) / 2);

        // ใช้สีจาก Config
        int color = SimpleGraveConfig.TEXT_COLOR.get();
        font.drawInBatch(text, width, 0, color, true, pPoseStack.last().pose(), pBufferSource, Font.DisplayMode.NORMAL, 0, 0xF000F0);

        pPoseStack.popPose();
    }
}