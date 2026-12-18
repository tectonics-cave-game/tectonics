package game.tectonics.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import game.tectonics.Mapper;

public class VisibleSystem {
    private final Engine engine;
    private final SpriteBatch spriteBatch;

    public VisibleSystem(Engine engine) {
        this.engine = engine;
        this.spriteBatch = new SpriteBatch();
    }

    /** render all entities that are visible and have a position. */
    public void render(Camera camera) {
        updateControllableSpriteFacing();
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        for (Entity entity : engine.getEntitiesFor(Mapper.visibleFamily)) {
            var pos = Mapper.position.get(entity);
            var vis = Mapper.visible.get(entity);
            // Entity coordinates are given by the center of the entity, but sprite coordinates are given
            // by the lower-left corner. We offset the position before drawing.
            vis.sprite().setPosition(pos.x - vis.sprite().getWidth() / 2f, pos.y - vis.sprite().getHeight() / 2f);
            vis.sprite().draw(spriteBatch);
        }
        spriteBatch.end();
    }

    /** make controllable sprites face the direction that they're trying to move. */
    private void updateControllableSpriteFacing() {
        for (Entity entity : engine.getEntitiesFor(Mapper.visibleControllable)) {
            var controls = Mapper.controllable.get(entity);
            var vis = Mapper.visible.get(entity);
            if (controls.isMovingRight()) {
                vis.sprite().setFlip(false, false);
            } else if (controls.isMovingLeft()) {
                vis.sprite().setFlip(true, false);
            }
            // Otherwise, leave the sprite facing the way it already was.
        }
    }

    public void dispose() {
        spriteBatch.dispose();
    }
}
