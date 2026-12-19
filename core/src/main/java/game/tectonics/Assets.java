package game.tectonics;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import game.tectonics.cave.Cavern;
import game.tectonics.components.AnimatedComponent;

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

    public AnimatedComponent buildBatAnimation() {
        Map<String, Animation<TextureRegion>> animations = new HashMap<>();
        animations.put("idle", makeAnimation("enemies/bat_idle", 0.12f, Animation.PlayMode.LOOP));
        animations.put("flip", makeAnimation("enemies/bat_flip", 0.12f, Animation.PlayMode.LOOP));
        animations.put("die0", makeAnimation("enemies/bat_die0", 0.1f, Animation.PlayMode.NORMAL));
        animations.put("die1", makeAnimation("enemies/bat_die1", 0.1f, Animation.PlayMode.NORMAL));

        return new AnimatedComponent(animations, "idle");
    }

    public AnimatedComponent buildZombieAnimation() {
        Map<String, Animation<TextureRegion>> animations = new HashMap<>();
        animations.put("walk0", makeAnimation("enemies/zombie_walk0", 0.12f, Animation.PlayMode.LOOP));
        animations.put("walk1", makeAnimation("enemies/zombie_walk1", 0.12f, Animation.PlayMode.LOOP));
        animations.put("run", makeAnimation("enemies/zombie_run", 0.12f, Animation.PlayMode.LOOP));
        animations.put("attack", makeAnimation("enemies/zombie_attack", 0.12f, Animation.PlayMode.NORMAL));
        animations.put("die", makeAnimation("enemies/zombie_die", 0.12f, Animation.PlayMode.NORMAL));
        animations.put("hurt", makeAnimation("enemies/zombie_hurt", 0.12f, Animation.PlayMode.NORMAL));

        return new AnimatedComponent(animations, "run");
    }

    /** create a new instance of the default cavern */
    public Cavern defaultCavern() {
        return new Cavern(manager.get("level representation test.tmx"));
    }

    public void dispose() {
        manager.dispose();
    }
}
