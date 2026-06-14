package com.cccstudio.circleit;

import javax.swing.*;
import java.awt.*;

public class Menu extends JPanel {

    public Menu() {
        setLayout(new FlowLayout(FlowLayout.CENTER));
        var playButton = new JButton("Play");
        playButton.addActionListener(ignored ->
            Main.changeLocation(Location.GAME));
        add(new JLabel("Circle It!"));
        add(playButton);
    }

}
