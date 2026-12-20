package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.physics.box2d.Body;

/** An entity with physical collisions. */
public class CollisionComponent implements Component {
    /** Marker placed in Box2D fixture userData for foot ground-detection sensors. */
    public record FootSensor(CollisionComponent collision) {}

    /**
     * Marker placed in Box2D fixture userData for the player's damage-receiving sensor.
     * Carries no fields because any contact with a zombie hitbox resets the cavern.
     */
    public record PlayerHurtbox() {}

    /**
     * Marker placed in Box2D fixture userData for a zombie's damage-dealing sensor.
     * Carries no fields because any contact with the player hurtbox resets the cavern.
     */
    public record ZombieHitbox() {}

    /**
     * Marker placed in Box2D fixture userData for a bat's damage-dealing sensor.
     * Carries no fields because any contact with the player hurtbox resets the cavern.
     */
    public record BatHitbox() {}

    /**
     * Marker placed in Box2D fixture userData for a bat's terrain-only solid fixture
     * so falling bats transition to DEAD when contacting the floor.
     */
    public record BatBody(BatComponent bat) {}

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
