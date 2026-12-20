package game.tectonics;

import game.tectonics.cave.CavernInstance;

/**
 * The game instance represents the state of the game during gameplay.
 * It is responsible for the high-level update logic and providing an API
 * for other modules to access game state, but it does not manage
 * user input or visual state.
 */
public class GameInstance {
    private final Assets assets;
    private CavernInstance cavern;

    /**
     * Create a new GameInstance.
     *
     * Lots of invariants. It's private for a reason.
     */
    private GameInstance(Assets assets, CavernInstance cavern) {
        this.assets = assets;
        this.cavern = cavern;
    }

    /**
     * Create a new GameInstance with default values.
     * @return the GameInstance.
     */
    public static GameInstance create() {
        Assets assets = Assets.load();
        CavernInstance cavern =
            CavernInstance.instantiateCavern(assets, assets.defaultCavern());
        return new GameInstance(assets, cavern);
    }

    /**
     * Update all game mechanics.
     * @param delta The amount of time that has passed since the previous update
     *              in seconds, not counting time that passed when the game was paused.
     */
    public void update(float delta) {
        cavern.update(delta);
        // Safe to dispose and recreate the Box2D world here because cavern.update has finished stepping.
        if (cavern.isResetRequested()) {
            resetCavern();
        }
    }

    /**
     * Disposes the active cavern instance and replaces it with a fresh instance of
     * the same {@link game.tectonics.cave.Cavern} definition.
     */
    public void resetCavern() {
        // Save the immutable Cavern definition before disposing the active instance.
        var current = cavern.getCavern();
        cavern.dispose();
        cavern = CavernInstance.instantiateCavern(assets, current);
    }

    public Assets getAssets() { return assets; }

    public CavernInstance getCavernInstance() { return cavern; }

    public void dispose() {
        cavern.dispose();
        assets.dispose();
    }
}
