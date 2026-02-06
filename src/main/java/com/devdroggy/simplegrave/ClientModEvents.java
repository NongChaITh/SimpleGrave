package com.devdroggy.simplegrave;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SimpleGrave.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // เชื่อม GraveBlockEntity เข้ากับ GraveBlockRenderer
        event.registerBlockEntityRenderer(ModBlocks.GRAVE_BE.get(), GraveBlockRenderer::new);
    }
}