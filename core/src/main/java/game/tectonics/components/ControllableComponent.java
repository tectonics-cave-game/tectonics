package game.tectonics.components;

import com.badlogic.ashley.core.Component;

/**
 * A component for input-controllable entities.
 *
 * The primary example is the player, but if Zombies end up having the same
 * movement as the player, it is plausible they will be controlled by the AI
 * using the same component.
 */
public class ControllableComponent implements Component {
    /** -1 for moving left, +1 for moving right, 0 for not moving on the X axis. */
    private int movingX;
    /** -1 for moving up, +1 for moving down, 0 for not moving on the Y axis. */
    private int movingY;

    public ControllableComponent() {
        this.movingX = 0;
        this.movingY = 0;
    }

    /** -1 for moving left, +1 for moving right, 0 for not moving on the X axis. */
    public int getMovingX() { return movingX; };
    /** -1 for moving up, +1 for moving down, 0 for not moving on the Y axis. */
    public int getMovingY() { return movingY; }
    public boolean isMovingLeft() { return movingX == -1; };
    public boolean isMovingRight() { return movingX == 1; };
    public boolean isMovingUp() { return movingY == -1; }
    public boolean isMovingDown() { return movingY == 1; }

    public void startMovingLeft() { this.movingX = -1; }
    public void startMovingRight() { this.movingX = 1; }
    public void stopMovingHorizontally() { this.movingX = 0; }
    public void startMovingUp() { this.movingY = -1; }
    public void startMovingDown() { this.movingY = 1; }
    public void stopMovingVertically() { this.movingY = 0; }
    public void stopMoving() {
        this.movingX = 0;
        this.movingY = 0;
    }
}
