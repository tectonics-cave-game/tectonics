package game.tectonics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen implements Screen {
    private final GameInstance instance;
    private Texture playerTexture;
    private Sprite playerSprite;
    private SpriteBatch spriteBatch;
    private FitViewport viewport;
    private OrthographicCamera camera;

    /**
     *
     * @param instance Must be non-null.
     */
    public GameScreen(GameInstance instance) {
        this.instance = instance;
    }

    @Override
    public void show() {
        // Prepare your screen here.
        Gdx.input.setInputProcessor(instance.getInputProcessor());

        playerTexture = new Texture("player/snake.png");
        playerSprite = new Sprite(playerTexture, 512, 512);
        var playerPosition = instance.getPlayer().getComponent(PositionComponent.class);
        playerSprite.setPosition(playerPosition.x, playerPosition.y);
        // make the sprite a little under a tile wide and under two tiles tall
        playerSprite.setScale(24f/512f, 32f/512f);
        // face right by default (the sprite itself faces left).
        playerSprite.setFlip(true, false);

        spriteBatch = new SpriteBatch();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1280, 720);
        viewport = new FitViewport(1280, 720, camera);
    }

    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
        var playerControllable = instance.getPlayer().getComponent(ControllableComponent.class);
        var playerPosition = instance.getPlayer().getComponent(PositionComponent.class);
        playerPosition.x += 100.0f * playerControllable.getMovingX() * delta;
        // Negative because downwards is positive.
        playerPosition.y += -100.0f * playerControllable.getMovingY() * delta;
        if (playerControllable.getMovingX() > 0) {
            playerSprite.setFlip(true, false);
        } else if (playerControllable.getMovingX() < 0) {
            playerSprite.setFlip(false, false);
        }
        ScreenUtils.clear(Color.BLACK);

        MapRenderer mapRenderer = new OrthoCachedTiledMapRenderer(instance.getCavern().getTiledMap(), 2);
        mapRenderer.setView(camera);
        mapRenderer.render();

        playerSprite.setPosition(playerPosition.x, playerPosition.y);

        viewport.apply();
        spriteBatch.begin();
        playerSprite.draw(spriteBatch);
        spriteBatch.end();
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
