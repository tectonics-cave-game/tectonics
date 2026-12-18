package game.tectonics.components;

import java.util.HashMap;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class AnimatedComponent implements Component {
    private final int SPRITE_WIDTH;
    private final int SPRITE_HEIGHT;
    private final Texture texture;
    
    private Animation<TextureRegion> currAnimation;
    private HashMap<String, Animation<TextureRegion>> animations;

    public AnimatedComponent() {
        this.texture = null;
        this.SPRITE_WIDTH = 0;
        this.SPRITE_HEIGHT = 0;
        this.currAnimation = null;
        this.animations = null;
   } 
}
