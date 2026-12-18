package game.tectonics;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

/** responsible for loading all assets stored in external files */
public final class Assets {
    private final AssetManager manager;

    private Assets(AssetManager manager) {
        this.manager = manager;
    }

    /** load all of the game's assets and return an Assets class for accesing them. */
    public static Assets load() {
        AssetManager manager = new AssetManager();
        manager.setLoader(TiledMap.class, new TmxMapLoader(new InternalFileHandleResolver()));
        manager.load("level representation test.tmx", TiledMap.class);
        manager.finishLoading();
        return new Assets(manager);
    }

    /** get the player texture */
    private Texture playerTexture() {
        return new Texture("player/snake.png");
    }

    /** create a new player sprite (does not set a position) */
    public Sprite makePlayerSprite() {
        var texture = playerTexture();
        // the snake image is 512x512; we will pick an appropriately sized image later.
        var sprite = new Sprite(texture, 512, 512);
        // make the sprite a little under a tile wide and under two tiles tall
        sprite.setScale(24f/512f, 32f/512f);
        return sprite;
    }

    /** create a new instance of the default cavern */
    public Cavern makeDefaultCavern() {
        return new Cavern(manager.get("level representation test.tmx"));
    }
}
