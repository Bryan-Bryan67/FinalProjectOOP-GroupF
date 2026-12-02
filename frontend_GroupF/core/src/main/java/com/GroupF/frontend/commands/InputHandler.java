package com.GroupF.frontend.commands;

import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import java.util.ArrayList;
import java.util.List;


 //Command Pattern :
 //Reads user inputs

public class InputHandler {
    private final MoveCommand moveCommand = new MoveCommand();
    private final AttackCommand attackCommand = new AttackCommand();
    private final EquipWeaponCommand equipSlot1 = new EquipWeaponCommand(1);
    private final EquipWeaponCommand equipSlot2 = new EquipWeaponCommand(2);
    private final EquipWeaponCommand equipMelee = new EquipWeaponCommand(3);
    private final HealCommand healCommand = new HealCommand();
    private final ThrowBombCommand throwBombCommand = new ThrowBombCommand();
    private final InteractCommand interactCommand = new InteractCommand();
    private final OpenInventoryCommand openInventoryCommand = new OpenInventoryCommand();

    private final List<Command> activeCommands = new ArrayList<>();

    public List<Command> handleInput(Player player, float delta, float mouseWorldX, float mouseWorldY) {
        return handleInput(player, delta, mouseWorldX, mouseWorldY, null);
    }

    public List<Command> handleInput(Player player, float delta, float mouseWorldX, float mouseWorldY, GameMap map) {
        activeCommands.clear();
        if (Gdx.input == null || player == null) return activeCommands;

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
            attackCommand.setTarget(mouseWorldX, mouseWorldY);
            activeCommands.add(attackCommand);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            activeCommands.add(healCommand);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
            throwBombCommand.setTarget(mouseWorldX, mouseWorldY);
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

