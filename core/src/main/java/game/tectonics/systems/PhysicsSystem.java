package game.tectonics.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.physics.box2d.World;
import game.tectonics.Mapper;

public class PhysicsSystem {
    /** I don't know what this means; tweak it if physics breaks? */
    private static final int BOX2D_VELOCITY_ITERATIONS = 8;
    /** I don't know what this means; tweak it if physics breaks? */
    private static final int BOX2D_POSITION_ITERATIONS = 2;
    /** The maximum allowed speed of players and zombies. */
    private static final float MAX_SPEED = 5.0f;
    /** The acceleration of a player or zombie walking. */
    private static final float WALKING_ACCELERATION = 5.0f;
    /**
     * <p>The length of a time step in seconds (for physics and game logic).
     *
     * <p>Discrete time steps are more stable than dynamic ones, and stability
     * is important if we don't want puzzle solutions to be sensitive to frame rate.
     *
     * <p>Making this small still allows high refresh rate displays or precise inputs
     * to have a precise effect (but takes away some of the grace period if
     * frame-perfect inputs are relevant, which they probably won't ever be
     * for this game).
     */
    private static final float TIME_STEP = 1/240f;

    private final Engine engine;
    private final World world;

    /**
     * The amount of time that has passed beyond a time step that is still
     * too small to justify another time step; hold it over until the next update.
     */
    private double accumulatedTime;

    /** PhysicsSystem does not take ownership of or dispose of Engine or World. */
    public PhysicsSystem(Engine engine, World world) {
        this.engine = engine;
        this.world = world;
    }

    public void update(float delta) {
        accumulatedTime += delta;
        while (accumulatedTime >= TIME_STEP) {
            updateControllableEntities();
            world.step(TIME_STEP, BOX2D_VELOCITY_ITERATIONS, BOX2D_POSITION_ITERATIONS);
            updatePositions();
            accumulatedTime -= TIME_STEP;
        }
    }

    private void updateControllableEntities() {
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

    /**
     * ensure that all position components are up to date with the physics world
     * after running the physics engine.
     */
    private void updatePositions() {
        for (Entity entity : engine.getEntitiesFor(Mapper.collidableFamily)) {
            var pos = Mapper.position.get(entity);
            var body = Mapper.collision.get(entity).body();
            var newPosition = body.getPosition();
            pos.x = newPosition.x;
            pos.y = newPosition.y;
        }
    }
}
