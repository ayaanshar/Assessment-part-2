package io.github.duckduckgoose.events;

import io.github.duckduckgoose.effects.EffectsHandler;
import io.github.duckduckgoose.effects.SlowEffect;
import io.github.duckduckgoose.utils.GlobalVariables;

public class LakeCurseEvent extends AbstractEvent {
    EffectsHandler effectsHandler;

    public LakeCurseEvent(EffectsHandler effectsHandler) {
        this.effectsHandler = effectsHandler;
        this.eventName = "Lake Curse";
    }

    @Override
    void trigger() {
        activated = true;
        SlowEffect slowEffect = new SlowEffect(GlobalVariables.lakeCurseDuration, GlobalVariables.slowEffectMultiplier);
        slowEffect.applyEffect();
        effectsHandler.addEffect(slowEffect);
    }
}
