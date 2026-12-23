package com.mono;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.HitResult;

public class MonoCliente implements ClientModInitializer {
    static final ModelLayerLocation CAPA = new ModelLayerLocation(MonoMod.id("mono"), "main");
    private boolean antes = false;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CAPA, MonoModelo::crear);
        EntityRendererRegistry.register(MonoMod.MONO, Render::new);

        // Shift + clic derecho al aire con la mano vacía
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean ahora = mc.options.keyUse.isDown();
            if (ahora && !antes && mc.player != null && mc.screen == null
                    && mc.player.isShiftKeyDown() && mc.player.getMainHandItem().isEmpty()
                    && (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.ENTITY)
                    && !mc.player.getPassengers().isEmpty()) {
                ClientPlayNetworking.send(new BajarMono());
            }
            antes = ahora;
        });
    }

    static class Render extends MobRenderer<Mono, MonoModelo> {
        Render(EntityRendererProvider.Context c) {
            super(c, new MonoModelo(c.bakeLayer(CAPA)), 0.3f);
        }

        @Override
        protected void scale(Mono mono, PoseStack pose, float parcial) {
            pose.scale(0.65f, 0.65f, 0.65f);
        }

        @Override
        public ResourceLocation getTextureLocation(Mono mono) {
            return MonoMod.id("textures/entity/mono.png");
        }
    }
}
