package com.reiko45.godzilla.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko45.godzilla.ReikoGodzilla;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

/**
 * Draws a {@link HeatRayEffect} with its origin at the current pose and the beam running down local -Z, as Reiko's
 * model is built. Its glow mask ({@code burning_godzilla_heat_ray_glow.png}) is drawn full-bright on top.
 */
public class HeatRayRenderer extends GeoObjectRenderer<HeatRayEffect> {
    public HeatRayRenderer() {
        super(new Model());
        addRenderLayer(new GlowLayer<>(this, e -> true));
    }

    /** Like the default, but without GeckoLib's half-block offset for block and item models. */
    @Override
    public void preRender(PoseStack poseStack, HeatRayEffect animatable, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        this.objectRenderTranslations = new Matrix4f(poseStack.last().pose());
        scaleModelForRender(this.scaleWidth, this.scaleHeight, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    private static final class Model extends GeoModel<HeatRayEffect> {
        private static final ResourceLocation GEO = ReikoGodzilla.id("geo/effect/burning_godzilla_heat_ray.geo.json");
        private static final ResourceLocation ANIM = ReikoGodzilla.id("animations/effect/burning_godzilla_heat_ray.animation.json");
        private static final ResourceLocation TEX = ReikoGodzilla.id("textures/effect/burning_godzilla_heat_ray.png");

        @Override
        public ResourceLocation getModelResource(HeatRayEffect animatable) {
            return GEO;
        }

        @Override
        public ResourceLocation getTextureResource(HeatRayEffect animatable) {
            return TEX;
        }

        @Override
        public ResourceLocation getAnimationResource(HeatRayEffect animatable) {
            return ANIM;
        }

        /** Stretch the beam (not the muzzle flash) to where the ray actually hits. */
        @Override
        public void setCustomAnimations(HeatRayEffect animatable, long instanceId, AnimationState<HeatRayEffect> state) {
            getBone("beam_reach").ifPresent(bone -> bone.setScaleZ(bone.getScaleZ() * animatable.reach));
        }
    }
}
