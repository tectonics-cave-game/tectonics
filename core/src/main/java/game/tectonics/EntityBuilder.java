package game.tectonics;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;
import game.tectonics.components.AnimatedComponent;
import game.tectonics.components.BatComponent;
import game.tectonics.components.CollisionComponent;
import game.tectonics.components.ControllableComponent;
import game.tectonics.components.GrappleComponent;
import game.tectonics.components.PositionComponent;
import game.tectonics.components.VisibleComponent;

/**
 * responsible for building entities out of the components we've defined.
 * contains factory methods for every entity that we've defined.
 * should be used instead of calling Engine/Assets directly.
 */
public final class EntityBuilder {
    public static final float PLAYER_WIDTH = 2f/3f;
    public static final float PLAYER_HEIGHT = 5f/3f;

    public static final float ZOMBIE_WIDTH = 2f/3f;
    public static final float ZOMBIE_HEIGHT = 5f/3f;

    public static final float BAT_WIDTH = 2f;
    public static final float BAT_HEIGHT = 2f;

    // Slightly shrink combat sensors relative to the solid capsule so grazing
    // empty space around a sprite does not trigger an unfair cavern reset.
    private static final float COMBAT_SENSOR_WIDTH_SCALE = 0.85f;
    private static final float COMBAT_SENSOR_HEIGHT_SCALE = 0.9f;
    // Match trimmed pixel bounds inside the 32x32 bat frames so empty margins aren't lethal.
    public static final float BAT_HITBOX_WIDTH_SCALE = 0.75f;
    private static final float BAT_HITBOX_HEIGHT_SCALE = 0.6f;

    private final Engine engine;
    private final World world;
    private final Assets assets;

    public EntityBuilder(Engine engine, World world, Assets assets) {
        this.engine = engine;
        this.world = world;
        this.assets = assets;
    }

    /** builds a player entity.
     *
     * @param posX starting x positin
     * @param posY starting y positin
     */
    public Entity buildPlayer(float posX, float posY) {
        Body body = buildCapsuleBody(
            posX,
            posY,
            PLAYER_WIDTH,
            PLAYER_HEIGHT,
            CollisionCategories.PLAYER,
            CollisionCategories.TERRAIN
        );
        CollisionComponent collision = new CollisionComponent(body);
        addFootSensor(body, collision, PLAYER_WIDTH, PLAYER_HEIGHT);
        addSensorBox(
            body,
            PLAYER_WIDTH * COMBAT_SENSOR_WIDTH_SCALE,
            PLAYER_HEIGHT * COMBAT_SENSOR_HEIGHT_SCALE,
            CollisionCategories.PLAYER_HURTBOX,
            (short) (CollisionCategories.ZOMBIE_HITBOX | CollisionCategories.BAT_HITBOX),
            new CollisionComponent.PlayerHurtbox()
        );
        Entity player = engine.createEntity();
        // Separate solid collision (above) from damage detection (hurtbox sensor).
        player.add(new ControllableComponent());
        player.add(new GrappleComponent());
        player.add(new PositionComponent(body.getPosition().x, body.getPosition().y));
        player.add(new VisibleComponent(assets.makePlayerSprite()));
        player.add(collision);
        engine.addEntity(player);
        return player;
    }

    /**
     * Creates a non-rotating dynamic capsule body (a center box capped by top and bottom
     * circles) with the given dimensions and Box2D collision filter applied to all fixtures.
     *
     * @param posX starting x position
     * @param posY starting y position
     * @param width full capsule width in tiles
     * @param height full capsule height in tiles
     * @param categoryBits collision category assigned to every solid fixture on the body
     * @param maskBits collision mask specifying which categories the solid body collides with
     */
    private Body buildCapsuleBody(
        float posX,
        float posY,
        float width,
        float height,
        short categoryBits,
        short maskBits
    ) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.fixedRotation = true; // Prevent bodyDef from rolling
        bodyDef.linearDamping = 0.0f;
        bodyDef.position.set(
            // I already forgot why we're subtracting width / 2f.
            // Treat as sus if something isn't working right.
            posX - width / 2f,
            posY - height / 2f
        );

        // NOTE: Box2D setAsBox takes half-widths and half-heights, so divide by two.
        float radius = width / 2f;
        float boxHalfHeight = (height - width) / 2f;

        Body body = world.createBody(bodyDef);

        // Share the same filter and zero friction across all three capsule fixtures so
        // neither the box nor the rounded caps catch on walls or collide with excluded entities.
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.friction = 0.0f;
        fixtureDef.filter.categoryBits = categoryBits;
        fixtureDef.filter.maskBits = maskBits;

        // Middle rectangle (only the center box carries density/mass).
        PolygonShape box = new PolygonShape();
        box.setAsBox(radius, boxHalfHeight);
        fixtureDef.shape = box;
        fixtureDef.density = 1.0f;
        body.createFixture(fixtureDef);
        box.dispose();

        CircleShape circle = new CircleShape();
        circle.setRadius(radius);
        fixtureDef.shape = circle;
        fixtureDef.density = 0.0f;

        // Top circle
        circle.setPosition(new Vector2(0f, boxHalfHeight));
        body.createFixture(fixtureDef);
        // Bottom circle
        circle.setPosition(new Vector2(0f, -boxHalfHeight));
        body.createFixture(fixtureDef);

        circle.dispose();

