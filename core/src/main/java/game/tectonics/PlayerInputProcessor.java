package game.tectonics;

import java.util.function.Supplier;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

import game.tectonics.components.ControllableComponent;

public class PlayerInputProcessor extends InputAdapter {
    // Look up controls dynamically so input stays attached after a cavern reset
    // replaces the player entity and its ControllableComponent.
    private final Supplier<ControllableComponent> controlsSupplier;

    /**
     * Creates an input processor backed by a supplier for the active player controls.
     *
     * @param controlsSupplier returns the current cavern instance's player controls
     */
    public PlayerInputProcessor(Supplier<ControllableComponent> controlsSupplier) {
        this.controlsSupplier = controlsSupplier;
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
