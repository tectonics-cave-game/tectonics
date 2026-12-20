package game.tectonics.cave;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import game.tectonics.Assets;
import game.tectonics.EntityBuilder;
import game.tectonics.Mapper;
import game.tectonics.components.CollisionComponent;
import game.tectonics.components.ControllableComponent;
import game.tectonics.systems.PhysicsSystem;

/**
 * <p>An active cavern instance containing entities and physics.
 * It is responsible for game logic regarding entities and physics
 * within the cavern.
 *
 * <p>Adds a CollisionComponent to Player for this cavern's physics.
 * You must call {@link #dispose} to free resources and remove
 * the component
 */
public class CavernInstance {
    private final Cavern cavern;
    private final Engine engine;
    private final EntityBuilder entityBuilder;
    private final World world;
    private final Entity player;
    private final PhysicsSystem physics;

    private CavernInstance(Assets assets, Cavern cavern, World world) {
        this.cavern = cavern;
        this.world = world;
        this.engine = new Engine();
        this.entityBuilder = new EntityBuilder(engine, world, assets);
        Vector2 position = cavern.playerDefaultPosition();
        this.player = entityBuilder.buildPlayer(position.x, position.y);

        // Temporary test bat and zombie to verify atlas animations.
        entityBuilder.buildBat(20f, 12f);
        entityBuilder.buildZombie(23f, 15f);
        this.physics = new PhysicsSystem(engine, world, player);
    }

    public static CavernInstance instantiateCavern(Assets assets, Cavern cavern) {
        World world = new World(cavern.gravity(), true);

        // Create the static cavern physics fixture.
        // (Currently a placeholder, not the actual cavern physics.)
        BodyDef cavernBodyDef = new BodyDef();
        cavernBodyDef.position.set(new Vector2(0, 3));
        Body cavernBody = world.createBody(cavernBodyDef);
        PolygonShape cavernShape = new PolygonShape();
        cavernShape.setAsBox(Cavern.MINIMUM_WIDTH_TILES, 3.0f);
        
        cavernBody.createFixture(cavernShape, 0.0f).setFriction(1.0f);
        cavernShape.dispose();

        return new CavernInstance(assets, cavern, world);
    }

    public void update(float delta) {
        physics.update(delta);
    }

    /**
     * Returns whether gameplay logic (such as a player–zombie collision) has
     * requested that this cavern instance be discarded and recreated.
     */
    public boolean isResetRequested() {
        return physics.isResetRequested();
    }

    public ControllableComponent getPlayerControls() {
        return Mapper.controllable.get(player);
    }

    public Cavern getCavern() { return cavern; }

    /** For rendering entities. This cavern owns the engine. */
    public Engine getEngine() { return engine; }

    /** For physics debug rendering. This cavern owns and disposes of the world. */
    public World getWorld() { return world; }

    public void dispose() {
        player.remove(CollisionComponent.class);
        world.dispose();
    }
}
