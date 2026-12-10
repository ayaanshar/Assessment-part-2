package io.github.duckduckgoose.effects;
import io.github.duckduckgoose.utils.GlobalVariables;

public class SlowEffect extends AbstractEffect {

    /**
     * Constructor for the abstract effect.
     *
     * @param duration how long the effect lasts
     * @param efficacy the strength/changes of the effect
     */
    public SlowEffect(float duration, float efficacy) {
        super(duration, efficacy);
    }

    @Override
    public void applyEffect() {
        GlobalVariables.playerSpeedMultiplier = GlobalVariables.slowEffectMultiplier;
        active = true;
    }

    @Override
    public void update(float delta) {
        if (duration > 0f) {
            duration = Math.max(0f, duration - delta);
        } else {
            onRemove();
        }
    }

    @Override
    public void onRemove() {
        GlobalVariables.playerSpeedMultiplier = GlobalVariables.defaultSpeedMultiplier;
        finishEffect();
    }
}
