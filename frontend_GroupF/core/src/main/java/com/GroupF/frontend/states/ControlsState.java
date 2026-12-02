package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

// how to play page, keys are from the GDD
public class ControlsState extends MenuState {
    private static final String[][] KEYS = {
        {"WASD", "Move"}, {"Shift", "Sprint"}, {"Mouse", "Aim"}, {"Click", "Attack"}, {"1 2", "Guns"}, {"3", "Melee"},
        {"Q", "Heal"}, {"G", "Throw"}, {"F", "Craft"}, {"I", "Inventory"}, {"Esc", "Pause"}
    };
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color KEY_TEXT = new Color(0.2f, 0.18f, 0.18f, 1f);
    private static final float ROW = 34f;

    public ControlsState(GameStateManager states, Assets assets) {
        super(states, assets, "Controls", "", new Color(0.3f, 0.36f, 0.4f, 1f));
        setButtonTop(0.11f);
        addOption("Back", states::pop);
    }

    @Override
    public void update(float delta) {
        if (pressed(Input.Keys.ESCAPE, Input.Keys.P)) {
            states.pop();
            return;
        }
        super.update(delta);
    }

    @Override
    protected void drawContent(float width, float height) {
        float top = height * 0.68f;
        int half = (KEYS.length + 1) / 2;
        for (int i = 0; i < KEYS.length; i++) {
            float x = width / 2f + (i < half ? -175f : 15f);
            float y = top - (i % half) * ROW;
            String key = KEYS[i][0];
            float keyWidth = Math.max(36f, key.length() * 12f + 16f);
            assets.key.draw(assets.batch, x, y - 22f, keyWidth, 30f);
            assets.text(assets.flatFont, key, x + keyWidth / 2f, y, 2f, KEY_TEXT, Align.center);
            assets.text(assets.flatFont, KEYS[i][1], x + keyWidth + 8f, y, 2f, INK, Align.left);
        }
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
