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
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;
import game.tectonics.components.AnimatedComponent;
import game.tectonics.components.CollisionComponent;
import game.tectonics.components.ControllableComponent;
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
        Body body = buildPlayerBody(posX, posY);
        Entity player = engine.createEntity();
        // It's often desirable to have separate hitboxes and hurtboxes or have
        // a different hitbox/hurtbox than the texture, but it's a good first
        // approximation.
        player.add(new ControllableComponent(body));
        player.add(new PositionComponent(body.getPosition().x, body.getPosition().y));
        player.add(new VisibleComponent(assets.makePlayerSprite()));
        player.add(new CollisionComponent(body));
        engine.addEntity(player);
        return player;
    }

    private Body buildPlayerBody(float posX, float posY) {
        // Add a dynamic body for the player.
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.fixedRotation = true; // Prevent bodyDef from rolling
        bodyDef.linearDamping = 1.0f;
        bodyDef.position.set(
            // I already forgot why we're subtracting PLAYER_WIDTH / 2f.
            // Treat as sus if something isn't working right.
            posX - PLAYER_WIDTH / 2f,
            posY - PLAYER_HEIGHT / 2f
        );

        // NOTE: this takes half-widths and half-heights. Divide by two!
        float radius = PLAYER_WIDTH / 2f; 
        float boxHalfHeight = (PLAYER_HEIGHT - PLAYER_WIDTH) / 2f;

        Body body = world.createBody(bodyDef);

        // Middle Rectangle
        PolygonShape box = new PolygonShape();
        box.setAsBox(radius, boxHalfHeight);
        body.createFixture(box, 1.0f).setFriction(0.0f); // Only the center box has density
        box.dispose();

        CircleShape circle = new CircleShape();
        circle.setRadius(radius);
        
        // Top circle
        circle.setPosition(new Vector2(0f, boxHalfHeight));
        body.createFixture(circle, 0.0f).setFriction(0.0f);
        // Bottom circle
        circle.setPosition(new Vector2(0f, -boxHalfHeight));
        body.createFixture(circle, 0.0f).setFriction(0.8f);;

        circle.dispose();

        return body;
    }

    /** builds a bat entity.
     *
     * @param posX starting x positin
     * @param posY starting y positin
     */
    public Entity buildBat(float posX, float posY) {
        Entity bat = engine.createEntity();
        AnimatedComponent animated = assets.buildBatAnimation();

        Sprite sprite = new Sprite(animated.getCurrentFrame());
        sprite.setSize(BAT_WIDTH, BAT_HEIGHT);

        bat.add(new PositionComponent(posX, posY));
        bat.add(new VisibleComponent(sprite));
        bat.add(animated);

        engine.addEntity(bat);
        return bat;
    }

    public Entity buildZombie(float posX, float posY) {
        Entity zombie = engine.createEntity();
        Body body = buildPlayerBody(posX, posY);


        AnimatedComponent animated = assets.buildZombieAnimation();
        Sprite sprite = new Sprite(animated.getCurrentFrame());
        sprite.setSize(ZOMBIE_WIDTH, ZOMBIE_HEIGHT);

        zombie.addAndReturn(new PositionComponent(posX, posY));
        zombie.add(new CollisionComponent(body));
        zombie.add(new ControllableComponent(body));
        zombie.add(new VisibleComponent(sprite));
        zombie.add(animated);

        engine.addEntity(zombie);
        return zombie;
    }
}
