package io.github.duckduckgoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.duckduckgoose.effects.EffectsHandler;
import io.github.duckduckgoose.entities.Goose;
import io.github.duckduckgoose.entities.Player;

import java.util.ArrayList;

public class WaterBottle extends AbstractItem {
    private static final int maxAmmo = 5;
    private static final int dropletsPerShot = 7;
    private static final float spreadDegrees = 40f; //width of the cone
    private int ammo = maxAmmo;
    private Array<WaterDroplet> droplets = new Array<>(); //droplets that are currently flying

    public static final Texture texture = new Texture("ver_3/assets/items/waterBottle.png");
    public static final TextureRegion textureRegion = new TextureRegion(texture);

    public WaterBottle(float x, float y) {
        super(x, y);
    }

    @Override
    public TextureRegion getIcon() {
        return textureRegion;
    }

    @Override
    public String getName() {
        return "Water Bottle";
    }

    @Override
    public void use(EffectsHandler effectsHandler, Player player) {
        if (ammo <= 0) {
            return;
        }
        ammo--;

        //aimAngle will be the angle from the player to the mouse (calculated below)
        float aimAngle = new Vector2(player.getAimTarget()).sub(player.getX(), player.getY()).angleDeg();

        //Loops through each droplet and calculates where it should be drawn
        //Droplets are random to simulate a shotgu- (cough) squeezing a water bottle
        for (int i = 0; i < dropletsPerShot; i++) {
            float angle = aimAngle - spreadDegrees / 2 + MathUtils.random(spreadDegrees);
            droplets.add(new WaterDroplet(player.getX(), player.getY(), angle));
        }
    }

    @Override
    public void update(float delta, ArrayList<Goose> geese) {
        //Loops backwards so removing a droplet doesn't skip the next one
        for (int i = droplets.size - 1; i >= 0; i--) {
            WaterDroplet droplet = droplets.get(i);
            droplet.update(delta);

            //Checks if the droplet has hit any of the geese
            for (Goose goose : geese) {
                if (goose.containsPoint(droplet.getX(), droplet.getY())) {
                    goose.takeDamage(WaterDroplet.damage);
                    droplet.deactivate();
                    break;
                }
            }

            if (!droplet.isActive()) {
                droplets.removeIndex(i);
            }
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0.2f, 0.5f, 1f, 1f); //blue for water
        for (WaterDroplet droplet : droplets) {
            droplet.render(shapeRenderer);
        }
    }

    //only drawn on the map if it hasn't been picked up, the same as the other items
    @Override
    public void draw(SpriteBatch batch) {
        if (collected) {
            return;
        }
        batch.draw(textureRegion, x, y, 0.5f, 0.5f);
    }

    @Override
    public String getHudText() {
        return ammo + "/" + maxAmmo;
    }

    //the water bottle uses ammo instead, so it stays in the hotbar after being used
    @Override
    public boolean isUsedUp() {
        return false;
    }

    @Override
    public boolean isFinished() {
        return ammo <= 0 && droplets.size == 0;
    }

    public int getAmmo()
    {
        return ammo;
    }

    public int getMaxAmmo() {
        return maxAmmo;
    }

    public void refill() {
        ammo = maxAmmo;
    }
}
