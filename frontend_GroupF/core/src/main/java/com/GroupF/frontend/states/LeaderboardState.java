package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.network.ScoreEntry;
import com.GroupF.frontend.network.ScoreboardFacade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.Collections;
import java.util.List;

public class LeaderboardState extends GameState {
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color SELF_COLOR = new Color(0.18f, 0.52f, 0.26f, 1f);
    private static final Color ERR_COLOR = new Color(0.75f, 0.14f, 0.12f, 1f);
    private static final int LIMIT = 10;

    private final ScoreboardFacade facade = ScoreboardFacade.getInstance();
    private final Vector2 mouse = new Vector2();
    private List<ScoreEntry> entries = Collections.emptyList();
    private String statusText = "Loading leaderboard...";
    private Color statusColor = INK;

    public LeaderboardState(GameStateManager states, Assets assets) {
        super(states, assets);
        refresh();
    }

    private void refresh() {
        statusText = "Loading leaderboard...";
        statusColor = INK;
        facade.fetchLeaderboard(LIMIT,
            loaded -> {
                entries = loaded;
                statusText = loaded.isEmpty() ? "No scores recorded yet" : "";
                statusColor = INK;
            },
            err -> {
                entries = Collections.emptyList();
                statusText = err;
                statusColor = ERR_COLOR;
            });
    }

    @Override
    public boolean isOverlay() {
        return true;
    }

    @Override
    public void update(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            states.pop();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            refresh();
            return;
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            ui.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
            if (backButton().contains(mouse)) {
                states.pop();
            } else if (refreshButton().contains(mouse)) {
                refresh();
            }
        }
    }

    private Rectangle refreshButton() {
        return new Rectangle(ui.getWorldWidth() / 2f - 155f, ui.getWorldHeight() * 0.11f, 145f, 36f);
    }

    private Rectangle backButton() {
        return new Rectangle(ui.getWorldWidth() / 2f + 10f, ui.getWorldHeight() * 0.11f, 145f, 36f);
    }

    @Override
    public void render() {
        applyUi();
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        assets.batch.begin();
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        assets.paper.draw(assets.batch, width / 2f - 220f, height * 0.08f, 440f, height * 0.82f);

        assets.text(assets.flatFont, "Leaderboard", width / 2f, height * 0.84f, 3.5f, INK, Align.center);

        if (!statusText.isEmpty()) {
            assets.text(assets.flatFont, statusText, width / 2f, height * 0.56f, 1.6f, statusColor, Align.center);
        } else {
            float leftX = width / 2f - 175f;
            float rightX = width / 2f + 175f;
            float startY = height * 0.72f;
            String me = facade.getCurrentUsername();

            for (int i = 0; i < Math.min(LIMIT, entries.size()); i++) {
                ScoreEntry entry = entries.get(i);
                float y = startY - i * 24f;
                String name = entry.getUsername() != null ? entry.getUsername() : "unknown";
                boolean isMe = me != null && me.equals(name);
                Color rowColor = isMe ? SELF_COLOR : INK;
                assets.text(assets.flatFont, "#" + (i + 1) + "  " + name, leftX, y, 1.5f, rowColor, Align.left);
                assets.text(assets.flatFont, String.valueOf(entry.getScore()), rightX, y, 1.5f, rowColor, Align.right);
            }
        }

        Rectangle rf = refreshButton();
        assets.button.draw(assets.batch, rf.x, rf.y, rf.width, rf.height);
        assets.text("Refresh", rf.x + rf.width / 2f, rf.y + 24f, 1.6f, Color.WHITE, Align.center);

        Rectangle bk = backButton();
        assets.button.draw(assets.batch, bk.x, bk.y, bk.width, bk.height);
        assets.text("Back", bk.x + bk.width / 2f, bk.y + 24f, 1.6f, Color.WHITE, Align.center);

        assets.text("R to refresh, Esc or Enter to go back", width / 2f, 24f, 1f, Color.WHITE, Align.center);
        assets.batch.setColor(Color.WHITE);
        assets.batch.end();
    }
}
