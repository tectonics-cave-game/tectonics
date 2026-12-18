package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.physics.box2d.Body;

/** An entity with physical collisions. */
public class CollisionComponent implements Component {
    private final Body body;

    public CollisionComponent(Body body) {
        this.body = body;
    }

    public Body body() {
        return body;
    }
}
