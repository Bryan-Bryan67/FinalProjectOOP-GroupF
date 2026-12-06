package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.input.Action;
import com.GroupF.frontend.input.Keybinds;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

// controls page, pick a row and press a key to change it
public class ControlsState extends MenuState {
    private static final Action[] ROWS = Action.values();
    private static final int PER_COLUMN = (ROWS.length + 1) / 2;
    private static final float COLUMN_WIDTH = 236f;
    private static final float COLUMN_GAP = 20f;
    private static final float ROW_HEIGHT = 34f;
    private static final float KEY_WIDTH = 84f;
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color FADED = new Color(0.26f, 0.2f, 0.17f, 0.45f);
    private static final Color KEY_TEXT = new Color(0.2f, 0.18f, 0.18f, 1f);
    private static final Color HIGHLIGHT = new Color(0.2f, 0.45f, 0.3f, 0.18f);
    // rows, then the reset and back buttons
    private static final int RESET = ROWS.length;
    private static final int BACK = ROWS.length + 1;

    private final Keybinds keys;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector2 mouse = new Vector2();
    private int cursor = BACK;
    private boolean waiting;

    public ControlsState(GameStateManager states, Assets assets) {
        super(states, assets, "Controls", "", new Color(0.3f, 0.36f, 0.4f, 1f));
        keys = assets.keybinds;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (waiting) {
            listenForKey();
            return;
        }
        if (pressed(Input.Keys.ESCAPE, Input.Keys.P)) {
            states.pop();
            return;
        }
        moveCursor();
        boolean clicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0 || clicked) {
            ui.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
            for (int i = 0; i <= BACK; i++) {
                if (!slot(i).contains(mouse)) continue;
                cursor = i;
                if (clicked) activate();
            }
        }
        if (pressed(Input.Keys.ENTER, Input.Keys.SPACE)) activate();
    }

    private void moveCursor() {
        if (pressed(Input.Keys.W, Input.Keys.UP)) cursor = cursor == BACK || cursor == RESET ? ROWS.length - 1 : Math.max(0, cursor - 1);
        if (pressed(Input.Keys.S, Input.Keys.DOWN)) cursor = cursor >= ROWS.length - 1 ? (cursor == BACK ? BACK : Math.min(BACK, cursor + 1)) : cursor + 1;
        if (pressed(Input.Keys.D, Input.Keys.RIGHT)) cursor = cursor == RESET ? BACK : cursor < PER_COLUMN ? Math.min(ROWS.length - 1, cursor + PER_COLUMN) : cursor;
        if (pressed(Input.Keys.A, Input.Keys.LEFT)) cursor = cursor == BACK ? RESET : cursor >= PER_COLUMN && cursor < ROWS.length ? cursor - PER_COLUMN : cursor;
    }

    private void activate() {
        if (cursor == BACK) states.pop();
        else if (cursor == RESET) keys.resetDefaults();
        else if (ROWS[cursor].canRebind()) waiting = true;
    }

    // first key pressed becomes the new one, Esc cancels
    private void listenForKey() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            waiting = false;
            return;
        }
        for (int key = 0; key <= Input.Keys.MAX_KEYCODE; key++) {
            if (key != Input.Keys.ANY_KEY && Gdx.input.isKeyJustPressed(key)) {
                keys.set(ROWS[cursor], key);
                waiting = false;
                return;
            }
        }
    }

    // where row i (or a button) is on screen
    private Rectangle slot(int i) {
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        float left = width / 2f - COLUMN_WIDTH - COLUMN_GAP / 2f;
        if (i == RESET) return new Rectangle(width / 2f - 158f, 46f, 150f, 34f);
        if (i == BACK) return new Rectangle(width / 2f + 8f, 46f, 150f, 34f);
        int column = i / PER_COLUMN;
        float top = height - 116f;
        return new Rectangle(left + column * (COLUMN_WIDTH + COLUMN_GAP), top - (i % PER_COLUMN) * ROW_HEIGHT, COLUMN_WIDTH, ROW_HEIGHT - 2f);
    }

    @Override
    protected void drawBackground(float width, float height) {
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        float panelWidth = COLUMN_WIDTH * 2f + COLUMN_GAP + 44f;
        assets.paper.draw(assets.batch, (width - panelWidth) / 2f, 30f, panelWidth, height - 52f);
    }

    @Override
    protected void drawTitle(float width, float height) {
        assets.text(assets.flatFont, "Controls", width / 2f, height - 44f, 3f, new Color(0.3f, 0.36f, 0.4f, 1f), Align.center);
    }

    @Override
    protected void drawContent(float width, float height) {
        for (int i = 0; i < ROWS.length; i++) drawRow(i);
        drawButton("Reset", slot(RESET), cursor == RESET);
        drawButton("Back", slot(BACK), cursor == BACK);
    }

    private void drawRow(int i) {
        Rectangle row = slot(i);
        Action action = ROWS[i];
        if (i == cursor) {
            assets.batch.setColor(HIGHLIGHT);
            assets.batch.draw(assets.ui.findRegion("white"), row.x - 6f, row.y, row.width + 12f, row.height);
            assets.batch.setColor(Color.WHITE);
        }
        float middle = row.y + row.height / 2f;
        Color labelColor = action.canRebind() ? INK : FADED;
        assets.text(assets.flatFont, action.label, row.x, middle + 7f, 2f, labelColor, Align.left);
        String key = waiting && i == cursor ? "..." : keys.keyName(action);
        float keyX = row.x + row.width - KEY_WIDTH;
        assets.key.draw(assets.batch, keyX, row.y + 1f, KEY_WIDTH, row.height - 2f);
        // long key names get smaller so they fit the cap
        float scale = key.length() * 12f > KEY_WIDTH - 12f ? 1f : 2f;
        assets.flatFont.getData().setScale(scale);
        layout.setText(assets.flatFont, key);
        assets.text(assets.flatFont, key, keyX + KEY_WIDTH / 2f, middle + layout.height / 2f + 3f, scale, KEY_TEXT, Align.center);
    }

    @Override
    protected void drawButton(String label, Rectangle b, boolean on) {
        (on ? assets.tabOn : assets.tab).draw(assets.batch, b.x, b.y, b.width, b.height);
        assets.text(label, b.x + b.width / 2f, b.y + 24f, 2f, on ? Color.WHITE : new Color(0.7f, 0.76f, 0.71f, 1f), Align.center);
    }

    @Override
    protected void drawHelp(float width, float height) {
        String help = waiting ? "Press a key for " + ROWS[cursor].label + ", Esc to cancel" : "Pick a row and press Enter to change it";
        assets.text(assets.flatFont, help, width / 2f, 104f, 1f, INK, Align.center);
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
