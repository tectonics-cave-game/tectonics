package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

/**
 * Tracks grappling-hook input requests, active pull state, and post-release cooldown
 * for an entity (currently only the player).
 */
public class GrappleComponent implements Component {
    private enum State {
        IDLE,
        PULLING
    }

    private State state;
    private boolean grappleRequested;
    private float targetX;
    private float targetY;
    private final Vector2 anchor;
    private float pullElapsed;
    private float cooldownTimer;

    public GrappleComponent() {
        this.state = State.IDLE;
        this.anchor = new Vector2();
    }

    /** Records a grapple aim target in world coordinates unless already pulling or on cooldown. */
    public void requestGrapple(float worldX, float worldY) {
        if (isPulling() || isOnCooldown()) {
            return;
        }
        this.grappleRequested = true;
        this.targetX = worldX;
        this.targetY = worldY;
    }

    public boolean hasPendingRequest() {
        return grappleRequested;
    }

    /** Consumes the pending request flag; targetX() and targetY() retain the last target. */
    public boolean consumeRequest() {
        boolean pending = grappleRequested;
        grappleRequested = false;
        return pending;
    }

    public float targetX() {
        return targetX;
    }

    public float targetY() {
        return targetY;
    }

    /** Begins a straight-line pull toward the given world-space terrain anchor point. */
    public void startPull(float anchorX, float anchorY) {
        this.state = State.PULLING;
        this.anchor.set(anchorX, anchorY);
        this.pullElapsed = 0f;
    }

    /** Ends the active pull and starts the post-release cooldown timer. */
    public void release(float cooldownSeconds) {
        this.state = State.IDLE;
        this.pullElapsed = 0f;
        this.cooldownTimer = Math.max(0f, cooldownSeconds);
    }

    public void tickTimers(float delta) {
        if (cooldownTimer > 0f) {
            cooldownTimer = Math.max(0f, cooldownTimer - delta);
        }
        if (isPulling()) {
            pullElapsed += delta;
        }
    }

    public boolean isPulling() {
        return state == State.PULLING;
    }

    public boolean isOnCooldown() {
        return cooldownTimer > 0f;
    }

    public Vector2 getAnchor() {
        return anchor;
    }

    public float getPullElapsed() {
        return pullElapsed;
    }
}