        return body;
    }

    /**
     * Attaches a narrow foot sensor beneath a capsule body that only detects terrain
     * contacts to determine whether the entity is grounded.
     */
    private void addFootSensor(Body body, CollisionComponent collision, float width, float height) {
        FixtureDef sensorDef = new FixtureDef();
        sensorDef.isSensor = true;
        sensorDef.filter.categoryBits = CollisionCategories.FOOT_SENSOR;
        sensorDef.filter.maskBits = CollisionCategories.TERRAIN;
        PolygonShape sensorShape = new PolygonShape();
        // Narrower than the capsule so brushing a vertical wall doesn't count as grounded.
        sensorShape.setAsBox(width * 0.35f, 0.05f, new Vector2(0f, -height / 2f), 0f);
        sensorDef.shape = sensorShape;
        body.createFixture(sensorDef).setUserData(new CollisionComponent.FootSensor(collision));
        sensorShape.dispose();
    }

    /**
     * Attaches a centered rectangular sensor fixture for non-blocking overlap detection
     * (such as hurtboxes and hitboxes).
     *
     * @param body body that owns the sensor fixture
     * @param width full sensor width in tiles
     * @param height full sensor height in tiles
     * @param categoryBits collision category of this sensor
     * @param maskBits collision mask specifying which categories trigger overlap callbacks
     * @param userData marker object stored on the fixture for contact dispatch
     */
    private void addSensorBox(
        Body body,
        float width,
        float height,
        short categoryBits,
        short maskBits,
        Object userData
    ) {
        FixtureDef sensorDef = new FixtureDef();
        sensorDef.isSensor = true;
        sensorDef.filter.categoryBits = categoryBits;
        sensorDef.filter.maskBits = maskBits;
        PolygonShape sensorShape = new PolygonShape();
        // Box2D setAsBox expects half-width and half-height.
        sensorShape.setAsBox(width / 2f, height / 2f);
        sensorDef.shape = sensorShape;
        body.createFixture(sensorDef).setUserData(userData);
        sensorShape.dispose();
    }

    /** builds a bat entity.
     *
     * @param posX starting x positin
     * @param posY starting y positin
     */
    public Entity buildBat(float posX, float posY) {
        Entity bat = engine.createEntity();
        BatComponent batComponent = new BatComponent();
        Body body = buildBatBody(posX, posY, batComponent);
        AnimatedComponent animated = assets.buildBatAnimation();

        Sprite sprite = new Sprite(animated.getCurrentFrame());
        sprite.setSize(BAT_WIDTH, BAT_HEIGHT);

        bat.add(batComponent);
        bat.add(new CollisionComponent(body));
        bat.add(new PositionComponent(body.getPosition().x, body.getPosition().y));
        bat.add(new VisibleComponent(sprite));
        bat.add(animated);

        engine.addEntity(bat);
        return bat;
    }

    /**
     * Creates a kinematic bat body (unaffected by gravity and terrain while alive)
     * with a terrain-only solid fixture for landing after death and a lethal hitbox sensor.
     */
    private Body buildBatBody(float posX, float posY, BatComponent batComponent) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.KinematicBody;
        bodyDef.fixedRotation = true;
        bodyDef.position.set(posX, posY);
        Body body = world.createBody(bodyDef);

        float hitboxWidth = BAT_WIDTH * BAT_HITBOX_WIDTH_SCALE;
        float hitboxHeight = BAT_HEIGHT * BAT_HITBOX_HEIGHT_SCALE;

        FixtureDef solidDef = new FixtureDef();
        solidDef.density = 1.0f;
        solidDef.friction = 1.0f;
        solidDef.filter.categoryBits = CollisionCategories.BAT;
        solidDef.filter.maskBits = CollisionCategories.TERRAIN;
        PolygonShape solidShape = new PolygonShape();
        solidShape.setAsBox(hitboxWidth / 2f, hitboxHeight / 2f);
        solidDef.shape = solidShape;
        body.createFixture(solidDef).setUserData(new CollisionComponent.BatBody(batComponent));
        solidShape.dispose();

        addSensorBox(
            body,
            hitboxWidth,
            hitboxHeight,
            CollisionCategories.BAT_HITBOX,
            CollisionCategories.PLAYER_HURTBOX,
            new CollisionComponent.BatHitbox()
        );

        return body;
    }

    /** builds a zombie entity.
     *
     * @param posX starting x positin
     * @param posY starting y positin
     */
    public Entity buildZombie(float posX, float posY) {
        Entity zombie = engine.createEntity();
        Body body = buildCapsuleBody(
            posX,
            posY,
            ZOMBIE_WIDTH,
            ZOMBIE_HEIGHT,
            CollisionCategories.ZOMBIE,
            CollisionCategories.TERRAIN
        );
        CollisionComponent collision = new CollisionComponent(body);
        addFootSensor(body, collision, ZOMBIE_WIDTH, ZOMBIE_HEIGHT);
        addSensorBox(
            body,
            ZOMBIE_WIDTH * COMBAT_SENSOR_WIDTH_SCALE,
            ZOMBIE_HEIGHT * COMBAT_SENSOR_HEIGHT_SCALE,
            CollisionCategories.ZOMBIE_HITBOX,
            CollisionCategories.PLAYER_HURTBOX,
            new CollisionComponent.ZombieHitbox()
        );

        AnimatedComponent animated = assets.buildZombieAnimation();
        Sprite sprite = new Sprite(animated.getCurrentFrame());
        sprite.setSize(ZOMBIE_WIDTH, ZOMBIE_HEIGHT);

        zombie.add(new PositionComponent(body.getPosition().x, body.getPosition().y));
        zombie.add(collision);
        zombie.add(new ControllableComponent());
        zombie.add(new VisibleComponent(sprite));
        zombie.add(animated);

        engine.addEntity(zombie);
        return zombie;
    }
}
