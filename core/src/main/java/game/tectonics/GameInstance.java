package game.tectonics;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

import javax.naming.ldap.Control;

public class GameInstance {
    private final AssetManager assetManager;
    private final Engine engine;
    private final Entity player;
    private final PlayerInputProcessor playerInputProcessor;
    private Cavern cavern;

    /**
     * Create a new GameInstance.
     * @param engine An Ashley Engine instance, non-null.
     * @param player An entity with a position and controllable component. Must be added to the engine.
     * @param playerInputProcessor A PlayerInputProcessor initialized with the player's ControllableComponent.
     */
    public GameInstance(
        AssetManager assetManager,
        Engine engine,
        Entity player,
        PlayerInputProcessor playerInputProcessor,
        Cavern cavern
    ) {
        this.assetManager = assetManager;
        this.engine = engine;
        this.player = player;
        this.playerInputProcessor = playerInputProcessor;
        this.cavern = cavern;
    }

    /**
     * Create a new GameInstance with default values.
     * @return the GameInstance.
     */
    public static GameInstance create() {
        Engine engine = new Engine();
        Entity player = new Entity();
        ControllableComponent controllableComponent = new ControllableComponent();
        player.add(new PositionComponent(10.0f, 10.0f));
        player.add(controllableComponent);
        PlayerInputProcessor playerInputProcessor =
            new PlayerInputProcessor(controllableComponent);
        engine.addEntity(player);
        AssetManager assetManager = new AssetManager();
        assetManager.setLoader(TiledMap .class, new TmxMapLoader(new InternalFileHandleResolver()));
        assetManager.load("level representation test.tmx", TiledMap.class);
        assetManager.finishLoading();
        Cavern cavern = new Cavern(assetManager.get("level representation test.tmx"));
        return new GameInstance(assetManager, engine, player, playerInputProcessor, cavern);
    }

    public AssetManager getAssetManager() { return assetManager; }

    public Engine getEngine() {
        return engine;
    }

    public Entity getPlayer() {
        return player;
    }

    public InputProcessor getInputProcessor() {
        return playerInputProcessor;
    }

    public Cavern getCavern() { return cavern; }
}
