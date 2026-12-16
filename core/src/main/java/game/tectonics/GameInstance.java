package game.tectonics;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.InputProcessor;

import javax.naming.ldap.Control;

public class GameInstance {
    private final Engine engine;
    private final Entity player;
    private final PlayerInputProcessor playerInputProcessor;

    /**
     * Create a new GameInstance.
     * @param engine An Ashley Engine instance, non-null.
     * @param player An entity with a position and controllable component. Must be added to the engine.
     * @param playerInputProcessor A PlayerInputProcessor initialized with the player's ControllableComponent.
     */
    public GameInstance(
        Engine engine,
        Entity player,
        PlayerInputProcessor playerInputProcessor
    ) {
        this.engine = engine;
        this.player = player;
        this.playerInputProcessor = playerInputProcessor;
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
        return new GameInstance(engine, player, playerInputProcessor);
    }

    public Engine getEngine() {
        return engine;
    }

    public Entity getPlayer() {
        return player;
    }

    public InputProcessor getInputProcessor() {
        return playerInputProcessor;
    }
}
