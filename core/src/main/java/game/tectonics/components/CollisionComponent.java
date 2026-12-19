package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.physics.box2d.Body;

/** An entity with physical collisions. */
public class CollisionComponent implements Component {
    /** Marker placed in Box2D fixture userData for foot ground-detection sensors. */
    public record FootSensor(CollisionComponent collision) {}

    private final Body body;
    private int groundContacts;

    public CollisionComponent(Body body) {
        this.body = body;
    }

    public Body body() {
        return body;
    }

    public boolean isGrounded() {
        return groundContacts > 0;
    }

    public void beginGroundContact() {
        groundContacts++;
    }

    public void endGroundContact() {
        groundContacts = Math.max(0, groundContacts - 1);
    }
}
