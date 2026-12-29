package io.github.duckduckgoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.duckduckgoose.effects.EffectsHandler;
import io.github.duckduckgoose.entities.Player;

public class Potato extends AbstractItem {
    public static final Texture texture = new Texture("ver_3/assets/items/potato.png");
    public static final TextureRegion textureRegion = new TextureRegion(texture);
    private static final float drawSize = 1f; //how big the potato is on the map

    /**
     * Constructor method for an abstract item
     *
     * @param x x co-ordinate of the item
     * @param y y co-ordinate of the item
     */
    public Potato(float x, float y) {
        super(x, y);
    }

    @Override
    public TextureRegion getIcon() {
        return textureRegion;
    }

    @Override
    public String getName() {
        return "Potato";
    }

    @Override
    public void use(EffectsHandler effectsHandler, Player player) {
        if (player.getHealth() < 140f) {
            player.potatoHealthEffect();
        }
        else {
            player.resetHealth();
        }
    }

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
