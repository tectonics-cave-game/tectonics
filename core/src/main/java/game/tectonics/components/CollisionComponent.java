package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

/** An entity with physics in 2D space. */
public class CollisionComponent implements Component {
    private int width;
    private int height;

    public CollisionComponent(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public Rectangle makeBoundingBox(int x, int y) {
        return new Rectangle(x, y, width, height);
    }
}
