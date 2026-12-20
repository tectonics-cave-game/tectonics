package game.tectonics.components;

import com.badlogic.ashley.core.Component;

/**
 * State machine for a bat enemy.
 *
 * <p>External triggers (currently proximity in front of the bat, later noise)
 * only need to call {@link #trigger(float)} to begin the swoop sequence.
 */
public class BatComponent implements Component {
    public enum State {
        IDLE,
        SWOOPING,
        FLYING,
        FALLING,
        DEAD
    }

    /** Bats always face and fly left. */
    public static final int FACING_X = -1;

    private State state;
    private float swoopStartY;

    public BatComponent() {
        this.state = State.IDLE;
    }

    public State getState() {
        return state;
    }

    public int getFacingX() {
        return FACING_X;
    }

    public float getSwoopStartY() {
        return swoopStartY;
    }

    /**
     * Begins swooping if the bat is currently idle.
     *
     * @param currentY the bat's Y position in tiles when triggered
     */
    public void trigger(float currentY) {
        if (state == State.IDLE) {
            state = State.SWOOPING;
            swoopStartY = currentY;
        }
    }

    /** Ends the diagonal swoop and transitions to straight flight. */
    public void finishSwoop() {
        if (state == State.SWOOPING) {
            state = State.FLYING;
        }
    }

    /** Transitions a living bat into the falling state after hitting a wall or edge. */
    public void startFalling() {
        if (state != State.FALLING && state != State.DEAD) {
            state = State.FALLING;
        }
    }

    /** Marks a falling bat as landed on the floor. */
    public void land() {
        if (state == State.FALLING) {
            state = State.DEAD;
        }
    }
}
