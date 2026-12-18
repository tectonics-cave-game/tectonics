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
    /**
     * The length of a time step in seconds (for physics and game logic).
     *
     * Discrete time steps are more stable than dynamic ones, and stability
     * is important if we don't want puzzle solutions to be sensitive to frame rate.
     *
     * Making this small still allows high refresh rate displays or precise inputs
     * to have a precise effect (but takes away some of the grace period if
     * frame-perfect inputs are relevant, which they probably won't ever be
     * for this game).
     */
    public static final float TIME_STEP = 1/240f;
    /** I don't know what this means; tweak it if physics breaks? */
    public static final int BOX2D_VELOCITY_ITERATIONS = 8;
    /** I don't know what this means; tweak it if physics breaks? */
    public static final int BOX2D_POSITION_ITERATIONS = 2;
    /** The maximum allowed speed of players and zombies. */
    public static final float MAX_SPEED = 5.0f;
    /** The acceleration of a player or zombie walking. */
    public static final float WALKING_ACCELERATION = 5.0f;

    private final Engine engine;
    @SuppressWarnings("unused")
    private final EntityBuilder entityBuilder;
    private final Assets assets;
    private final Entity player;
    private Cavern cavern;

    /**
     * The amount of time that has passed beyond a time step that is still
     * too small to justify another time step; hold it over until the next update.
     */
    private float accumulatedTime = 0.0f;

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
        // Temporary test bat to verify atlas animations.
        entityBuilder.buildBat(20f, 12f);
        Cavern cavern = assets.makeDefaultCavern(player);
        return new GameInstance(engine, entityBuilder, assets, player, cavern);
    }

    /**
     * Update all game mechanics.
     * @param delta The amount of time that has passed since the previous update
     *              in seconds, not counting time that passed when the game was paused.
     */
    public void update(float delta) {
        delta += accumulatedTime;
        for (; delta >= TIME_STEP; delta -= TIME_STEP) {
            updateControllableEntities(TIME_STEP);
            updatePhysics(delta);
        }
        accumulatedTime = delta;
    }

    private void updateControllableEntities(float delta) {
        for (Entity entity : engine.getEntitiesFor(Mapper.controllableFamily)) {
            var controllable = Mapper.controllable.get(entity);
            var body = Mapper.collision.get(entity).body();
            if (body.getLinearVelocity().x < MAX_SPEED && controllable.isMovingRight()) {
                body.applyForceToCenter(WALKING_ACCELERATION, 0, true);
            } else if (body.getLinearVelocity().x > -MAX_SPEED && controllable.isMovingLeft()) {
                body.applyForceToCenter(-WALKING_ACCELERATION, 0, true);
            }
            if (body.getLinearVelocity().y < MAX_SPEED && controllable.isMovingUp()) {
                body.applyForceToCenter(0, WALKING_ACCELERATION, true);
            } else if (body.getLinearVelocity().y > -MAX_SPEED && controllable.isMovingDown()) {
                body.applyForceToCenter(0, -WALKING_ACCELERATION, true);
            }
        }
    }

    private void updatePhysics(float delta) {
        cavern.getWorld().step(
            delta,
            GameInstance.BOX2D_VELOCITY_ITERATIONS,
            GameInstance.BOX2D_POSITION_ITERATIONS
        );
        updatePositions();

    }

    /**
     * ensure that all position components are up to date with the physics world
     * after running the physics engine.
     */
    private void updatePositions() {
        for (Entity entity : engine.getEntitiesFor(Mapper.collidableFamily)) {
            var pos = Mapper.position.get(entity);
            var body = Mapper.collision.get(entity).body();
            var new_pos = body.getPosition();
            pos.x = new_pos.x;
            pos.y = new_pos.y;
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
        cavern.dispose();
    }
}
