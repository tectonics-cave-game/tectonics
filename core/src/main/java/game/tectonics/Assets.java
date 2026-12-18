package game.tectonics;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

/** responsible for loading all assets stored in external files */
public final class Assets {
    private final AssetManager manager;
    private final Texture playerTexture;
    //private final Texture batTexture;

    private Assets(AssetManager manager) {
        this.manager = manager;
        this.playerTexture = new Texture("player/snake.png");
        //this.batTexture = new Texture("enemies/bat.png");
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
        return playerTexture;
    }

    /** create a new player sprite (does not set a position) */
    public Sprite makePlayerSprite() {
        var texture = playerTexture();
        var sprite = new Sprite(texture);
        // make the sprite a little under a tile wide and under two tiles tall
        sprite.setSize(EntityBuilder.PLAYER_WIDTH, EntityBuilder.PLAYER_HEIGHT);
        return sprite;
    }

    //public Sprite makeBatSprite() {
    //    var texture = batTexture();
    //    var Sprite = new Sprite(texture);

    //    //TODO: set setSize
    //    return sprite;
    //}

    /** create a new instance of the default cavern */
    public Cavern makeDefaultCavern(Entity player) {
        return Cavern.create(manager.get("level representation test.tmx"), player);
    }

    public void dispose() {
        playerTexture.dispose();
    }
}
