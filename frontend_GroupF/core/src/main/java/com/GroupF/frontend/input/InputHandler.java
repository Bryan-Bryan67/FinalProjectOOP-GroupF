package com.GroupF.frontend.input;

import java.util.EnumMap;
import java.util.Map;

// Command Pattern, maps actions to commands and runs them when their key is pressed
public class InputHandler {
    private final Keybinds keybinds;
    private final Map<Action, Command> commands = new EnumMap<>(Action.class);

    public InputHandler(Keybinds keybinds) {
        this.keybinds = keybinds;
    }

    public void bind(Action action, Command command) {
        commands.put(action, command);
    }

    // call once per frame
    public void update() {
        for (Map.Entry<Action, Command> entry : commands.entrySet()) {
            if (keybinds.justPressed(entry.getKey())) entry.getValue().execute();
        }
    }
}
