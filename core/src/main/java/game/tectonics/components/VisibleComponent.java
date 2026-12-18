package game.tectonics.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.g2d.Sprite;

/** A component marking an entity that can be displayed to the screen. */
public record VisibleComponent(Sprite sprite) implements Component {}
