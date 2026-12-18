package game.tectonics;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;

import game.tectonics.components.CollisionComponent;
import game.tectonics.components.PositionComponent;

/**
 * A single room, or cavern, in the game world. It is fully separate
 * from other rooms with respect to physics and entities.
*/
public class Cavern {
    public static final int MINIMUM_CAVERN_WIDTH_TILES = 40;
    public static final int MINIMUM_CAVERN_HEIGHT_TILES = 23;

    /** The strength of gravity in tiles/sec^2. */
    public static final float GRAVITY_INTENSITY = 1.0f;

    private final TiledMap tiledMap;
    private final World world;
    private final Entity player;

    public Cavern(TiledMap tiledMap, World world, Entity player) {
        this.tiledMap = tiledMap;
        this.world = world;
        this.player = player;
    }

    /**
     * @param tiledMap must not be null and must be at least 40x23 tiles.
     */
    public static Cavern create(TiledMap map, Entity player) {
        World world = new World(new Vector2(0, -GRAVITY_INTENSITY), true);

        // Create the static cavern physics fixture.
        // (Currently a placeholder, not the actual cavern physics.)
        BodyDef cavernBodyDef = new BodyDef();
        cavernBodyDef.position.set(new Vector2(0, 3));
        Body cavernBody = world.createBody(cavernBodyDef);
        PolygonShape cavernShape = new PolygonShape();
        cavernShape.setAsBox(MINIMUM_CAVERN_WIDTH_TILES, 3.0f);
        cavernBody.createFixture(cavernShape, 0.0f);
        cavernShape.dispose();

        var pos = player.getComponent(PositionComponent.class);
        Body playerBody = createDynamicBody(
            world,
            pos.x,
            pos.y,
            EntityBuilder.PLAYER_WIDTH,
            EntityBuilder.PLAYER_HEIGHT
        );
        player.add(new CollisionComponent(playerBody));

        return new Cavern(map, world, player);
    }

    private static Body createDynamicBody(World world, float x, float y, float width, float height) {
        // Add a dynamic body for the player.
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyType.DynamicBody;
        bodyDef.position.set(x - width / 2f, y - height / 2f);
        Body body = world.createBody(bodyDef);
        PolygonShape shape = new PolygonShape();
        // NOTE: this takes half-widths and half-heights. Divide by two!
        shape.setAsBox(width / 2f, height / 2f);
        body.createFixture(shape, 1.0f);
        shape.dispose();
        return body;
    }

    public TiledMap getTiledMap() { return tiledMap; }

    public World getWorld() { return world; }

    public void dispose() {
        player.remove(CollisionComponent.class);
        world.dispose();
    }
}
