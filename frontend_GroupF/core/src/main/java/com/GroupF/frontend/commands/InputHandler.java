package com.GroupF.frontend.commands;

import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import java.util.ArrayList;
import java.util.List;

//Command Pattern :
//Reads user inputs

public class InputHandler {
    private float targetX;
    private float targetY;
    private final MoveCommand moveCommand = new MoveCommand();
    private final Command attackCommand = (p, bm) -> { if (p != null) p.attack(targetX, targetY, bm); };
    private final Command equipSlot1 = (p, bm) -> { if (p != null) p.equipSlot(1); };
    private final Command equipSlot2 = (p, bm) -> { if (p != null) p.equipSlot(2); };
    private final Command equipMelee = (p, bm) -> { if (p != null) p.equipSlot(3); };
    private final Command healCommand = (p, bm) -> { if (p != null) p.useHealItem(); };
    private final Command throwBombCommand = (p, bm) -> { if (p != null) p.throwBomb(targetX, targetY); };
    private final Command interactCommand = (p, bm) -> System.out.println("[InteractCommand] Key F pressed: Accessing crafting bench / interactive station.");
    private final Command openInventoryCommand = (p, bm) -> System.out.println("[OpenInventoryCommand] Key I pressed: Toggling inventory display.");
    private final List<Command> activeCommands = new ArrayList<>();
    public List<Command> handleInput(Player player, float delta, float mouseWorldX, float mouseWorldY) {
        return handleInput(player, delta, mouseWorldX, mouseWorldY, null);
    }

    public List<Command> handleInput(Player player, float delta, float mouseWorldX, float mouseWorldY, GameMap map) {
        activeCommands.clear();
        if (Gdx.input == null || player == null) return activeCommands;
        this.targetX = mouseWorldX;
        this.targetY = mouseWorldY;
        float dx = 0f;
        float dy = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) dy += 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) dy -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) dx -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dx += 1f;

        boolean sprintRequested = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        moveCommand.set(dx, dy, sprintRequested, delta, map);
        activeCommands.add(moveCommand);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            activeCommands.add(equipSlot1);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            activeCommands.add(equipSlot2);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            activeCommands.add(equipMelee);
        }
        Weapon equipped = player.getInventory().getEquippedWeapon();
        boolean isAutomatic = (equipped != null && equipped.isAutomatic());
        boolean attackTriggered = isAutomatic
            ? Gdx.input.isButtonPressed(Input.Buttons.LEFT)
            : Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (attackTriggered) {
            activeCommands.add(attackCommand);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            activeCommands.add(healCommand);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
            activeCommands.add(throwBombCommand);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            activeCommands.add(interactCommand);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            activeCommands.add(openInventoryCommand);
        }
        return activeCommands;
    }
    public void executeCommands(Player player, BulletManager bulletManager, float delta, float mouseWorldX, float mouseWorldY) {
        executeCommands(player, bulletManager, delta, mouseWorldX, mouseWorldY, null);
    }
    public void executeCommands(Player player, BulletManager bulletManager, float delta, float mouseWorldX, float mouseWorldY, GameMap map) {
        List<Command> commands = handleInput(player, delta, mouseWorldX, mouseWorldY, map);
        for (Command cmd : commands) {
            cmd.execute(player, bulletManager);
        }
    }
}
