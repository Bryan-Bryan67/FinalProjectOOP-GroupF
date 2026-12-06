package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.hud.MaterialType;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.inventory.Inventory;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.objects.weapons.WeaponFactory;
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

// Bench crafting overlay, available whenever the player is at the bench in any round
public class CraftingState extends GameState {
    private static final Color INK = new Color(0.26f, 0.2f, 0.17f, 1f);
    private static final Color OK_COLOR = new Color(0.18f, 0.52f, 0.26f, 1f);
    private static final Color ERR_COLOR = new Color(0.75f, 0.14f, 0.12f, 1f);
    private static final Color DIM = new Color(0.68f, 0.74f, 0.69f, 1f);

    private static final class Recipe {
        final String name;
        final String costLabel;
        final int metal, cloth, gunpowder, wood;
        final Runnable reward;

        Recipe(String name, int metal, int cloth, int gunpowder, int wood, Runnable reward) {
            this.name = name;
            this.metal = metal;
            this.cloth = cloth;
            this.gunpowder = gunpowder;
            this.wood = wood;
            this.reward = reward;
            List<String> parts = new ArrayList<>();
            if (metal > 0) parts.add(metal + " Metal");
            if (cloth > 0) parts.add(cloth + " Cloth");
            if (gunpowder > 0) parts.add(gunpowder + " Powder");
            if (wood > 0) parts.add(wood + " Wood");
            this.costLabel = String.join(", ", parts);
        }
    }

    private final Player player;
    private final Inventory inventory;
    private final MaterialsCounter materials;
    private final List<Recipe> recipes = new ArrayList<>();
    private final Vector2 mouse = new Vector2();

    private int selected = 0;
    private float time = 0f;
    private String feedback = "";
    private Color feedbackColor = INK;

    public CraftingState(GameStateManager states, Assets assets, Player player, MaterialsCounter materials) {
        super(states, assets);
        this.player = player;
        this.inventory = player.getInventory();
        this.materials = materials;

        recipes.add(new Recipe("Medkit (+1)", 0, 2, 0, 1, () -> inventory.addMedkits(1)));
        recipes.add(new Recipe("Armor Plate (+1)", 3, 1, 0, 0, () -> inventory.addArmorPlates(1)));
        recipes.add(new Recipe("Bomb (+1)", 2, 0, 2, 0, () -> inventory.addBombs(1)));
        recipes.add(new Recipe("Ammo (+15)", 1, 0, 1, 0, () -> inventory.addAmmoToEquipped(15)));
        recipes.add(new Recipe("Baseball Bat (Melee)", 2, 0, 0, 2, () -> {
            inventory.setMeleeWeapon(WeaponFactory.createBaseballBat());
            player.equipSlot(3);
        }));
        recipes.add(new Recipe("Katana (Melee)", 4, 0, 0, 2, () -> {
            inventory.setMeleeWeapon(WeaponFactory.createKatana());
            player.equipSlot(3);
        }));
        recipes.add(new Recipe("Pistol / +8 Ammo", 3, 0, 2, 0, () -> giveRanged(WeaponFactory.WeaponId.PISTOL, 2, 8)));
        recipes.add(new Recipe("Shotgun / +8 Ammo", 4, 0, 2, 2, () -> giveRanged(WeaponFactory.WeaponId.SHOTGUN, 1, 8)));
        recipes.add(new Recipe("AK-47 / +15 Ammo", 5, 0, 3, 0, () -> giveRanged(WeaponFactory.WeaponId.AK47, 1, 15)));
        recipes.add(new Recipe("Sniper / +5 Ammo", 6, 0, 4, 0, () -> giveRanged(WeaponFactory.WeaponId.SNIPER, 1, 5)));
    }

    private void giveRanged(WeaponFactory.WeaponId id, int slot, int ammoBonus) {
        Weapon current = slot == 1 ? inventory.getSlot1Weapon() : inventory.getSlot2Weapon();
        Weapon created = WeaponFactory.createWeapon(id);
        if (current != null && current.getName().equals(created.getName())) {
            current.addAmmo(ammoBonus);
        } else if (slot == 1) {
            inventory.setSlot1Weapon(created);
        } else {
            inventory.setSlot2Weapon(created);
        }
        player.equipSlot(slot);
    }

    @Override
    public boolean isOverlay() {
        return true;
    }

