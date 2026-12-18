package game.tectonics.components;

import com.badlogic.ashley.core.Component;

/** An entity with a position in 2D space. */
public class PositionComponent implements Component {
    public float x;
    public float y;
    public PositionComponent(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
