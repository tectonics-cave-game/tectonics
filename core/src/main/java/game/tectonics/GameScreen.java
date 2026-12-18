package game.tectonics;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * The screen visible during gameplay.
 *
 * GameScreen is responsible for displaying the game world and setting up
 * the input processor. Additionally, the render loop drives game updates.
 * However, it is not itself responsible for implementing any game logic
 * or asset loading.
 */
public class GameScreen implements Screen {
    private final GameInstance instance;
    private final SpriteBatch spriteBatch;
    private final FitViewport viewport;
    private final OrthographicCamera camera;

    /**
     * @param instance Must be non-null.
     */
    public GameScreen(GameInstance instance) {
        this.instance = instance;
        this.spriteBatch = new SpriteBatch();
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, 1280, 720);
        this.viewport = new FitViewport(1280, 720, camera);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(
            new PlayerInputProcessor(
                Mapper.controllable.get(instance.getPlayer())));
    }

    @Override
    public void render(float delta) {
        // logic
        instance.update(delta);
        updateControllableSpriteFacing();

        // drawing
        ScreenUtils.clear(Color.BLACK);
        spriteBatch.begin();
        renderMap();
        renderVisibleEntities();
        spriteBatch.end();
    }

    /** make controllable sprites face the direction that they're trying to move. */
    private void updateControllableSpriteFacing() {
        for (Entity entity : instance.getEngine().getEntitiesFor(Mapper.visibleControllable)) {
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

    /** render all entities that are visible and have a position. */
    private void renderVisibleEntities() {
        for (Entity entity : instance.getEngine().getEntitiesFor(Mapper.visibleFamily)) {
            var pos = Mapper.position.get(entity);
            var vis = Mapper.visible.get(entity);
            // TODO: separate world coordinates (tiles) from viewport coordinates (pixels) and translate here.
            vis.sprite().setPosition(pos.x, pos.y);
            vis.sprite().draw(spriteBatch);
        }
    }

    /** render the tile map of the current cavern. */
    private void renderMap() {
        MapRenderer mapRenderer = new OrthoCachedTiledMapRenderer(instance.getCavern().getTiledMap(), 2);
        mapRenderer.setView(camera);
        mapRenderer.render();
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your screen here. The parameters represent the new window size.
        viewport.update(width, height);
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        // Destroy screen's assets here.
    }
}
