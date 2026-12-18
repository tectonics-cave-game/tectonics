package game.tectonics;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;

/**
 * The game instance represents the state of the game during gameplay.
 * It is responsible for the high-level update logic and providing an API
 * for other modules to access game state, but it does not manage
 * user input or visual state.
 */
public class GameInstance {
    private final Engine engine;
    @SuppressWarnings("unused")
    private final EntityBuilder entityBuilder;
    private final Assets assets;
    private final Entity player;
    private Cavern cavern;

    /**
     * Create a new GameInstance.
     *
     * Lots of invariants. It's private for a reason.
     */
    private GameInstance(
        Engine engine,
        EntityBuilder entityBuilder,
        Assets assets,
        Entity player,
        Cavern cavern
    ) {
        this.assets = assets;
        this.engine = engine;
        this.entityBuilder = entityBuilder;
        this.player = player;
        this.cavern = cavern;
    }

    /**
     * Create a new GameInstance with default values.
     * @return the GameInstance.
     */
    public static GameInstance create() {
        Engine engine = new Engine();
        Assets assets = Assets.load();
        EntityBuilder entityBuilder = new EntityBuilder(engine, assets);
        // starting position chosen arbitrarily; should be decided by starting room.
        Entity player = entityBuilder.buildPlayer(13f, 10.5f);
        Cavern cavern = assets.makeDefaultCavern();
        return new GameInstance(engine, entityBuilder, assets, player, cavern);
    }

    /**
     * Update all game mechanics.
     * @param delta The amount of time that has passed since the previous update
     *              in seconds, not counting time that passed when the game was paused.
     */
    public void update(float delta) {
        updateControllableEntities(delta);
    }

    private void updateControllableEntities(float delta) {
        for (Entity entity : engine.getEntitiesFor(Mapper.controllableFamily)) {
            var pos = Mapper.position.get(entity);
            var controllable = Mapper.controllable.get(entity);
            // Move at a speed of five tiles per second.
            pos.x += 5.0f * delta * controllable.getMovingX();
            pos.y += 5.0f * delta * controllable.getMovingY();
        }
    }

    public Assets getAssets() { return assets; }

    public Engine getEngine() {
        return engine;
    }

    public Entity getPlayer() {
        return player;
    }

    public Cavern getCavern() { return cavern; }

    public void dispose() {
        assets.dispose();
    }
}
