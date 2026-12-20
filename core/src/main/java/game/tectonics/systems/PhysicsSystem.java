package game.tectonics.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;
import game.tectonics.Mapper;
import game.tectonics.components.CollisionComponent;

public class PhysicsSystem {
    /** I don't know what this means; tweak it if physics breaks? */
    private static final int BOX2D_VELOCITY_ITERATIONS = 8;
    /** I don't know what this means; tweak it if physics breaks? */
    private static final int BOX2D_POSITION_ITERATIONS = 2;
    /** The maximum allowed walking speed of players and zombies. */
    private static final float MAX_WALK_SPEED = 5.0f;
    /** The acceleration of a player or zombie walking. */
    private static final float WALKING_ACCELERATION = 5.0f;
    /** The maximum allowed running speed of the player on the ground. */
    private static final float MAX_RUN_SPEED = 7.0f;
    /** The acceleration of the player running on the ground. */
    private static final float RUNNING_ACCELERATION = 6.0f;
    /** Horizontal deceleration when no directional key is held on the ground (tiles/s^2). */
    private static final float GROUND_DECEL = 30.0f;
    /** Horizontal deceleration when no directional key is held in the air (tiles/s^2). */
    private static final float AIR_DECEL = 4.0f;
    /** Horizontal deceleration when reversing direction on the ground (tiles/s^2). */
    private static final float GROUND_TURN_DECEL = 35.0f;
    /** Horizontal deceleration when reversing direction in the air (tiles/s^2). */
    private static final float AIR_TURN_DECEL = 15.0f;
    /** Target jump peak height in tiles (scaled automatically to effective ascent gravity). */
    private static final float JUMP_HEIGHT_TILES = 3.5f;
    /** Multiplier applied to upward velocity when jump is released early. */
    private static final float JUMP_CUT_MULTIPLIER = 0.5f;
    /**
     * Gravity multiplier applied while rising. Increasing this raises launch velocity
     * and shortens time-to-apex without affecting ground friction (since vy == 0 on floor).
     * Relative to world gravity (currently -2.0f in Cavern).
     */
    private static final float ASCENT_GRAVITY_MULTIPLIER = 12.0f;
    /**
     * Gravity multiplier applied while falling for a snappier arc.
     * Relative to world gravity (currently -2.0f in Cavern).
     */
    private static final float FALL_GRAVITY_MULTIPLIER = 16.0f;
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

    /**
     * Set when a player hurtbox overlaps a zombie hitbox during a physics step.
     * Checked outside {@code world.step} because Box2D locks the world during callbacks.
     */
    private boolean resetRequested;

    /** PhysicsSystem does not take ownership of or dispose of Engine or World. */
    public PhysicsSystem(Engine engine, World world) {
        this.engine = engine;
        this.world = world;
        installGroundContactListener();
    }

    private void installGroundContactListener() {
        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                Fixture a = contact.getFixtureA();
                Fixture b = contact.getFixtureB();
                handleGroundContact(a, b, true);
                handleGroundContact(b, a, true);
                // Box2D does not guarantee fixture order in contacts, so check both pairings.
                handlePlayerZombieContact(a, b);
                handlePlayerZombieContact(b, a);
            }

