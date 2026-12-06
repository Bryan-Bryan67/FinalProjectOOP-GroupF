package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.settings.DisplayApplier;
import com.GroupF.frontend.settings.FontChoice;
import com.GroupF.frontend.settings.GraphicsSettings;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayList;
import java.util.List;

// graphics options, left/right changes the value. Screen size changes ask "keep?" for 10s
public class OptionsState extends MenuState {
    private static final String[] ROWS = {"Resolution", "Display", "VSync", "FPS limit", "Lights", "Brightness", "Font", "Crosshair"};
    private static final float ROW_WIDTH = 420f;
    private static final float ROW_HEIGHT = 34f;
    private static final float CONFIRM_SECONDS = 10f;
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color HIGHLIGHT = new Color(0.2f, 0.45f, 0.3f, 0.18f);
    private static final int RESET = ROWS.length;
    private static final int BACK = ROWS.length + 1;

    private final GraphicsSettings settings;
    private final Vector2 mouse = new Vector2();
    private GraphicsSettings beforeChange;
    private float confirmLeft;
    private int cursor;

    public OptionsState(GameStateManager states, Assets assets) {
        super(states, assets, "Options", "", new Color(0.3f, 0.36f, 0.4f, 1f));
        settings = assets.graphics;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (confirmLeft > 0f) {
            updateConfirm(delta);
            return;
        }
        if (pressed(Input.Keys.ESCAPE, Input.Keys.P)) {
            close();
            return;
        }
        if (pressed(Input.Keys.W, Input.Keys.UP)) cursor = Math.floorMod(cursor - 1, BACK + 1);
        if (pressed(Input.Keys.S, Input.Keys.DOWN)) cursor = Math.floorMod(cursor + 1, BACK + 1);
        if (cursor < ROWS.length) {
            if (pressed(Input.Keys.A, Input.Keys.LEFT)) change(cursor, -1);
            if (pressed(Input.Keys.D, Input.Keys.RIGHT)) change(cursor, 1);
        } else if (pressed(Input.Keys.A, Input.Keys.LEFT) || pressed(Input.Keys.D, Input.Keys.RIGHT)) {
            cursor = cursor == RESET ? BACK : RESET;
        }
        boolean clicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0 || clicked) {
            ui.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
            for (int i = 0; i <= BACK; i++) {
                if (!slot(i).contains(mouse)) continue;
                cursor = i;
                if (!clicked) continue;
                if (i < ROWS.length) change(i, mouse.x < slot(i).x + slot(i).width - 90f ? 1 : (mouse.x < slot(i).x + slot(i).width - 45f ? -1 : 1));
                else activate();
            }
        }
        if (cursor >= ROWS.length && pressed(Input.Keys.ENTER, Input.Keys.SPACE)) activate();
    }

    private void activate() {
        if (cursor == BACK) {
            close();
        } else {
            GraphicsSettings before = settings.copy();
            settings.copyFrom(new GraphicsSettings(new NoSave()));
            applied(before);
        }
    }

    private void close() {
        settings.save();
        states.pop();
    }

    private void change(int row, int step) {
        GraphicsSettings before = settings.copy();
        switch (row) {
            case 0: settings.cycleResolution(step, DisplayApplier.maxResolutionIndex()); break;
            case 1: settings.cycleDisplay(step); break;
            case 2: settings.toggleVsync(); break;
            case 3: settings.cycleFps(step); break;
            case 4: settings.toggleLights(); break;
            case 5: settings.changeBrightness(step); break;
            case 6: settings.setFont(nextFont(step)); break;
            default: settings.toggleCrosshair(); break;
        }
        applied(before);
    }

    // only fonts that are actually in the game folder show up
    private FontChoice nextFont(int step) {
        List<FontChoice> usable = new ArrayList<>();
        for (FontChoice f : FontChoice.values()) {
            if (f.file == null || Gdx.files.internal(f.file).exists()) usable.add(f);
        }
        int at = Math.max(0, usable.indexOf(settings.getFont()));
        return usable.get(Math.floorMod(at + step, usable.size()));
    }

    private void applied(GraphicsSettings before) {
        // borderless off needs the window border back, but only then
        if (before.getDisplay() == GraphicsSettings.Display.BORDERLESS && settings.getDisplay() != GraphicsSettings.Display.BORDERLESS) {
            Gdx.graphics.setUndecorated(false);
        }
        DisplayApplier.apply(settings);
        if (before.getFont() != settings.getFont()) assets.applyFont(settings.getFont());
        if (!settings.sameDisplayAs(before)) {
            beforeChange = before;
            confirmLeft = CONFIRM_SECONDS;
        } else {
            settings.save();
        }
    }

    // Enter keeps it, Esc or waiting goes back to how it was
    private void updateConfirm(float delta) {
        confirmLeft -= delta;
        if (pressed(Input.Keys.ENTER, Input.Keys.SPACE) || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            confirmLeft = 0f;
            settings.save();
        } else if (confirmLeft <= 0f || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            confirmLeft = 0f;
            settings.copyFrom(beforeChange);
            DisplayApplier.apply(settings);
            settings.save();
        }
    }

    private String value(int row) {
        switch (row) {
            case 0: return settings.getWidth() + " x " + settings.getHeight();
            case 1: return capital(settings.getDisplay().name());
            case 2: return settings.isVsync() ? "On" : "Off";
            case 3: return settings.getFpsLimit() == 0 ? "No limit" : String.valueOf(settings.getFpsLimit());
            case 4: return settings.isHighLights() ? "High" : "Low";
            case 5: return settings.getBrightness() + "%";
            case 6: return settings.getFont().label;
            default: return settings.isCrosshair() ? "On" : "Off";
        }
    }

    private static String capital(String s) {
        return s.charAt(0) + s.substring(1).toLowerCase();
    }

    private Rectangle slot(int i) {
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        if (i == RESET) return new Rectangle(width / 2f - 158f, 46f, 150f, 34f);
        if (i == BACK) return new Rectangle(width / 2f + 8f, 46f, 150f, 34f);
        return new Rectangle((width - ROW_WIDTH) / 2f, height - 116f - i * ROW_HEIGHT, ROW_WIDTH, ROW_HEIGHT - 2f);
    }

    @Override
    protected void drawBackground(float width, float height) {
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        float panelWidth = ROW_WIDTH + 60f;
        assets.paper.draw(assets.batch, (width - panelWidth) / 2f, 30f, panelWidth, height - 52f);
    }

    @Override
    protected void drawTitle(float width, float height) {
        assets.text(assets.flatFont, "Options", width / 2f, height - 44f, 3f, new Color(0.3f, 0.36f, 0.4f, 1f), Align.center);
    }

    @Override
    protected void drawContent(float width, float height) {
        for (int i = 0; i < ROWS.length; i++) {
            Rectangle row = slot(i);
            if (i == cursor) {
                assets.batch.setColor(HIGHLIGHT);
                assets.batch.draw(assets.ui.findRegion("white"), row.x - 6f, row.y, row.width + 12f, row.height);
                assets.batch.setColor(Color.WHITE);
            }
            float middle = row.y + row.height / 2f;
            assets.text(assets.flatFont, ROWS[i], row.x, middle + 7f, 2f, INK, Align.left);
            float right = row.x + row.width;
            assets.text(assets.flatFont, "<", right - 200f, middle + 7f, 2f, INK, Align.left);
            assets.text(assets.flatFont, value(i), right - 104f, middle + 7f, 2f, INK, Align.center);
            assets.text(assets.flatFont, ">", right - 10f, middle + 7f, 2f, INK, Align.right);
        }
        drawButton("Reset", slot(RESET), cursor == RESET);
        drawButton("Back", slot(BACK), cursor == BACK);
        if (confirmLeft > 0f) drawConfirm(width, height);
    }

    private void drawConfirm(float width, float height) {
        float w = 380f;
        float h = 100f;
        assets.panel.draw(assets.batch, (width - w) / 2f, (height - h) / 2f, w, h);
        assets.text("Keep these settings?", width / 2f, height / 2f + 28f, 2f, Color.WHITE, Align.center);
        assets.text("Enter = keep   Esc = undo (" + (int) Math.ceil(confirmLeft) + ")", width / 2f, height / 2f - 6f, 1f, Color.LIGHT_GRAY, Align.center);
    }

    @Override
    protected void drawButton(String label, Rectangle b, boolean on) {
        (on ? assets.tabOn : assets.tab).draw(assets.batch, b.x, b.y, b.width, b.height);
        assets.text(label, b.x + b.width / 2f, b.y + 24f, 2f, on ? Color.WHITE : new Color(0.7f, 0.76f, 0.71f, 1f), Align.center);
    }

    @Override
    protected void drawHelp(float width, float height) {
        assets.text(assets.flatFont, "W/S pick a row, A/D or arrows to change", width / 2f, 104f, 1f, INK, Align.center);
    }

    @Override
    public boolean isOverlay() {
        return true;
    }

    // used for Reset, a fresh settings object with nothing saved
    private static class NoSave implements com.GroupF.frontend.hud.SaveStore {
        @Override public int getInt(String key) { return 0; }
        @Override public void putInt(String key, int value) { }
        @Override public void flush() { }
    }
}
