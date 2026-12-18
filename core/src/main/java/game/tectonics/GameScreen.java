package game.tectonics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import game.tectonics.cave.Cavern;
import game.tectonics.systems.VisibleSystem;

/**
 * The screen visible during gameplay.
 *
 * GameScreen is responsible for displaying the game world and setting up
 * the input processor. Additionally, the render loop drives game updates.
 * However, it is not itself responsible for implementing any game logic
 * or asset loading.
 */
public class GameScreen implements Screen {
    public static final int PIXELS_PER_TILE = 16;
    public static final float VIEWPORT_WIDTH_TILES = Cavern.MINIMUM_WIDTH_TILES;
    public static final float VIEWPORT_WIDTH_PIXELS =
        PIXELS_PER_TILE * VIEWPORT_WIDTH_TILES;
    public static final float VIEWPORT_HEIGHT_TILES =
        Cavern.MINIMUM_HEIGHT_TILES
        // We can't *quite* fit 40x23 tiles in 16:9; we have to do 40x22.5 instead.
        - 0.5f;
    public static final float VIEWPORT_HEIGHT_PIXELS =
        PIXELS_PER_TILE * VIEWPORT_HEIGHT_TILES;

    private final GameInstance instance;
    private final VisibleSystem visibleSystem;
    private final FitViewport viewport;
    private final OrthographicCamera camera;
    private final OrthoCachedTiledMapRenderer mapRenderer;
    private final Box2DDebugRenderer debugRenderer;
    private boolean enableDebugging = false;

    /**
     * @param instance Must be non-null.
     */
    public GameScreen(GameInstance instance) {
        this.instance = instance;
        var cavern = instance.getCavernInstance();
        this.visibleSystem = new VisibleSystem(cavern.getEngine());
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(VIEWPORT_WIDTH_TILES, VIEWPORT_HEIGHT_TILES, camera);
        // We don't use negative tile coordinates, so make sure only positive coordinates are in view.
        this.camera.translate(VIEWPORT_WIDTH_TILES / 2, VIEWPORT_HEIGHT_TILES / 2);
        this.mapRenderer = new OrthoCachedTiledMapRenderer(cavern.getCavern().tiledMap(), 1f/PIXELS_PER_TILE);
        this.debugRenderer = new Box2DDebugRenderer();
    }

    private class DebugInputProcessor extends InputAdapter {
        @Override
        public boolean keyUp(int keycode) {
            if (keycode == Keys.GRAVE) {
                enableDebugging = !enableDebugging;
                return true;
            }
            return false;
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(
            new InputMultiplexer(
                new DebugInputProcessor(),
                new PlayerInputProcessor(
                    instance.getCavernInstance().getPlayerControls())));
    }

    @Override
    public void render(float delta) {
        // The libGDX docs describe this as avoiding a "spiral of death" on slow machines.
        // This seems unlikely to me as this game is very mechanically light, but in the
        // mean time it also helps with us not dealing with pauses or minimization properly yet.
        delta = Math.min(delta, 0.25f);
        // logic
        instance.update(delta);

        // drawing
        viewport.apply();
        ScreenUtils.clear(Color.BLACK);
        renderMap();
        visibleSystem.render(camera, delta);
        renderPhysicsDebugging();
    }

    /** render the tile map of the current cavern. */
    private void renderMap() {
        mapRenderer.setView(camera);
        mapRenderer.render();
    }

    /** render the Box2D physics debugging information if debugging is enabled. */
    private void renderPhysicsDebugging() {
        if (enableDebugging) {
            debugRenderer.render(instance.getCavernInstance().getWorld(), camera.combined);
        }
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
        visibleSystem.dispose();
        mapRenderer.dispose();
    }
}