            @Override
            public void endContact(Contact contact) {
                handleGroundContact(contact.getFixtureA(), contact.getFixtureB(), false);
                handleGroundContact(contact.getFixtureB(), contact.getFixtureA(), false);
            }

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {}

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }

    private static void handleGroundContact(Fixture sensorCandidate, Fixture other, boolean begin) {
        if (other.isSensor()) return;
        if (sensorCandidate.getUserData() instanceof CollisionComponent.FootSensor foot) {
            if (begin) {
                foot.collision().beginGroundContact();
            } else {
                foot.collision().endGroundContact();
            }
        }
    }

    /**
     * Flags a cavern reset if the given ordered pair of fixtures represents a player
     * hurtbox overlapping a zombie hitbox. Only sets a flag because Box2D forbids
     * disposing or modifying bodies while {@code world.step} is running.
     */
    private void handlePlayerZombieContact(Fixture hurtboxCandidate, Fixture hitboxCandidate) {
        if (hurtboxCandidate.getUserData() instanceof CollisionComponent.PlayerHurtbox
            && hitboxCandidate.getUserData() instanceof CollisionComponent.ZombieHitbox) {
            resetRequested = true;
        }
    }

    /**
     * Returns whether a player–zombie overlap has requested resetting the cavern.
     */
    public boolean isResetRequested() {
        return resetRequested;
    }

    public void update(float delta) {
        accumulatedTime += delta;
        while (accumulatedTime >= TIME_STEP) {
            updateControllableEntities();
            world.step(TIME_STEP, BOX2D_VELOCITY_ITERATIONS, BOX2D_POSITION_ITERATIONS);
            if (resetRequested) {
                // Stop immediately and clear leftover time so no extra steps run on a
                // cavern instance that is about to be disposed and replaced.
                accumulatedTime = 0;
                return;
            }
            updatePositions();
            accumulatedTime -= TIME_STEP;
        }
    }

    private void updateControllableEntities() {
        float gravityY = world.getGravity().y;
        for (Entity entity : engine.getEntitiesFor(Mapper.controllableFamily)) {
            var controllable = Mapper.controllable.get(entity);
            var collision = Mapper.collision.get(entity);
            var body = collision.body();
            var vel = body.getLinearVelocity();

            boolean grounded = collision.isGrounded();
            boolean wantsRun = controllable.isRunHeld() && grounded;
            controllable.setRunning(wantsRun && controllable.getMovingX() != 0);
            float maxSpeed = wantsRun ? MAX_RUN_SPEED : MAX_WALK_SPEED;
            float accel = wantsRun ? RUNNING_ACCELERATION : WALKING_ACCELERATION;

            if (controllable.isMovingRight()) {
                if (vel.x < 0f) {
                    decelerateHorizontallyToward(body, vel.x, vel.y, 0f,
                        grounded ? GROUND_TURN_DECEL : AIR_TURN_DECEL);
                } else if (vel.x < maxSpeed) {
                    body.applyForceToCenter(accel, 0f, true);
                } else if (grounded && vel.x > maxSpeed) {
                    decelerateHorizontallyToward(body, vel.x, vel.y, maxSpeed, GROUND_DECEL);
                }
            } else if (controllable.isMovingLeft()) {
                if (vel.x > 0f) {
                    decelerateHorizontallyToward(body, vel.x, vel.y, 0f,
                        grounded ? GROUND_TURN_DECEL : AIR_TURN_DECEL);
                } else if (vel.x > -maxSpeed) {
                    body.applyForceToCenter(-accel, 0f, true);
                } else if (grounded && vel.x < -maxSpeed) {
                    decelerateHorizontallyToward(body, vel.x, vel.y, -maxSpeed, GROUND_DECEL);
                }
            } else if (vel.x != 0f) {
                decelerateHorizontallyToward(body, vel.x, vel.y, 0f,
                    grounded ? GROUND_DECEL : AIR_DECEL);
            }

            controllable.updateJumpTimers(TIME_STEP, grounded);
            if (controllable.consumeJumpIfReady() && gravityY < 0f) {
                float ascentGravity = -gravityY * ASCENT_GRAVITY_MULTIPLIER;
                float targetVy = (float) Math.sqrt(2.0 * ascentGravity * JUMP_HEIGHT_TILES);
                float impulse = body.getMass() * (targetVy - vel.y);
                var center = body.getWorldCenter();
                body.applyLinearImpulse(0f, impulse, center.x, center.y, true);
            }

            if (controllable.consumeJumpCut()) {
                float currentVy = body.getLinearVelocity().y;
                if (currentVy > 0f) {
                    body.setLinearVelocity(body.getLinearVelocity().x, currentVy * JUMP_CUT_MULTIPLIER);
                }
            }

            float currentVy = body.getLinearVelocity().y;
            if (gravityY < 0f) {
                if (currentVy > 0f) {
                    float extraForceY = body.getMass() * gravityY * (ASCENT_GRAVITY_MULTIPLIER - 1f);
                    body.applyForceToCenter(0f, extraForceY, true);
                } else if (currentVy < 0f) {
                    float extraForceY = body.getMass() * gravityY * (FALL_GRAVITY_MULTIPLIER - 1f);
                    body.applyForceToCenter(0f, extraForceY, true);
                }
            }
        }
    }

    private static void decelerateHorizontallyToward(
        Body body,
        float vx,
        float vy,
        float targetVx,
        float decel
    ) {
        float step = decel * TIME_STEP;
        float nextVx = vx > targetVx
            ? Math.max(targetVx, vx - step)
            : Math.min(targetVx, vx + step);
        body.setLinearVelocity(nextVx, vy);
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
