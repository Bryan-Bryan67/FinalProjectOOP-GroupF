package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.network.ScoreboardFacade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

public class AccountState extends GameState {
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color MUTED = new Color(0.45f, 0.39f, 0.34f, 1f);
    private static final Color OK_COLOR = new Color(0.18f, 0.52f, 0.26f, 1f);
    private static final Color ERR_COLOR = new Color(0.75f, 0.14f, 0.12f, 1f);
    private static final int MAX_LEN = 24;

    private final ScoreboardFacade facade = ScoreboardFacade.getInstance();
    private final StringBuilder username = new StringBuilder();
    private final StringBuilder password = new StringBuilder();
    private final Vector2 mouse = new Vector2();

    private int activeField = 0; // 0 = username, 1 = password
    private boolean busy = false;
    private float time = 0f;
    private String statusText = "";
    private Color statusColor = INK;

    private final InputProcessor inputProcessor = new InputAdapter() {
        @Override
        public boolean keyTyped(char character) {
            if (busy) return true;
            if (character == '\b') {
                StringBuilder target = activeField == 0 ? username : password;
                if (target.length() > 0) target.deleteCharAt(target.length() - 1);
                return true;
            }
            if (character == '\t') {
                activeField = 1 - activeField;
                return true;
            }
            if (character == '\r' || character == '\n') {
                if (activeField == 0) {
                    activeField = 1;
                } else {
                    submitLogin();
                }
                return true;
            }
            if (character >= 32 && character < 127) {
                StringBuilder target = activeField == 0 ? username : password;
                if (target.length() < MAX_LEN) target.append(character);
                return true;
            }
            return false;
        }
    };

    public AccountState(GameStateManager states, Assets assets) {
        super(states, assets);
        if (facade.isLoggedIn()) {
            username.append(facade.getCurrentUsername());
            statusText = "Logged in as " + facade.getCurrentUsername();
            statusColor = OK_COLOR;
        }
        Gdx.input.setInputProcessor(inputProcessor);
    }

    @Override
    public boolean isOverlay() {
        return true;
    }

