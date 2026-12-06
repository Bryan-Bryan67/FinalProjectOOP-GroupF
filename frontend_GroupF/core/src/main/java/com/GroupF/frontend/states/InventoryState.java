package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.objects.inventory.Inventory;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayList;
import java.util.List;

// Inventory overlay opened with I in PlayState
public class InventoryState extends GameState {
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color OK_COLOR = new Color(0.18f, 0.52f, 0.26f, 1f);
    private static final Color ERR_COLOR = new Color(0.75f, 0.14f, 0.12f, 1f);
    private static final Color DIM = new Color(0.68f, 0.74f, 0.69f, 1f);

    private static final class Entry {
        final String label;
        final String detail;
        final Runnable action;

        Entry(String label, String detail, Runnable action) {
            this.label = label;
            this.detail = detail;
            this.action = action;
        }
    }

    private final Player player;
    private final Inventory inventory;
    private final Vector2 mouse = new Vector2();
    private final List<Entry> entries = new ArrayList<>();

    private int selected = 0;
    private float time = 0f;
    private String feedback = "";
    private Color feedbackColor = INK;

    public InventoryState(GameStateManager states, Assets assets, Player player) {
        super(states, assets);
        this.player = player;
        this.inventory = player.getInventory();
        rebuildEntries();
    }

    private void rebuildEntries() {
        entries.clear();
        Weapon equipped = inventory.getEquippedWeapon();
        entries.add(slotEntry(1, "Primary", inventory.getSlot1Weapon(), equipped));
        entries.add(slotEntry(2, "Secondary", inventory.getSlot2Weapon(), equipped));
        entries.add(slotEntry(3, "Melee", inventory.getMeleeWeapon(), equipped));
        entries.add(new Entry(
            "Use Medkit (" + inventory.getMedkits() + ")",
            "+50 HP",
            () -> {
                if (player.useHealItem()) {
                    setFeedback("Used Medkit (+50 HP)", OK_COLOR);
                } else if (player.getCurrentHp() >= player.getMaxHp()) {
                    setFeedback("Health is already full", ERR_COLOR);
                } else {
                    setFeedback("No Medkits left", ERR_COLOR);
                }
            }
        ));
        entries.add(new Entry(
            "Equip Armor Plate (" + inventory.getArmorPlates() + ")",
            "+50 Armor",
            () -> {
                if (player.equipArmorPlate()) {
                    setFeedback("Equipped Armor Plate (+50 Armor)", OK_COLOR);
                } else if (player.getCurrentArmor() >= player.getMaxArmor()) {
                    setFeedback("Armor is already full", ERR_COLOR);
                } else {
                    setFeedback("No Armor Plates left", ERR_COLOR);
                }
            }
        ));
        entries.add(new Entry(
            "Bombs: " + inventory.getBombs(),
            "Press G in game",
            () -> setFeedback("Press G in game to throw a Bomb", INK)
        ));
    }

    private Entry slotEntry(int slot, String title, Weapon weapon, Weapon equipped) {
        if (weapon == null) {
            return new Entry("[" + slot + "] " + title + ": Empty", "", () -> setFeedback(title + " slot is empty", ERR_COLOR));
        }
        boolean isEquipped = weapon == equipped;
        String detail = weapon.getType() == Weapon.WeaponType.RANGED
            ? weapon.getCurrentAmmo() + "/" + weapon.getMaxAmmo() + (isEquipped ? " (Equipped)" : "")
            : (isEquipped ? "Equipped" : "Melee");
        return new Entry("[" + slot + "] " + weapon.getName(), detail, () -> {
            player.equipSlot(slot);
            AssetManager.getInstance().playSound("menu_click");
            setFeedback("Equipped " + weapon.getName(), OK_COLOR);
        });
    }

    private void setFeedback(String text, Color color) {
        this.feedback = text;
        this.feedbackColor = color;
    }

    @Override
    public boolean isOverlay() {
        return true;
    }

    @Override
    public void update(float delta) {
        time += delta;
        assets.useCrosshair(false);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            states.pop();
            return;
        }
        int totalRows = entries.size() + 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = Math.floorMod(selected - 1, totalRows);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = Math.floorMod(selected + 1, totalRows);
        }

        boolean mouseMoved = Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0;
        boolean clicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (mouseMoved || clicked) {
            ui.unproject(mouse.set(Gdx.input.getX(), Gdx.input.getY()));
            for (int i = 0; i < totalRows; i++) {
                if (rowRect(i).contains(mouse)) {
                    selected = i;
                    if (clicked) {
                        activate(i);
                        return;
                    }
                }
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            activate(selected);
        }
    }

    private void activate(int index) {
        if (index == entries.size()) {
            AssetManager.getInstance().playSound("menu_click");
            states.pop();
            return;
        }
        entries.get(index).action.run();
        rebuildEntries();
    }

    private Rectangle rowRect(int index) {
        float width = 390f;
        float x = (ui.getWorldWidth() - width) / 2f;
        float y = ui.getWorldHeight() * 0.65f - index * 34f;
        return new Rectangle(x, y, width, 30f);
    }

    @Override
    public void render() {
        applyUi();
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        assets.batch.begin();
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        assets.paper.draw(assets.batch, width / 2f - 220f, height * 0.08f, 440f, height * 0.84f);

        assets.text(assets.flatFont, "Inventory", width / 2f, height * 0.87f, 3f, INK, Align.center);
        String statsLine = "HP: " + player.getCurrentHp() + "/" + player.getMaxHp()
            + "   Armor: " + player.getCurrentArmor() + "/" + player.getMaxArmor();
        assets.text(assets.flatFont, statsLine, width / 2f, height * 0.79f, 1.25f, INK, Align.center);
        String matLine = "Metal: " + inventory.getMetalParts()
            + "   Cloth: " + inventory.getCloth()
            + "   Powder: " + inventory.getGunpowder()
            + "   Wood: " + inventory.getWood();
        assets.text(assets.flatFont, matLine, width / 2f, height * 0.74f, 1.15f, INK, Align.center);

        TextureRegion arrow = assets.ui.findRegion("icon_go");
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            Rectangle box = rowRect(i);
            boolean on = i == selected;
            NinePatch patch = on ? assets.buttonOn : assets.button;
            patch.draw(assets.batch, box.x, box.y, box.width, box.height);
            Color c = on ? Color.WHITE : DIM;
            assets.text(e.label, box.x + 28f, box.y + 20f, 1.3f, c, Align.left);
            assets.text(e.detail, box.x + box.width - 10f, box.y + 20f, 1.15f, c, Align.right);
            if (on) {
                float nudge = 2f * MathUtils.sin(time * 6f);
                assets.batch.draw(arrow, box.x + 6f + nudge, box.y + 5f, 18f, 18f);
            }
        }

        Rectangle closeBox = rowRect(entries.size());
        boolean closeOn = selected == entries.size();
        (closeOn ? assets.buttonOn : assets.button).draw(assets.batch, closeBox.x, closeBox.y, closeBox.width, closeBox.height);
        assets.text("Close", width / 2f, closeBox.y + 20f, 1.35f, closeOn ? Color.WHITE : DIM, Align.center);

        if (!feedback.isEmpty()) {
            assets.text(assets.flatFont, feedback, width / 2f, height * 0.12f, 1.3f, feedbackColor, Align.center);
        }
        assets.text("W/S or arrows, Enter to use/equip, I/Esc to close", width / 2f, 22f, 1f, Color.WHITE, Align.center);
        assets.batch.setColor(Color.WHITE);
        assets.batch.end();
    }
}