    @Override
    public void update(float delta) {
        time += delta;
        assets.useCrosshair(false);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            states.pop();
            return;
        }
        int totalRows = recipes.size() + 1; // +1 for Close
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
        if (index == recipes.size()) {
            AssetManager.getInstance().playSound("menu_click");
            states.pop();
            return;
        }
        Recipe r = recipes.get(index);
        if (r.name.startsWith("Ammo") && inventory.getSlot1Weapon() == null && inventory.getSlot2Weapon() == null) {
            feedback = "Craft a gun first!";
            feedbackColor = ERR_COLOR;
            return;
        }
        if (inventory.getMetalParts() < r.metal
            || inventory.getCloth() < r.cloth
            || inventory.getGunpowder() < r.gunpowder
            || inventory.getWood() < r.wood) {
            feedback = "Not enough materials for " + r.name;
            feedbackColor = ERR_COLOR;
            return;
        }
        inventory.addMetalParts(-r.metal);
        inventory.addCloth(-r.cloth);
        inventory.addGunpowder(-r.gunpowder);
        inventory.addWood(-r.wood);
        r.reward.run();
        syncCounters();
        player.notifyInventory();
        player.notifyAmmo();
        AssetManager.getInstance().playSound("menu_click");
        feedback = "Crafted " + r.name + "!";
        feedbackColor = OK_COLOR;
    }

    private void syncCounters() {
        if (materials == null) return;
        materials.set(MaterialType.METAL, inventory.getMetalParts());
        materials.set(MaterialType.CLOTH, inventory.getCloth());
        materials.set(MaterialType.GUNPOWDER, inventory.getGunpowder());
        materials.set(MaterialType.WOOD, inventory.getWood());
    }

    private Rectangle rowRect(int index) {
        float width = 390f;
        float x = (ui.getWorldWidth() - width) / 2f;
        float y = ui.getWorldHeight() * 0.70f - index * 26f;
        return new Rectangle(x, y, width, 24f);
    }

    @Override
    public void render() {
        applyUi();
        float width = ui.getWorldWidth();
        float height = ui.getWorldHeight();
        assets.batch.begin();
        assets.batch.draw(assets.ui.findRegion("dim"), 0f, 0f, width, height);
        assets.paper.draw(assets.batch, width / 2f - 220f, height * 0.07f, 440f, height * 0.87f);

        assets.text(assets.flatFont, "Crafting Bench", width / 2f, height * 0.89f, 2.8f, INK, Align.center);
        String matSummary = "Metal: " + inventory.getMetalParts()
            + "   Cloth: " + inventory.getCloth()
            + "   Powder: " + inventory.getGunpowder()
            + "   Wood: " + inventory.getWood();
        assets.text(assets.flatFont, matSummary, width / 2f, height * 0.80f, 1.25f, INK, Align.center);

        TextureRegion arrow = assets.ui.findRegion("icon_go");
        for (int i = 0; i < recipes.size(); i++) {
            Recipe r = recipes.get(i);
            Rectangle box = rowRect(i);
            boolean on = i == selected;
            NinePatch patch = on ? assets.buttonOn : assets.button;
            patch.draw(assets.batch, box.x, box.y, box.width, box.height);
            Color c = on ? Color.WHITE : DIM;
            assets.text(r.name, box.x + 26f, box.y + 16f, 1.2f, c, Align.left);
            assets.text(r.costLabel, box.x + box.width - 10f, box.y + 16f, 1.05f, c, Align.right);
            if (on) {
                float nudge = 2f * MathUtils.sin(time * 6f);
                assets.batch.draw(arrow, box.x + 6f + nudge, box.y + 4f, 16f, 16f);
            }
        }

        Rectangle closeBox = rowRect(recipes.size());
        boolean closeOn = selected == recipes.size();
        (closeOn ? assets.buttonOn : assets.button).draw(assets.batch, closeBox.x, closeBox.y, closeBox.width, closeBox.height);
        assets.text("Close", width / 2f, closeBox.y + 16f, 1.25f, closeOn ? Color.WHITE : DIM, Align.center);

        if (!feedback.isEmpty()) {
            assets.text(assets.flatFont, feedback, width / 2f, height * 0.11f, 1.25f, feedbackColor, Align.center);
        }
        assets.text("W/S or arrows, Enter to craft, F/Esc to close", width / 2f, 22f, 1f, Color.WHITE, Align.center);
        assets.batch.setColor(Color.WHITE);
        assets.batch.end();
    }
}
