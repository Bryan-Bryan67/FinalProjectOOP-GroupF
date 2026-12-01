package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayList;
import java.util.List;

/** Shared navigation for every menu: W/S or arrows with Enter/Space, or the mouse. */
public abstract class MenuState extends GameState {
    private static final float BUTTON_WIDTH = 240f;
    private static final float BUTTON_HEIGHT = 38f;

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

    protected MenuState(GameStateManager states, Assets assets, String title, String subtitle, Color titleColor) {
        super(states, assets);
        this.title = title;
        this.subtitle = subtitle;
        this.titleColor = titleColor;
    }

    protected void addOption(String label, Runnable action) {
        options.add(new Option(label, action));
    }

    @Override
    public void update(float delta) {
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
                    options.get(i).action.run();
                    return;
                }
            }
        }
        if (pressed(Input.Keys.ENTER, Input.Keys.SPACE)) options.get(selected).action.run();
    }

    protected static boolean pressed(int a, int b) {
        return Gdx.input.isKeyJustPressed(a) || Gdx.input.isKeyJustPressed(b);
    }

    private Rectangle button(int i) {
        float x = (ui.getWorldWidth() - BUTTON_WIDTH) / 2f;
        return new Rectangle(x, ui.getWorldHeight() * 0.48f - i * (BUTTON_HEIGHT + 12f), BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    @Override
    public void render() {
        applyUi();
        float center = ui.getWorldWidth() / 2f;
        float height = ui.getWorldHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        assets.shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (isOverlay()) {
            assets.shapes.setColor(0f, 0f, 0f, 0.65f);
            assets.shapes.rect(0f, 0f, ui.getWorldWidth(), height);
        }
        for (int i = 0; i < options.size(); i++) {
            Rectangle b = button(i);
            assets.shapes.setColor(i == selected ? new Color(0.62f, 0.14f, 0.12f, 1f) : new Color(0.18f, 0.18f, 0.22f, 1f));
            assets.shapes.rect(b.x, b.y, b.width, b.height);
        }
        assets.shapes.end();

        assets.batch.begin();
        draw(title, center, height * 0.82f, 2.8f, titleColor);
        draw(subtitle, center, height * 0.67f, 1.1f, Color.LIGHT_GRAY);
        for (int i = 0; i < options.size(); i++) {
            Rectangle b = button(i);
            draw(options.get(i).label, center, b.y + 26f, 1.2f, Color.WHITE);
        }
        draw("W/S or arrows: move    Enter: select", center, 28f, 0.9f, Color.GRAY);
        assets.batch.end();
    }

    private void draw(String text, float x, float y, float scale, Color color) {
        assets.font.getData().setScale(scale);
        assets.font.setColor(color);
        assets.font.draw(assets.batch, text, x, y, 0f, Align.center, false);
    }
}
