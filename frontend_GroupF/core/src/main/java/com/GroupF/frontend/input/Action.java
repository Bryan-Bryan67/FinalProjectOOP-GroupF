package com.GroupF.frontend.input;

import com.badlogic.gdx.Input;

// everything the player can do, with the GDD keys as defaults
public enum Action {
    MOVE_UP("Move up", Input.Keys.W),
    MOVE_DOWN("Move down", Input.Keys.S),
    MOVE_LEFT("Move left", Input.Keys.A),
    MOVE_RIGHT("Move right", Input.Keys.D),
    SPRINT("Sprint", Input.Keys.SHIFT_LEFT),
    ATTACK("Attack", Keybinds.MOUSE_LEFT),
    WEAPON_1("Weapon 1", Input.Keys.NUM_1),
    WEAPON_2("Weapon 2", Input.Keys.NUM_2),
    MELEE("Melee", Input.Keys.NUM_3),
    HEAL("Heal", Input.Keys.Q),
    THROW("Throw", Input.Keys.G),
    CRAFT("Craft", Input.Keys.F),
    INVENTORY("Inventory", Input.Keys.I),
    // not in the GDD, used for the bus and barricades
    INTERACT("Interact", Input.Keys.E),
    PAUSE("Pause", Input.Keys.P);

    public final String label;
    public final int defaultKey;

    Action(String label, int defaultKey) {
        this.label = label;
        this.defaultKey = defaultKey;
    }

    // attack stays on the mouse
    public boolean canRebind() {
        return this != ATTACK;
    }
}
