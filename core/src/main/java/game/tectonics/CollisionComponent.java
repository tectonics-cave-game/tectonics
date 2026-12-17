package game.tectonics;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Rectangle;

/** An entity with physics in 2D space. */
public class CollisionComponent implements Component {
    private final Rectangle boundingBox;

    public CollisionComponent(Rectangle boundingBox) {
        this.boundingBox = boundingBox;
    }

    public Rectangle getBoundingBox() {
        return boundingBox;
    }
}
