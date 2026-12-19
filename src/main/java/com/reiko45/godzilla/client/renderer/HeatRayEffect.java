package com.reiko45.godzilla.client.renderer;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * One shot of Burning Godzilla's heat ray, drawn with Reiko's {@code burning_godzilla_heat_ray} model.
 * <p>
 * While he charges it plays {@code synchronized_shot} (the muzzle glow builds; the beam stays at zero reach until
 * 1.55 s). Once the ray fires it switches to the looping {@code sustain} clip at full reach. A new effect is made
 * for every shot, so each charge starts from the beginning.
 */
public final class HeatRayEffect implements GeoAnimatable {
    private static final RawAnimation SHOT = RawAnimation.begin().thenPlay("animation.burning_godzilla_heat_ray.synchronized_shot");
    private static final RawAnimation SUSTAIN = RawAnimation.begin().thenLoop("animation.burning_godzilla_heat_ray.sustain");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    /** True once the beam is actually firing. */
    boolean firing;
    /** How far the beam reaches, as a multiple of the model's built 24-block length. */
    float reach = 1f;
    /** Animation clock in ticks. */
    double tick;

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "shot", 0, state -> state.setAndContinue(firing ? SUSTAIN : SHOT)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return tick;
    }
}
