package game.tectonics;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;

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
    private final Engine engine;
    private final Assets assets;

    public EntityBuilder(Engine engine, Assets assets) {
        this.engine = engine;
        this.assets = assets;
    }

    public Entity buildPlayer(float posX, float posY) {
        Entity player = engine.createEntity();
        player.add(new CollisionComponent(24, 48));
        player.add(new ControllableComponent());
        player.add(new PositionComponent(posX, posY));
        player.add(new VisibleComponent(assets.makePlayerSprite()));
        engine.addEntity(player);
        return player;
    }
}