    @Override
    public void update(float delta) {
        time += delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            states.pop();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            activeField = 1 - activeField;
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            ui.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
            if (usernameBox().contains(mouse)) {
                activeField = 0;
            } else if (passwordBox().contains(mouse)) {
                activeField = 1;
            } else if (loginButton().contains(mouse)) {
                submitLogin();
            } else if (registerButton().contains(mouse)) {
                submitRegister();
            } else if (backButton().contains(mouse)) {
                states.pop();
            } else if (facade.isLoggedIn() && logoutButton().contains(mouse)) {
                facade.logout();
                password.setLength(0);
                statusText = "Logged out";
                statusColor = MUTED;
            }
        }
    }

    private void submitLogin() {
        if (busy) return;
        String u = username.toString().trim();
        String p = password.toString();
        if (u.isEmpty() || p.isEmpty()) {
            statusText = "Enter username and password";
            statusColor = ERR_COLOR;
            return;
        }
        busy = true;
        statusText = "Logging in...";
        statusColor = MUTED;
        facade.login(u, p,
            loggedIn -> {
                busy = false;
                statusText = "Logged in as " + loggedIn;
                statusColor = OK_COLOR;
            },
            err -> {
                busy = false;
                statusText = err;
                statusColor = ERR_COLOR;
            });
    }

    private void submitRegister() {
        if (busy) return;
        String u = username.toString().trim();
        String p = password.toString();
        if (u.isEmpty() || p.isEmpty()) {
            statusText = "Enter username and password";
            statusColor = ERR_COLOR;
            return;
        }
        busy = true;
        statusText = "Creating account...";
        statusColor = MUTED;
        facade.register(u, p,
            registered -> {
                busy = false;
                statusText = "Account created: " + registered;
                statusColor = OK_COLOR;
            },
            err -> {
                busy = false;
                statusText = err;
                statusColor = ERR_COLOR;
            });
    }

    private Rectangle usernameBox() {
        return new Rectangle(ui.getWorldWidth() / 2f - 150f, ui.getWorldHeight() * 0.58f, 300f, 34f);
    }

    private Rectangle passwordBox() {
        return new Rectangle(ui.getWorldWidth() / 2f - 150f, ui.getWorldHeight() * 0.45f, 300f, 34f);
    }

    private Rectangle loginButton() {
        return new Rectangle(ui.getWorldWidth() / 2f - 150f, ui.getWorldHeight() * 0.25f, 142f, 40f);
    }

    private Rectangle registerButton() {
        return new Rectangle(ui.getWorldWidth() / 2f + 8f, ui.getWorldHeight() * 0.25f, 142f, 40f);
    }

    private Rectangle logoutButton() {
        return new Rectangle(ui.getWorldWidth() / 2f - 150f, ui.getWorldHeight() * 0.14f, 142f, 36f);
    }

    private Rectangle backButton() {
        float x = facade.isLoggedIn() ? ui.getWorldWidth() / 2f + 8f : ui.getWorldWidth() / 2f - 75f;
        float w = facade.isLoggedIn() ? 142f : 150f;
        return new Rectangle(x, ui.getWorldHeight() * 0.14f, w, 36f);
    }

    @Override
    public void render() {
        applyUi();
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        assets.batch.begin();
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        assets.paper.draw(assets.batch, width / 2f - 210f, height * 0.10f, 420f, height * 0.78f);

        assets.text(assets.flatFont, "Account", width / 2f, height * 0.82f, 3.5f, INK, Align.center);

        String cursor = ((int) (time * 2f) % 2 == 0) ? "_" : "";

        Rectangle uBox = usernameBox();
        assets.text(assets.flatFont, "Username:", uBox.x, uBox.y + 52f, 1.5f, INK, Align.left);
        (activeField == 0 ? assets.buttonOn : assets.panel).draw(assets.batch, uBox.x, uBox.y, uBox.width, uBox.height);
        assets.text(assets.flatFont, username + (activeField == 0 ? cursor : ""), uBox.x + 10f, uBox.y + 23f, 1.6f,
            activeField == 0 ? Color.WHITE : INK, Align.left);

        Rectangle pBox = passwordBox();
        assets.text(assets.flatFont, "Password:", pBox.x, pBox.y + 52f, 1.5f, INK, Align.left);
        (activeField == 1 ? assets.buttonOn : assets.panel).draw(assets.batch, pBox.x, pBox.y, pBox.width, pBox.height);
        assets.text(assets.flatFont, maskedPassword() + (activeField == 1 ? cursor : ""), pBox.x + 10f, pBox.y + 23f, 1.6f,
            activeField == 1 ? Color.WHITE : INK, Align.left);

        if (!statusText.isEmpty()) {
            assets.text(assets.flatFont, statusText, width / 2f, height * 0.39f, 1.4f, statusColor, Align.center);
        }

        drawButton(loginButton(), "Login");
        drawButton(registerButton(), "Register");
        if (facade.isLoggedIn()) {
            drawButton(logoutButton(), "Logout");
        }
        drawButton(backButton(), "Back");

        assets.text("Type to edit, Tab to switch field, Esc to go back", width / 2f, 24f, 1f, Color.WHITE, Align.center);
        assets.batch.setColor(Color.WHITE);
        assets.batch.end();
    }

    private void drawButton(Rectangle r, String label) {
        assets.button.draw(assets.batch, r.x, r.y, r.width, r.height);
        assets.text(label, r.x + r.width / 2f, r.y + r.height * 0.65f, 1.6f, Color.WHITE, Align.center);
    }

    private String maskedPassword() {
        StringBuilder sb = new StringBuilder(password.length());
        for (int i = 0; i < password.length(); i++) sb.append('*');
        return sb.toString();
    }

    @Override
    public void dispose() {
        if (Gdx.input.getInputProcessor() == inputProcessor) {
            Gdx.input.setInputProcessor(null);
        }
    }
}
