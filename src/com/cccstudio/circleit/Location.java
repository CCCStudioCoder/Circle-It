package com.cccstudio.circleit;

import javax.swing.*;
import java.util.function.Supplier;

public enum Location {
    MENU(Menu::new),
    GAME(GameRenderer::new),
    HISTORY(JPanel::new); //TODO

    private final Supplier<JPanel> content;
    Location(Supplier<JPanel> content) {
        this.content = content;
    }

    public JPanel getContent() {
        return content.get();
    }
}
