package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayList;
import java.util.List;

// base for all menus, W/S or arrows + Enter/Space, mouse works too
public abstract class MenuState extends GameState {
    private static final float BUTTON_WIDTH = 240f;
    private static final float BUTTON_HEIGHT = 46f;
    private static final float GAP = 10f;
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color DIM = new Color(0.68f, 0.74f, 0.69f, 1f);

    private static final class Option {
        final String label;
        final Runnable action;

        Option(String label, Runnable action) {
            this.label = label;
            this.action = action;
        }
    }

    private final String title;
    private final String subtitle;
    private final Color titleColor;
    private final List<Option> options = new ArrayList<>();
    private final Vector2 mouse = new Vector2();
    private int selected;
    private float buttonTop = 0.43f;
    private float time;

    protected MenuState(GameStateManager states, Assets assets, String title, String subtitle, Color titleColor) {
        super(states, assets);
        this.title = title;
        this.subtitle = subtitle;
        this.titleColor = titleColor;
    }

    protected void addOption(String label, Runnable action) {
        options.add(new Option(label, action));
    }

    // lower = buttons further down the screen, 0.43 by default
    protected void setButtonTop(float buttonTop) {
        this.buttonTop = buttonTop;
    }

    // for anything extra between the title and the buttons
    protected void drawContent(float width, float height) { }

    protected int getOptionCount() {
        return options.size();
    }

    protected float getTime() {
        return time;
    }

    @Override
    public void update(float delta) {
        time += delta;
        assets.useCrosshair(false);
        if (options.isEmpty()) return;
        if (pressed(Input.Keys.W, Input.Keys.UP)) selected = Math.floorMod(selected - 1, options.size());
        if (pressed(Input.Keys.S, Input.Keys.DOWN)) selected = Math.floorMod(selected + 1, options.size());

        boolean mouseMoved = Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0;
        boolean clicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (mouseMoved || clicked) {
            ui.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
            for (int i = 0; i < options.size(); i++) {
                if (!button(i).contains(mouse)) continue;
                selected = i;
                if (clicked) {
                    AssetManager.getInstance().playSound("menu_click");
                    options.get(i).action.run();
                    return;
                }
            }
        }
        if (pressed(Input.Keys.ENTER, Input.Keys.SPACE)) {
            AssetManager.getInstance().playSound("menu_click");
            options.get(selected).action.run();
        }
    }

    protected static boolean pressed(int a, int b) {
        return Gdx.input.isKeyJustPressed(a) || Gdx.input.isKeyJustPressed(b);
    }

    // where button i goes, the main menu puts them on the left instead
    protected Rectangle button(int i) {
        float x = (ui.getWorldWidth() - BUTTON_WIDTH) / 2f;
        return new Rectangle(x, ui.getWorldHeight() * buttonTop - i * (BUTTON_HEIGHT + GAP), BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    @Override
    public void render() {
        applyUi();
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        assets.batch.begin();
        drawBackground(width, height);
        drawTitle(width, height);
        drawContent(width, height);

        for (int i = 0; i < options.size(); i++) drawButton(options.get(i).label, button(i), i == selected);
        drawHelp(width, height);
        assets.batch.setColor(Color.WHITE);
        assets.batch.end();
    }

    protected void drawButton(String label, Rectangle b, boolean on) {
        NinePatch patch = on ? assets.buttonOn : assets.button;
        patch.draw(assets.batch, b.x, b.y, b.width, b.height);
        assets.text(label, b.x + b.width / 2f, b.y + 30f, 2f, on ? Color.WHITE : DIM, Align.center);
        if (on) {
            // makes the arrow move a bit
            float nudge = 3f * MathUtils.sin(time * 6f);
            assets.batch.draw(assets.ui.findRegion("icon_go"), b.x + 14f + nudge, b.y + 7f, 32f, 32f);
        }
    }

    protected void drawHelp(float width, float height) {
        assets.text("W/S or arrows, Enter to select", width / 2f, 24f, 1f, Color.WHITE, Align.center);
    }

    protected void drawBackground(float width, float height) {
        float fade = Math.min(1f, time * 4f);
        assets.batch.setColor(1f, 1f, 1f, fade);
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        assets.batch.setColor(Color.WHITE);
        float bottom = button(options.size() - 1).y - 22f;
        assets.paper.draw(assets.batch, width / 2f - 200f, bottom, 400f, height * 0.86f - bottom);
    }

    protected void drawTitle(float width, float height) {
        assets.text(assets.flatFont, title, width / 2f, height * 0.79f, 5f, titleColor, Align.center);
        assets.text(assets.flatFont, subtitle, width / 2f, height * 0.65f, 2f, INK, Align.center);
    }
}
