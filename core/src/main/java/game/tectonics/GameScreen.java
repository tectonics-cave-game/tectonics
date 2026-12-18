package game.tectonics;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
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
    public static final int PIXELS_PER_TILE = 16;
    public static final float VIEWPORT_WIDTH_TILES = Cavern.MINIMUM_CAVERN_WIDTH_TILES;
    public static final float VIEWPORT_WIDTH_PIXELS =
        PIXELS_PER_TILE * VIEWPORT_WIDTH_TILES;
    public static final float VIEWPORT_HEIGHT_TILES =
        Cavern.MINIMUM_CAVERN_HEIGHT_TILES
        // We can't *quite* fit 40x23 tiles in 16:9; we have to do 40x22.5 instead.
        - 0.5f;
    public static final float VIEWPORT_HEIGHT_PIXELS =
        PIXELS_PER_TILE * VIEWPORT_HEIGHT_TILES;

    private final GameInstance instance;
    private final SpriteBatch spriteBatch;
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
        this.spriteBatch = new SpriteBatch();
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(VIEWPORT_WIDTH_TILES, VIEWPORT_HEIGHT_TILES, camera);
        // We don't use negative tile coordinates, so make sure only positive coordinates are in view.
        this.camera.translate(VIEWPORT_WIDTH_TILES / 2, VIEWPORT_HEIGHT_TILES / 2);
        this.mapRenderer = new OrthoCachedTiledMapRenderer(instance.getCavern().getTiledMap(), 1f/PIXELS_PER_TILE);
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
                    Mapper.controllable.get(instance.getPlayer()))));
    }

    @Override
    public void render(float delta) {
        // The libGDX docs describe this as avoiding a "spiral of death" on slow machines.
        // This seems unlikely to me as this game is very mechanically light, but in the
        // mean time it also helps with us not dealing with pauses or minimization properly yet.
        delta = Math.min(delta, 0.25f);
        // logic
        instance.update(delta);
        updateAnimations(delta);
        updateControllableSpriteFacing();

        // drawing
        viewport.apply();
        spriteBatch.setProjectionMatrix(camera.combined);
        ScreenUtils.clear(Color.BLACK);
        renderMap();
        spriteBatch.begin();
        renderVisibleEntities();
        spriteBatch.end();
        renderPhysicsDebugging();
    }

    /** advance animation timers for all animated entities. */
    private void updateAnimations(float delta) {
        for (Entity entity : instance.getEngine().getEntitiesFor(Mapper.animatedFamily)) {
            var anim = Mapper.animated.get(entity);
            anim.update(delta);
            var vis = Mapper.visible.get(entity);
            TextureRegion frame = anim.getCurrentFrame();
            if (!(frame instanceof TextureAtlas.AtlasRegion)) {
                boolean flipX = vis.sprite().isFlipX();
                boolean flipY = vis.sprite().isFlipY();
                vis.sprite().setRegion(frame);
                vis.sprite().setFlip(flipX, flipY);
            }
        }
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
            var sprite = vis.sprite();
            // Entity coordinates are given by the center of the entity, but sprite coordinates are given
            // by the lower-left corner. We offset the position before drawing.
            float left = pos.x - sprite.getWidth() / 2f;
            float bottom = pos.y - sprite.getHeight() / 2f;
            var anim = Mapper.animated.get(entity);
            if (anim != null && anim.getCurrentFrame() instanceof TextureAtlas.AtlasRegion region) {
                drawAtlasRegion(region, left, bottom, sprite.getWidth(), sprite.getHeight(),
                    sprite.isFlipX(), sprite.isFlipY());
            } else {
                sprite.setPosition(left, bottom);
                sprite.draw(spriteBatch);
            }
        }
    }

    /** draw a trimmed AtlasRegion preserving its original frame bounds and flip state. */
    private void drawAtlasRegion(
        TextureAtlas.AtlasRegion region,
        float left,
        float bottom,
        float width,
        float height,
        boolean flipX,
        boolean flipY
    ) {
        float scaleX = width / region.originalWidth;
        float scaleY = height / region.originalHeight;
        float drawWidth = region.packedWidth * scaleX;
        float drawHeight = region.packedHeight * scaleY;
        float offsetX = (flipX
            ? region.originalWidth - region.offsetX - region.packedWidth
            : region.offsetX) * scaleX;
        float offsetY = (flipY
            ? region.originalHeight - region.offsetY - region.packedHeight
            : region.offsetY) * scaleY;

        float drawX = flipX ? left + offsetX + drawWidth : left + offsetX;
        float drawY = flipY ? bottom + offsetY + drawHeight : bottom + offsetY;
        spriteBatch.draw(
            region,
            drawX,
            drawY,
            flipX ? -drawWidth : drawWidth,
            flipY ? -drawHeight : drawHeight
        );
    }

    /** render the tile map of the current cavern. */
    private void renderMap() {
        mapRenderer.setView(camera);
        mapRenderer.render();
    }

    /** render the Box2D physics debugging information if debugging is enabled. */
    private void renderPhysicsDebugging() {
        if (enableDebugging) {
            debugRenderer.render(instance.getCavern().getWorld(), camera.combined);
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
        spriteBatch.dispose();
        mapRenderer.dispose();
    }
}
