package com.GroupF.frontend;

import com.GroupF.frontend.hud.BestScores;
import com.GroupF.frontend.hud.LocalSaveStore;
import com.GroupF.frontend.input.GdxKeyReader;
import com.GroupF.frontend.input.Keybinds;
import com.GroupF.frontend.settings.FontChoice;
import com.GroupF.frontend.settings.FontLoader;
import com.GroupF.frontend.settings.GraphicsSettings;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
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
    public BitmapFont font = new BitmapFont(Gdx.files.internal("ui/pixel.fnt"));
    // font without the shadow, for text on paper
    public BitmapFont flatFont = new BitmapFont(Gdx.files.internal("ui/pixel_flat.fnt"));
    public final BitmapFont tinyFont = new BitmapFont(Gdx.files.internal("ui/tiny.fnt"));
    public final TextureAtlas world = new TextureAtlas("sprites/world.atlas");
    public final TextureAtlas ui = new TextureAtlas("ui/ui.atlas");
    public final Texture title = new Texture("ui/title.png");
    public final Texture vignette = linear(new Texture("ui/vignette.png"));
    public final Texture light = linear(new Texture("sprites/light.png"));
    public final Texture cone = linear(new Texture("sprites/cone.png"));
    public final Texture player = new Texture("PlayerWeapons1.png");

    public final NinePatch key = ui.createPatch("key");
    public final NinePatch tab = ui.createPatch("tab");
    public final NinePatch tabOn = ui.createPatch("tab_on");
    public final BestScores bestScores = new BestScores(new LocalSaveStore("margundead"));
    public final Keybinds keybinds = new Keybinds(new LocalSaveStore("margundead-keys"), new GdxKeyReader());
    public final GraphicsSettings graphics = new GraphicsSettings(new LocalSaveStore("margundead-settings"));
    private Cursor crosshair;
    private boolean crosshairFailed;
    private boolean crosshairOn;
    // the chosen font is drawn this much bigger or smaller so it matches the pixel font
    private float fontScale = 1f;
    // how tall capital letters are in the pixel font, other fonts get scaled to this
    private final float pixelCapHeight = font.getCapHeight();
    public final NinePatch paper = ui.createPatch("paper");
    public final NinePatch panel = ui.createPatch("panel");
    public final NinePatch button = ui.createPatch("button");
    public final NinePatch buttonOn = ui.createPatch("button_on");
    public final NinePatch bar = ui.createPatch("bar");

    public Assets() {
        font.setUseIntegerPositions(true);
        applyFont(graphics.getFont());
        for (NinePatch patch : new NinePatch[]{paper, panel, button, buttonOn, key, tab, tabOn}) patch.scale(2f, 2f);
    }

    private static Texture linear(Texture texture) {
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    public void text(String value, float x, float y, float scale, Color color, int align) {
        text(font, value, x, y, scale, color, align);
    }

    public void text(BitmapFont font, String value, float x, float y, float scale, Color color, int align) {
        font.getData().setScale(font == tinyFont ? scale : scale * fontScale);
        font.setColor(color);
        font.draw(batch, value, x, y, 0f, align, false);
    }

    private Cursor crosshairCursor() {
        if (crosshair == null && !crosshairFailed) {
            Gdx.app.log("Startup", "making crosshair cursor");
            try {
                Pixmap pixmap = new Pixmap(Gdx.files.internal("ui/crosshair.png"));
                crosshair = Gdx.graphics.newCursor(pixmap, 16, 16);
                pixmap.dispose();
            } catch (RuntimeException e) {
                crosshairFailed = true;
                Gdx.app.error("Startup", "crosshair failed, using the normal cursor", e);
            }
        }
        return crosshair;
    }

    // crosshair while playing, normal arrow in menus. Only changes when it has to
    public void useCrosshair(boolean on) {
        boolean want = on && graphics.isCrosshair();
        if (want == crosshairOn) return;
        Cursor cursor = want ? crosshairCursor() : null;
        if (want && cursor == null) return;
        crosshairOn = want;
        if (want) Gdx.graphics.setCursor(cursor);
        else Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
    }

    // swaps the ui fonts. Fonts that arent in assets/fonts yet fall back to the pixel one
    public void applyFont(FontChoice choice) {
        if (choice.file != null && Gdx.files.internal(choice.file).exists()) {
            BitmapFont[] made = FontLoader.load(choice);
            if (made != null) {
                font.dispose();
                flatFont.dispose();
                font = made[0];
                flatFont = made[1];
                fontScale = pixelCapHeight / made[0].getCapHeight() * choice.scale;
                return;
            }
        }
        if (fontScale != 1f) {
            font.dispose();
            flatFont.dispose();
            font = new BitmapFont(Gdx.files.internal("ui/pixel.fnt"));
            flatFont = new BitmapFont(Gdx.files.internal("ui/pixel_flat.fnt"));
            font.setUseIntegerPositions(true);
        }
        fontScale = 1f;
    }

    public float getFontScale() {
        return fontScale;
    }

    @Override
    public void dispose() {
        if (crosshair != null) crosshair.dispose();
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
