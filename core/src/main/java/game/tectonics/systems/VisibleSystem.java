package game.tectonics.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import game.tectonics.Mapper;

public class VisibleSystem {
    private final SpriteBatch spriteBatch;

    /**
     * Creates a renderer for visible entities. The active Ashley {@link Engine} is
     * supplied per frame so cavern resets never leave this system rendering a stale engine.
     */
    public VisibleSystem() {
        this.spriteBatch = new SpriteBatch();
    }

    /** render all entities that are visible and have a position in the given engine. */
    public void render(Engine engine, Camera camera, float delta) {
        updateAnimations(engine, delta);
        updateControllableSpriteFacing(engine);
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        for (Entity entity : engine.getEntitiesFor(Mapper.visibleFamily)) {
            var pos = Mapper.position.get(entity);
            var vis = Mapper.visible.get(entity);
            var sprite = vis.sprite();
            // Entity coordinates are given by the center of the entity, but sprite coordinates are given
            // by the lower-left corner. We offset the position before drawing.
            float left = pos.x - sprite.getWidth() / 2f;
            float bottom = pos.y - sprite.getHeight() / 2f;
            var anim = Mapper.animated.get(entity);
            if (anim != null && anim.getCurrentFrame() instanceof TextureAtlas.AtlasRegion region) {
                drawAtlasRegion(region, left, bottom, sprite.getWidth(), sprite.getHeight(),
                    sprite.isFlipX(), sprite.isFlipY());
            } else {
                sprite.setPosition(left, bottom);
                sprite.draw(spriteBatch);
            }
        }
        spriteBatch.end();
    }

    /** advance animation timers for all animated entities. */
    private void updateAnimations(Engine engine, float delta) {
    //private void updateAnimations(float delta) {
        for (Entity entity : engine.getEntitiesFor(Mapper.animatedFamily)) {
            var anim = Mapper.animated.get(entity);
            anim.update(delta);
            var vis = Mapper.visible.get(entity);
            TextureRegion frame = anim.getCurrentFrame();
            if (!(frame instanceof TextureAtlas.AtlasRegion)) {
                boolean flipX = vis.sprite().isFlipX();
                boolean flipY = vis.sprite().isFlipY();
                vis.sprite().setRegion(frame);
                vis.sprite().setFlip(flipX, flipY);
            }
        }
    }

    /** draw a trimmed AtlasRegion preserving its original frame bounds and flip state. */
    private void drawAtlasRegion(
        TextureAtlas.AtlasRegion region,
        float left,
        float bottom,
        float width,
        float height,
        boolean flipX,
        boolean flipY
    ) {
        float scaleX = width / region.originalWidth;
        float scaleY = height / region.originalHeight;
        float drawWidth = region.packedWidth * scaleX;
        float drawHeight = region.packedHeight * scaleY;
        float offsetX = (flipX
            ? region.originalWidth - region.offsetX - region.packedWidth
            : region.offsetX) * scaleX;
        float offsetY = (flipY
            ? region.originalHeight - region.offsetY - region.packedHeight
            : region.offsetY) * scaleY;

        float drawX = flipX ? left + offsetX + drawWidth : left + offsetX;
        float drawY = flipY ? bottom + offsetY + drawHeight : bottom + offsetY;
        spriteBatch.draw(
            region,
            drawX,
            drawY,
            flipX ? -drawWidth : drawWidth,
            flipY ? -drawHeight : drawHeight
        );
    }

    /** make controllable sprites face the direction that they're trying to move. */
    private void updateControllableSpriteFacing(Engine engine) {
    //private void updateControllableSpriteFacing() {
        for (Entity entity : engine.getEntitiesFor(Mapper.visibleControllable)) {
            var controls = Mapper.controllable.get(entity);
            var vis = Mapper.visible.get(entity);
            if (controls.isMovingRight()) {
                vis.sprite().setFlip(false, false);
            } else if (controls.isMovingLeft()) {
                vis.sprite().setFlip(true, false);
            }
            // Otherwise, leave the sprite facing the way it already was.
        }
    }

    public void dispose() {
        spriteBatch.dispose();
    }
}
