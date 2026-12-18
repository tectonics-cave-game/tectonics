package game.tectonics;

import com.badlogic.gdx.maps.tiled.TiledMap;

public class Cavern {
    public static final int MINIMUM_CAVERN_WIDTH_TILES = 40;
    public static final int MINIMUM_CAVERN_HEIGHT_TILES = 23;

    private final TiledMap tiledMap;

    /**
     * @param tiledMap must not be null and must be at least 40x23 tiles.
     */
    public Cavern(TiledMap tiledMap) {
        this.tiledMap = tiledMap;
    }

    public TiledMap getTiledMap() { return tiledMap; }
}
