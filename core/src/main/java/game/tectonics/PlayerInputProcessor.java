package game.tectonics;

import java.util.function.Supplier;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

import game.tectonics.components.ControllableComponent;
import game.tectonics.components.GrappleComponent;

public class PlayerInputProcessor extends InputAdapter {
    // Look up components dynamically so input stays attached after a cavern reset
    // replaces the player entity and its components.
    private final Supplier<ControllableComponent> controlsSupplier;
    private final Supplier<GrappleComponent> grappleSupplier;
    private final Viewport viewport;
    private final Vector2 touchWorldPos = new Vector2();

    /**
     * Creates an input processor backed by suppliers for the active player components.
     *
     * @param controlsSupplier returns the current cavern instance's player controls
     * @param grappleSupplier returns the current cavern instance's player grapple state
     * @param viewport used to convert mouse screen coordinates into tile/world coordinates
     */
    public PlayerInputProcessor(
        Supplier<ControllableComponent> controlsSupplier,
        Supplier<GrappleComponent> grappleSupplier,
        Viewport viewport
    ) {
        this.controlsSupplier = controlsSupplier;
        this.grappleSupplier = grappleSupplier;
        this.viewport = viewport;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) {
            touchWorldPos.set(screenX, screenY);
            viewport.unproject(touchWorldPos);
            grappleSupplier.get().requestGrapple(touchWorldPos.x, touchWorldPos.y);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        ControllableComponent controls = controlsSupplier.get();
        if (keycode == Input.Keys.SPACE) {
            controls.releaseJump();
            return true;
        }
        if (keycode == Input.Keys.A) {
            controls.stopMovingLeft();
            return true;
        }
        if (keycode == Input.Keys.S && controls.isMovingDown()) {
            controls.stopMovingVertically();
            return true;
        }
        if (keycode == Input.Keys.D) {
            controls.stopMovingRight();
            return true;
        }
        if (keycode == Input.Keys.SHIFT_LEFT) {
            controls.stopHoldingShiftLeft();
            return true;
        }
        if (keycode == Input.Keys.SHIFT_RIGHT) {
            controls.stopHoldingShiftRight();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyDown(int keycode) {
        ControllableComponent controls = controlsSupplier.get();
        if (keycode == Input.Keys.SPACE) {
            controls.requestJump();
            return true;
        }
        if (keycode == Input.Keys.A) {
            controls.startMovingLeft();
            return true;
        }
        if (keycode == Input.Keys.S) {
            controls.startMovingDown();
            return true;
        }
        if (keycode == Input.Keys.D) {
            controls.startMovingRight();
            return true;
        }
        if (keycode == Input.Keys.SHIFT_LEFT) {
            controls.startHoldingShiftLeft();
            return true;
        }
        if (keycode == Input.Keys.SHIFT_RIGHT) {
            controls.startHoldingShiftRight();
            return true;
        }
        return false;
    }
}
