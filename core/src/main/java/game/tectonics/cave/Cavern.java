package game.tectonics.cave;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;

/**
 * <p>A single room, or cavern, in the game world.
 *
 * <p>This is an <em>immutable</em> class describing a part of the map;
 * an actual <em>instance</em> of the cavern with physics and entities
 * is a {@link CavernInstance}.
*/
public class Cavern {
    /** The minimum width of a cavern in tiles. */
    public static final int MINIMUM_WIDTH_TILES = 40;
    /** The minimum height of a cavern in tiles. */
    public static final int MINIMUM_HEIGHT_TILES = 23;

    /** The strength of gravity in tiles/sec^2. */
    private static final float GRAVITY_INTENSITY = 2.0f;
    /** The default gravity vector. */
    private static final Vector2 GRAVITY = new Vector2(0, -GRAVITY_INTENSITY);

    /**
     * The cavern's tiles. Must not be null and must be at least
     * {@link #MINIMUM_WIDTH_TILES}x{@link #MINIMUM_HEIGHT_TILES}
     * in dimension.
     */
    private final TiledMap tiledMap;

    /**
     * @param tiledMap Must not be null and must be at least
     *   {@link #MINIMUM_WIDTH_TILES}x{@link #MINIMUM_HEIGHT_TILES}
     *   in dimension
     */
    public Cavern(TiledMap tiledMap) {
        this.tiledMap = tiledMap;
    }

    /** The Cavern's tiles. */
    public TiledMap tiledMap() { return tiledMap; }

    /** Get the player's default position for this cavern. */
    public Vector2 playerDefaultPosition() {
        // starting position chosen arbitrarily; should be built into cavern assets.
        return new Vector2(13f, 10.5f);
    }

    /** Get the gravity vector for this cavern. Currently, a constant for all caverns. */
    public Vector2 gravity() {
        return GRAVITY.cpy();
    }
}
