package game.tectonics;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;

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

    public static final float BAT_WIDTH = 1f/3f;
    public static final float BAT_HEIGHT = 1f;

    private final Engine engine;
    private final Assets assets;

    public EntityBuilder(Engine engine, Assets assets) {
        this.engine = engine;
        this.assets = assets;
    }

    /** builds a player entity.
     *
     * @param posX starting x positin
     * @param posY starting y positin
     */
    public Entity buildPlayer(float posX, float posY) {
        Entity player = engine.createEntity();
        // It's often desirable to have separate hitboxes and hurtboxes or have
        // a different hitbox/hurtbox than the texture, but it's a good first
        // approximation.
        player.add(new ControllableComponent());
        player.add(new PositionComponent(posX, posY));
        player.add(new VisibleComponent(assets.makePlayerSprite()));
        engine.addEntity(player);
        return player;
    }

    /** builds a bat entity.
     *
     * @param posX starting x positin
     * @param posY starting y positin
     */
    public Entity buildBat(float posX, float posY) {
        Entity bat = engine.createEntity();

        bat.add(new PositionComponent(posX, posY));
        //bat.add(new VisibleComponent(assets.makeBatSprite()));

        engine.addEntity(bat);
        return bat;
    }
}
