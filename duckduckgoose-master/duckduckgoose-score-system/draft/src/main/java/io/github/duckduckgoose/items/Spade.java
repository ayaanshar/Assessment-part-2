package io.github.duckduckgoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import io.github.duckduckgoose.effects.EffectsHandler;
import io.github.duckduckgoose.entities.Player;

public class Spade extends AbstractItem {
    public static final Texture texture = new Texture("ver_3/assets/items/spade.png");
    public static final TextureRegion textureRegion = new TextureRegion(texture);
    private static final float drawSize = 1f; //how big the spade is on the map, the other items use 0.5

    Rectangle digSpot; //where the arrowhead is buried

    /**
     * Constructor method for the spade
     *
     * @param x x co-ordinate of the spade
     * @param y y co-ordinate of the spade
     * @param digSpot the area the spade has to be used on to dig up the arrowhead
     */
    public Spade(float x, float y, Rectangle digSpot) {
        super(x, y);
        this.digSpot = digSpot;
    }

    @Override
    public TextureRegion getIcon() {
        return textureRegion;
    }

    @Override
    public String getName() {
        return "Spade";
    }

    //only does something if the player is standing on the dig spot, then the spade turns into the arrowhead
    @Override
    public void use(EffectsHandler effectsHandler, Player player) {
        if (player.getBounds().overlaps(digSpot)) {
            player.replaceCurrentItem(new Arrowhead(player.getX(), player.getY()));
        }
    }

    //the spade doesn't get used up, otherwise it would disappear when used in the wrong place
    //it also stops the arrowhead being deleted straight after it replaces the spade
    @Override
    public boolean isUsedUp() {
        return false;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (collected) {
            return;
        }
        //moved back by half the extra size so it stays centred where it was before
        float offset = (drawSize - 0.5f) / 2;
        batch.draw(textureRegion, x - offset, y - offset, drawSize, drawSize);
    }
}
