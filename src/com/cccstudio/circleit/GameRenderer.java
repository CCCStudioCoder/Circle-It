package com.cccstudio.circleit;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GameRenderer extends JPanel {

    private static Game currentGame;

    private JPanel content;
    private boolean turn;

    public GameRenderer() {
        currentGame = new Game();
        this.turn = true;
        paint();
        add(content);
    }

    public void caseClicked(int index) {
        Game.Move move = currentGame.getAvailableMoves(turn).stream().filter(targetMove ->
                targetMove.coords().isAt(index)).findFirst().orElse(null);
        assert move != null;
        currentGame.applyMove(move, turn);
        turn = !turn;
        paint();
    }

    public void paint() {
        var panel = new JPanel();
        panel.setLayout(new GridLayout(8, 8));
        ArrayList<Game.Move> available = currentGame.getAvailableMoves(turn);
        for (int i = 0; i < currentGame.board.size(); i++) {
            CaseRenderer.Types type = CaseRenderer.Types.of(currentGame.board.get(i));
            int finalI = i;
            if(available.stream().anyMatch(move -> move.coords().isAt(finalI)))
                type = CaseRenderer.Types.AVAILABLE;

            panel.add(new CaseRenderer(i, type, this));
        }
        this.content = panel;
        repaint();
        revalidate();
    }

}