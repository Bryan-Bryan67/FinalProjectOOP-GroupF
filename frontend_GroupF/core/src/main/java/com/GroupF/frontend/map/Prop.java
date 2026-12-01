package com.GroupF.frontend.map;

import com.GroupF.frontend.world.Drawable;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

// trees, cars, furniture etc. sprite is taller than its footprint, thats what makes it 2.5D
public class Prop implements Drawable {
    private static final float FADED = 0.35f;
    // poles are thin so no need to fade
    private static final float MIN_FADE_WIDTH = 60f;

    private final TextureRegion sprite;
    protected final Rectangle footprint;
    private final Rectangle bounds;
    private final Rectangle hiding;
    private final boolean overhead;
    protected float alpha = 1f;

    Prop(TextureRegion sprite, Rectangle footprint, boolean overhead) {
        this.sprite = sprite;
        this.footprint = footprint;
        this.overhead = overhead;
        float width = sprite.getRegionWidth() * GameMap.SCALE;
        float height = sprite.getRegionHeight() * GameMap.SCALE;
        bounds = new Rectangle(footprint.x + (footprint.width - width) / 2f, footprint.y, width, height);
        hiding = overhead ? bounds
            : new Rectangle(bounds.x, footprint.y + footprint.height, width, height - footprint.height);
    }

    // goes see-through when the player is behind it
    void update(float delta, Rectangle player) {
        boolean covering = bounds.width >= MIN_FADE_WIDTH && hiding.height > 0f && hiding.overlaps(player);
        alpha = MathUtils.lerp(alpha, targetAlpha(covering), Math.min(1f, delta * 8f));
    }

    protected float targetAlpha(boolean covering) {
        return covering ? FADED : 1f;
    }

    void drawShadow(SpriteBatch batch, TextureRegion flat, TextureRegion round) {
        if (overhead) {
            batch.draw(flat, footprint.x, footprint.y - 10f, footprint.width, footprint.height);
        } else {
            batch.draw(round, footprint.x - 4f, footprint.y - 8f, footprint.width + 14f, 22f);
        }
    }

    @Override
    public float getDepth() {
        return overhead ? -1000f : footprint.y;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(sprite, bounds.x, bounds.y, bounds.width, bounds.height);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    Rectangle getBounds() { return bounds; }
    Rectangle getFootprint() { return footprint; }
}
