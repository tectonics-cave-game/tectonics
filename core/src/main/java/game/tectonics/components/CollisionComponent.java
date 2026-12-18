package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

/** An entity with physics in 2D space. */
public class CollisionComponent implements Component {
    private float width;
    private float height;

    public CollisionComponent(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public Rectangle makeBoundingBox(float x, float y) {
        return new Rectangle(x, y, width, height);
    }
}
