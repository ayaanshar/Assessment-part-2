package io.github.duckduckgoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import io.github.duckduckgoose.effects.EffectsHandler;
import io.github.duckduckgoose.entities.Goose;
import io.github.duckduckgoose.entities.Player;
import io.github.duckduckgoose.utils.GlobalVariables;

import java.util.ArrayList;

public class Football extends AbstractItem {
    public static final Texture texture = new Texture("ver_3/assets/items/football.png");
    public static final TextureRegion textureRegion = new TextureRegion(texture);
    private static final float drawSize = 0.8f; //how big the football is on the map
    private static final float ballSpeed = 18f; //tiles per second

    private Vector2 position = null;
    private Vector2 landingSpot = null;
    private boolean kicked = false;
    private boolean finished = false;
    private float timer = 0f;

    /**
     * Constructor method for the football
     *
     * @param x x co-ordinate of the football
     * @param y y co-ordinate of the football
     */
    public Football(float x, float y) {
        super(x, y);
    }

    @Override
    public TextureRegion getIcon() {
        return textureRegion;
    }

    @Override
    public String getName() {
        return "Football";
    }

    @Override
    public void use(EffectsHandler effectsHandler, Player player) {
        if (kicked) {
            return;
        }
        kicked = true;
        timer = GlobalVariables.footballDuration;

        //starts at the player and lands where the mouse is
        position = new Vector2(player.getX(), player.getY());
        landingSpot = new Vector2(player.getAimTarget());
    }

    @Override
    public void update(float delta, ArrayList<Goose> geese) {
        if (!kicked || finished) {
            return;
        }

        Vector2 direction = new Vector2(landingSpot).sub(position);
        if (direction.len() > ballSpeed * delta) {
            position.add(direction.nor().scl(ballSpeed * delta));
        }
        else {
            //timer only starts once the ball has landed
            position.set(landingSpot);
            timer -= delta;
        }

        if (timer <= 0) {
            finished = true;
            //there is no ball on the map so they go back to the player
            for (Goose goose : geese) {
                goose.setBallTarget(null);
            }
        }
        else {
            //geese chasing the player run to the ball instead
            for (Goose goose : geese) {
                if (goose.isChasing()) {
                    goose.setBallTarget(position);
                }
            }
        }
    }

    //draws the ball after it's been kicked
    @Override
    public void render(SpriteBatch batch) {
        if (!kicked || finished) {
            return;
        }
        batch.draw(textureRegion, position.x - drawSize / 2, position.y - drawSize / 2, drawSize, drawSize);
    }

    @Override
    public boolean isUsedUp() {
        return false;
    }

    //stays in the hotbar until the ball disappears
    @Override
    public boolean isFinished() {
        return finished;
    }

    //footballs stack so the next one needs to start fresh
    @Override
    public void reset() {
        kicked = false;
        finished = false;
    }

    //draws the ball before it's been picked up
    @Override
    public void draw(SpriteBatch batch) {
        if (collected) {
            return;
        }
        //moved back by half the extra size so it stays centred
        float offset = (drawSize - 0.5f) / 2;
        batch.draw(textureRegion, x - offset, y - offset, drawSize, drawSize);
    }
}
