package io.github.duckduckgoose.items;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;


public class WaterDroplet {
    //goose patrol used pixels, this game uses tiles, so the pixel values are divided by 32 (1 tile = 32 pixels)
    private static final float pixelsPerTile = 32f;
    public static final float speed = 500f / pixelsPerTile;
    public static final float maxRange = 160f / pixelsPerTile;
    public static final float radius = 3f / pixelsPerTile;
    public static final float damage = 10f;
    private Vector2 position;
    private Vector2 velocity;
    private float distanceTravelled = 0f;
    private boolean active = true;

    public WaterDroplet(float x, float y, float angleDegree) {
        position = new Vector2(x, y);
        velocity = new Vector2(speed, 0).setAngleDeg(angleDegree);
    }

    public void update (float delta) {
        //mulAdd: scales a second vector and adds it to the first one in a single step
        position.mulAdd(velocity, delta); //position = position + velocity * delta
        distanceTravelled += speed * delta;
        if (distanceTravelled >= maxRange) {
            active = false;
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        //12 is how many sides the circle has, libGDX works this out from the radius by default
        //but the radius is so small in tiles that it would only give 2 sides and draw nothing
        shapeRenderer.circle(position.x, position.y, radius, 12);
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }
}
