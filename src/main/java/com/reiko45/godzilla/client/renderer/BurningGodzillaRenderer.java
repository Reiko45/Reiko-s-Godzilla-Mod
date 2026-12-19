package com.reiko45.godzilla.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko45.godzilla.client.model.NamedGeoModel;
import com.reiko45.godzilla.entity.ability.BeamAbility;
import com.reiko45.godzilla.entity.kaiju.BurningGodzillaEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;

import java.util.HashMap;
import java.util.Map;

/**
 * Burning Godzilla, whose Infinite Heat Ray is Reiko's heat ray model instead of a drawn beam. The ray comes out of
 * his mouth as his head moves through the breath animation, and points at whatever the beam hits.
 */
public class BurningGodzillaRenderer extends KaijuRenderer<BurningGodzillaEntity> {
    /**
     * The muzzle, in blocks from the head bone's pivot (GeckoLib tracks a bone's matrix about its pivot): the offset
     * given with the heat ray, [0, -8.5, -56] px at in-game size, halved like the Burning Godzilla model.
     */
    private static final Vector4f MUZZLE = new Vector4f(0f, -4.25f / 16f, -28f / 16f, 1f);
    /** The heat ray model is built 24 blocks long, sized for Burning Godzilla at his default size (scale 2.0). */
    private static final float BUILT_LENGTH = 24f;
    private static final float DEFAULT_SCALE = 2f;

    private final HeatRayRenderer ray = new HeatRayRenderer();
    private final Map<Integer, HeatRayEffect> shots = new HashMap<>();

    public BurningGodzillaRenderer(EntityRendererProvider.Context context) {
        super(context, NamedGeoModel.fixed("burning_godzilla"), 3.0f);
    }

    @Override
    protected boolean drawBeams(BurningGodzillaEntity entity) {
        return false;
    }

    @Override
    public void preRender(PoseStack poseStack, BurningGodzillaEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        // Track the head so the ray can leave from the mouth wherever the animation puts it.
        if (!isReRender) model.getBone("head").ifPresent(bone -> bone.setTrackingMatrices(true));
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }

    @Override
    public void render(BurningGodzillaEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
        boolean firing = entity.getActiveBeamCount() > 0;
        boolean charging = !firing && entity.getActiveAbility() instanceof BeamAbility;
        if (!firing && !charging) {
            shots.remove(entity.getId());
            return;
        }
        HeatRayEffect shot = shots.computeIfAbsent(entity.getId(), id -> new HeatRayEffect());
        shot.firing = firing;
        shot.tick = entity.tickCount + partialTick;

        Vec3 base = entity.getPosition(partialTick);
        Vec3 muzzle = mouth(entity, partialTick).orElseGet(() -> entity.getBeamOrigin(0, partialTick).subtract(base));
        Vec3 end = firing ? entity.getBeamEnd(0).subtract(base) : muzzle.add(entity.getViewVector(partialTick).scale(BUILT_LENGTH));
        Vec3 dir = end.subtract(muzzle);
        double length = dir.length();
        if (length < 0.5) return;
        float size = entity.getScale() / DEFAULT_SCALE;
        shot.reach = (float) (length / (BUILT_LENGTH * size));

        poseStack.pushPose();
        poseStack.translate(muzzle.x, muzzle.y, muzzle.z);
        double horizontal = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        poseStack.mulPose(Axis.YP.rotation((float) Math.atan2(dir.x, dir.z)));
        poseStack.mulPose(Axis.XP.rotation((float) -Math.atan2(dir.y, horizontal)));
        // The model's beam runs down its -Z axis.
        poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        poseStack.scale(size, size, size);
        ray.render(poseStack, shot, buffers, null, null, LightTexture.FULL_BRIGHT, partialTick);
        poseStack.popPose();
    }

    /**
     * Where the mouth is this frame, relative to the entity. The tracked head bone gives it in model space (the build
     * size, facing the model's way); GeckoLib then turns the model to the body's facing and scales it.
     */
    private java.util.Optional<Vec3> mouth(BurningGodzillaEntity entity, float partialTick) {
        return getGeoModel().getBone("head").filter(GeoBone::isTrackingMatrices).map(bone -> {
            Vector4f p = bone.getModelSpaceMatrix().transform(new Vector4f(MUZZLE));
            float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
            Vector3f v = new Vector3f(p.x, p.y, p.z).rotateY((float) Math.toRadians(180f - bodyYaw)).mul(entity.getScale());
            return new Vec3(v.x, v.y, v.z);
        });
    }
}
