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
    /** How long a jump press stays buffered before landing (seconds). */
    public static final float JUMP_BUFFER_TIME = 0.08f;
    /** Grace period allowing a jump shortly after leaving a ledge (seconds). */
    public static final float COYOTE_TIME = 0.08f;

    /** -1 for moving left, +1 for moving right, 0 for not moving on the X axis. */
    private int movingX;
    /** -1 for moving down, +1 for moving up, 0 for not moving on the Y axis. */
    private int movingY;
    private boolean left; // Left is being held
    private boolean right; // Right is being held
    private boolean shiftLeft;
    private boolean shiftRight;
    private boolean running;

    private float jumpBufferTimer;
    private float coyoteTimer;
    private boolean jumpHeld;
    private boolean jumpCutRequested;

    public ControllableComponent() {
        this.movingX = 0;
        this.movingY = 0;
        this.left = false;
        this.right = false;
    }

    /** -1 for moving left, +1 for moving right, 0 for not moving on the X axis. */
    public int getMovingX() { return movingX; }
    /** -1 for moving down, +1 for moving up, 0 for not moving on the Y axis. */
    public int getMovingY() { return movingY; }
    public boolean isMovingLeft() { return movingX == -1; }
    public boolean isMovingRight() { return movingX == 1; }
    public boolean isMovingUp() { return movingY == 1; }
    public boolean isMovingDown() { return movingY == -1; }
    /** True while either Shift key is held down. */
    public boolean isRunHeld() { return shiftLeft || shiftRight; }
    /** True when actively running (Shift held, moving horizontally, and grounded). */
    public boolean isRunning() { return running; }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public void startHoldingShiftLeft() {
        this.shiftLeft = true;
    }

    public void stopHoldingShiftLeft() {
        this.shiftLeft = false;
    }

    public void startHoldingShiftRight() {
        this.shiftRight = true;
    }

    public void stopHoldingShiftRight() {
        this.shiftRight = false;
    }

    public void startMovingLeft() {
        this.left = true;
        this.movingX = -1;
    }

    public void stopMovingLeft() {
        this.left = false;
        this.movingX = right ? 1 : 0;
    }

    public void startMovingRight() {
        this.right = true;
        this.movingX = 1;
    }

    public void stopMovingRight() {
        this.right = false;
        this.movingX = left ? -1 : 0;
    }

    public void requestJump() {
        this.jumpBufferTimer = JUMP_BUFFER_TIME;
        this.jumpHeld = true;
        this.jumpCutRequested = false;
    }

    public void releaseJump() {
        if (this.jumpHeld) {
            this.jumpHeld = false;
            this.jumpCutRequested = true;
        }
    }

    public void updateJumpTimers(float delta, boolean grounded) {
        jumpBufferTimer = Math.max(0f, jumpBufferTimer - delta);
        coyoteTimer = grounded ? COYOTE_TIME : Math.max(0f, coyoteTimer - delta);
    }

    public boolean consumeJumpIfReady() {
        if (jumpBufferTimer > 0f && coyoteTimer > 0f) {
            jumpBufferTimer = 0f;
            coyoteTimer = 0f;
            jumpCutRequested = false;
            return true;
        }
        return false;
    }

    public boolean consumeJumpCut() {
        boolean cut = jumpCutRequested;
        jumpCutRequested = false;
        return cut;
    }

    /** Clears jump timers and early-release cut flags (e.g. when a grapple pull starts). */
    public void clearPendingJump() {
        this.jumpBufferTimer = 0f;
        this.coyoteTimer = 0f;
        this.jumpHeld = false;
        this.jumpCutRequested = false;
    }

    public void stopMovingHorizontally() {
        this.left = false;
        this.right = false;
        this.movingX = 0;
        this.running = false;
    }

    public void startMovingUp() { this.movingY = 1; }
    public void startMovingDown() { this.movingY = -1; }
    public void stopMovingVertically() { this.movingY = 0; }
    public void stopMoving() {
        stopMovingHorizontally();
        this.shiftLeft = false;
        this.shiftRight = false;
        this.movingY = 0;
    }
}
