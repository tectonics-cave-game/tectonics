package game.tectonics;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;

public class PlayerInputProcessor extends InputAdapter {
    private final ControllableComponent controllableComponent;

    public PlayerInputProcessor(ControllableComponent controllableComponent) {
        this.controllableComponent = controllableComponent;
    }

    @Override
    public boolean keyUp(int keycode) {
        if (keycode == Input.Keys.W && controllableComponent.isMovingUp()) {
            controllableComponent.stopMovingVertically();
            return true;
        }
        if (keycode == Input.Keys.A && controllableComponent.isMovingLeft()) {
            controllableComponent.stopMovingHorizontally();
            return true;
        }
        if (keycode == Input.Keys.S &&  controllableComponent.isMovingDown()) {
            controllableComponent.stopMovingVertically();
            return true;
        }
        if (keycode == Input.Keys.D && controllableComponent.isMovingRight()) {
            controllableComponent.stopMovingHorizontally();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.W) {
            controllableComponent.startMovingUp();
            return true;
        }
        if (keycode == Input.Keys.A) {
            controllableComponent.startMovingLeft();
            return true;
        }
        if (keycode == Input.Keys.S) {
            controllableComponent.startMovingDown();
            return true;
        }
        if (keycode == Input.Keys.D) {
            controllableComponent.startMovingRight();
            return true;
        }
        return false;
    }
}
