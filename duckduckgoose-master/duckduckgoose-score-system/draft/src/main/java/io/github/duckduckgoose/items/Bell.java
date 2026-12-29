package io.github.duckduckgoose.items;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import io.github.duckduckgoose.effects.EffectsHandler;
import io.github.duckduckgoose.entities.Goose;
import io.github.duckduckgoose.entities.Player;
import io.github.duckduckgoose.utils.GlobalVariables;

import java.util.ArrayList;

public class Bell extends AbstractItem {
    public static final Texture texture = new Texture("ver_3/assets/items/bell.png");
    public static final TextureRegion textureRegion = new TextureRegion(texture);
    private static final float drawSize = 1f; //how big the bell is on the map
    private static final float pulseSpeed = 12f; //tiles per second
    private static final Color freezeColour = new Color(1f, 0.6f, 0.2f, 1f); //orange to match the bell

    private boolean used = false;
    private boolean finished = false;
    private boolean shrinking = false;
    private float useX, useY;
    private float pulseRadius = 0f;

    /**
     * Constructor method for the bell
     *
     * @param x x co-ordinate of the bell
     * @param y y co-ordinate of the bell
     */
    public Bell(float x, float y) {
        super(x, y);
    }

    @Override
    public TextureRegion getIcon() {
        return textureRegion;
    }

    @Override
    public String getName() {
        return "Bell";
    }

    //use() can't get the geese so update() freezes them instead
    @Override
    public void use(EffectsHandler effectsHandler, Player player) {
        if (used) {
            return; //wait for the ring to finish first
        }
        used = true;
        useX = player.getX();
        useY = player.getY();
    }

    @Override
    public void update(float delta, ArrayList<Goose> geese) {
        if (used && !finished) {
            for (Goose goose : geese) {
                if (Vector2.dst(useX, useY, goose.getX(), goose.getY()) <= GlobalVariables.bellRadius) {
                    goose.freeze(GlobalVariables.bellDuration, freezeColour);
                }
            }
            finished = true;
        }

        //ring grows out to the freeze radius then comes back in
        if (finished && !shrinking) {
            pulseRadius += pulseSpeed * delta;
            if (pulseRadius >= GlobalVariables.bellRadius) {
                pulseRadius = GlobalVariables.bellRadius;
                shrinking = true;
            }
        }
        else if (shrinking) {
            pulseRadius = Math.max(0f, pulseRadius - pulseSpeed * delta);
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (!finished || (shrinking && pulseRadius <= 0f)) {
            return;
        }
        shapeRenderer.set(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(freezeColour);
        for (int i = 0; i < 3; i++) {
            shapeRenderer.circle(useX, useY, pulseRadius + i * 0.05f, 64);
        }
        shapeRenderer.set(ShapeRenderer.ShapeType.Filled);
    }

    @Override
    public boolean isUsedUp() {
        return false;
    }

    //stays in the hotbar until the ring comes back in
    @Override
    public boolean isFinished() {
        return shrinking && pulseRadius <= 0f;
    }

    //bells stack so the next one needs to start fresh
    @Override
    public void reset() {
        used = false;
        finished = false;
        shrinking = false;
        pulseRadius = 0f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (collected) {
            return;
        }
        float offset = (drawSize - 0.5f) / 2;
        batch.draw(textureRegion, x - offset, y - offset, drawSize, drawSize);
    }
}
