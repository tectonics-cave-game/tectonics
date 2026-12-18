package game.tectonics.components;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** An entity whose sprite cycles through named atlas animations. */
public class AnimatedComponent implements Component {
    private final Map<String, Animation<TextureRegion>> animations;
    private String currAnimationName;
    private Animation<TextureRegion> currAnimation;
    private float stateTime;

    public AnimatedComponent(
        Map<String, Animation<TextureRegion>> animations,
        String initialAnimation
    ) {
        if (animations == null || animations.isEmpty()) {
            throw new IllegalArgumentException("animations must not be empty");
        }
        this.animations = new HashMap<>(animations);
        setAnimation(initialAnimation, true);
    }

    public void update(float delta) {
        stateTime += delta;
    }

    public String getCurrentAnimationName() {
        return currAnimationName;
    }

    public Animation<TextureRegion> getCurrentAnimation() {
        return currAnimation;
    }

    public TextureRegion getCurrentFrame() {
        return currAnimation.getKeyFrame(stateTime);
    }

    public float getStateTime() {
        return stateTime;
    }

    public void setAnimation(String name, boolean resetTime) {
        Animation<TextureRegion> next = animations.get(name);
        if (next == null) {
            throw new IllegalArgumentException("Unknown animation: " + name);
        }
        if (resetTime || !name.equals(currAnimationName)) {
            this.stateTime = 0f;
        }
        this.currAnimationName = name;
        this.currAnimation = next;
    }
}
