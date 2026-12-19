package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * A component for input-controllable entities.
 *
 * The primary example is the player, but if Zombies end up having the same
 * movement as the player, it is plausible they will be controlled by the AI
 * using the same component.
 */
public class ControllableComponent implements Component {

    private static final float MAX_WALK_SPEED = 2.3f;
    private static final Vector2 HORIZONTAL_FORCE = new Vector2(1.7f, 0.0f);

    /** -1 for moving left, +1 for moving right, 0 for not moving on the X axis. */
    private int movingX;
    /** -1 for moving down, +1 for moving up, 0 for not moving on the Y axis. */
    private int movingY;
    private boolean left; // Left is being held
    private boolean right; // Right is begin held

    private Body body; // Physics body that is being controlled


    public ControllableComponent(Body body) {
        this.movingX = 0;
        this.movingY = 0;
        this.left = false;
        this.right = false;
        this.body = body;
    }

    /** Sets the acceleration of the physics body.
     * Note: Must be called after updating movingX/Y!
     */
    private void updateBody() {
        // I am not using the absolute value because the player needs to be
        // able to apply a force in the oppisite direct of their momentum
        // if they are traveling at max speed.
        if (movingX == 1 && body.getLinearVelocity().x < MAX_WALK_SPEED) {
            body.applyForceToCenter(HORIZONTAL_FORCE, true);
        } else if (movingX == -1 && body.getLinearVelocity().x > -MAX_WALK_SPEED) {
            body.applyForceToCenter(HORIZONTAL_FORCE.rotateDeg(-1), true);
        }
    }

    /** -1 for moving left, +1 for moving right, 0 for not moving on the X axis. */
    public int getMovingX() { return movingX; };
    /** -1 for moving down, +1 for moving up, 0 for not moving on the Y axis. */
    public int getMovingY() { return movingY; }
    public boolean isMovingLeft() { return movingX == -1; };
    public boolean isMovingRight() { return movingX == 1; };
    public boolean isMovingUp() { return movingY == 1; }
    public boolean isMovingDown() { return movingY == -1; }

    public void startMovingLeft() { 
        this.left = true;
        this.movingX = -1;
        updateBody();
    }
    public void stopMovingLeft() {
        this.left = false;
        this.movingX = right ? 1 : 0;
        updateBody();
    }

    public void startMovingRight() {
        this.right = true;
        this.movingX = 1;
        updateBody();
    }
    public void stopMovingRight() { 
        this.right = false;
        this.movingX = left ? -1 : 0;
        updateBody();
    }
    public void stopMovingHorizontally() { this.movingX = 0; }
    public void startMovingUp() { this.movingY = 1; }
    public void startMovingDown() { this.movingY = -1; }
    public void stopMovingVertically() { this.movingY = 0; }
    public void stopMoving() {
        this.movingX = 0;
        this.movingY = 0;
    }
}
