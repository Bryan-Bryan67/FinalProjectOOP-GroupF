package com.GroupF.frontend;

import com.GroupF.frontend.hud.BestScores;
import com.GroupF.frontend.hud.LocalScoreStore;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;

// fonts, sprites etc that every state uses
public class Assets implements Disposable {
    public final SpriteBatch batch = new SpriteBatch();
    public final ShapeRenderer shapes = new ShapeRenderer();
    public final BitmapFont font = new BitmapFont(Gdx.files.internal("ui/pixel.fnt"));
    // font without the shadow, for text on paper
    public final BitmapFont flatFont = new BitmapFont(Gdx.files.internal("ui/pixel_flat.fnt"));
    public final BitmapFont tinyFont = new BitmapFont(Gdx.files.internal("ui/tiny.fnt"));
    public final TextureAtlas world = new TextureAtlas("sprites/world.atlas");
    public final TextureAtlas ui = new TextureAtlas("ui/ui.atlas");
    public final Texture title = new Texture("ui/title.png");
    public final Texture vignette = linear(new Texture("ui/vignette.png"));
    public final Texture light = linear(new Texture("sprites/light.png"));
    public final Texture cone = linear(new Texture("sprites/cone.png"));
    public final Texture player = new Texture("PlayerWeapons1.png");

    public final NinePatch key = ui.createPatch("key");
    public final BestScores bestScores = new BestScores(new LocalScoreStore());
    public final NinePatch paper = ui.createPatch("paper");
    public final NinePatch panel = ui.createPatch("panel");
    public final NinePatch button = ui.createPatch("button");
    public final NinePatch buttonOn = ui.createPatch("button_on");
    public final NinePatch bar = ui.createPatch("bar");

    public Assets() {
        font.setUseIntegerPositions(true);
        for (NinePatch patch : new NinePatch[]{paper, panel, button, buttonOn, key}) patch.scale(2f, 2f);
    }

    private static Texture linear(Texture texture) {
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    public void text(String value, float x, float y, float scale, Color color, int align) {
        text(font, value, x, y, scale, color, align);
    }

    public void text(BitmapFont font, String value, float x, float y, float scale, Color color, int align) {
        font.getData().setScale(scale);
        font.setColor(color);
        font.draw(batch, value, x, y, 0f, align, false);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
        tinyFont.dispose();
        flatFont.dispose();
        world.dispose();
        ui.dispose();
        title.dispose();
        vignette.dispose();
        light.dispose();
        cone.dispose();
        player.dispose();
    }
}
