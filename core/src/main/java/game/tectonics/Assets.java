package game.tectonics;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

/** responsible for loading all assets stored in external files */
public final class Assets {
    public static final String SPRITES_ATLAS = "packed/sprites.atlas";

    private final AssetManager manager;
    private final TextureAtlas atlas;

    private Assets(AssetManager manager) {
        this.manager = manager;
        this.atlas = manager.get(SPRITES_ATLAS, TextureAtlas.class);
    }

    /** load all of the game's assets and return an Assets class for accesing them. */
    public static Assets load() {
        AssetManager manager = new AssetManager();
        manager.setLoader(TiledMap.class, new TmxMapLoader(new InternalFileHandleResolver()));
        manager.load("level representation test.tmx", TiledMap.class);
        manager.load(SPRITES_ATLAS, TextureAtlas.class);
        manager.finishLoading();
        return new Assets(manager);
    }

    public TextureAtlas getAtlas() {
        return atlas;
    }

    /** create a new player sprite (does not set a position) */
    public Sprite makePlayerSprite() {
        var sprite = atlas.createSprite("player/snake");
        if (sprite == null) {
            throw new IllegalStateException("Missing atlas region: player/snake");
        }
        // make the sprite a little under a tile wide and under two tiles tall
        sprite.setSize(EntityBuilder.PLAYER_WIDTH, EntityBuilder.PLAYER_HEIGHT);
        return sprite;
    }

    /** create an animation from indexed regions in the sprites atlas. */
    public Animation<TextureRegion> makeAnimation(
        String regionName,
        float frameDuration,
        Animation.PlayMode playMode
    ) {
        var regions = atlas.findRegions(regionName);
        if (regions.size == 0) {
            throw new IllegalArgumentException("Missing atlas animation regions: " + regionName);
        }
        return new Animation<>(frameDuration, regions, playMode);
    }

    /** create a new instance of the default cavern */
    public Cavern makeDefaultCavern(Entity player) {
        return Cavern.create(manager.get("level representation test.tmx"), player);
    }

    public void dispose() {
        manager.dispose();
    }
}
