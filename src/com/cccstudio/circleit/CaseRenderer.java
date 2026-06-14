package com.cccstudio.circleit;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class CaseRenderer extends JComponent implements MouseListener {

    private final int index;
    private final Types type;
    private final GameRenderer parent;

    public CaseRenderer(int index, Types type, GameRenderer parent) {
        this.index = index;
        this.type = type;
        this.parent = parent;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(type.getColor());
        g.fillOval(5, 5, 20, 20);

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 30, 30);
    }

    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        if(this.type == Types.AVAILABLE) this.parent.caseClicked(this.index);
    }

    public enum Types {
        BLUE(0x0000FF),
        RED(0xFF0000),
        EMPTY(0xFFFFFF),
        AVAILABLE(0xAAAAAA);

        private final Color color;
        Types(int color) {
            this.color = new Color(color);
        }

        public Color getColor() {
            return color;
        }

        public static Types of(Game.Case piece) {
            return switch(piece) {
                case BLUE -> Types.BLUE;
                case RED -> Types.RED;
                case EMPTY -> Types.EMPTY;
            };
        }
    }

}
