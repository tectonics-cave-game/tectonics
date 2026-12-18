package game.tectonics;

import com.badlogic.gdx.maps.tiled.TiledMap;

public class Cavern {
    private final TiledMap tiledMap;

    /**
     * @param tiledMap must not be null and must be at least 40x23 tiles.
     */
    public Cavern(TiledMap tiledMap) {
        this.tiledMap = tiledMap;
    }

    public TiledMap getTiledMap() { return tiledMap; }
}
