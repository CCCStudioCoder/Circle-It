package com.cccstudio.circleit;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;

public class CaseRenderer extends JComponent implements MouseListener {

    private final int index;
    private final Types type;
    private final GameRenderer parent;
    private final boolean isCenter;

    public CaseRenderer(int index, Types type, GameRenderer parent) {
        this.index = index;
        this.type = type;
        this.parent = parent;
        this.isCenter = List.of(27, 28, 35, 36).contains(index);

        addMouseListener(this);
        setPreferredSize(new Dimension(100, 100));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if(isCenter) {
            g.setColor(Color.GREEN);
            g.fillRect(0, 0, 100, 100);
        }

        g.setColor(type.getColor());
        g.fillOval(20, 20, 60, 60);

        g.setColor(Color.BLACK);
        g.drawRect(0, 0, 100, 100);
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
        if(SwingUtilities.isLeftMouseButton(e)) {
            if(this.type == Types.AVAILABLE) this.parent.caseClicked(this.index);
        } else if (SwingUtilities.isRightMouseButton(e)) {
            this.parent.caseDebugged(this.index);
        }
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
