package game.tectonics;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    private GameInstance instance;

    @Override
    public void create() {
        instance = GameInstance.create();
        setScreen(new GameScreen(instance));
    }

    @Override
    public void dispose() {
        super.dispose();
        if (screen != null) screen.dispose();
        instance.dispose();
    }
}
