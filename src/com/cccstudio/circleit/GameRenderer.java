package com.cccstudio.circleit;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import static java.lang.System.out;

public class GameRenderer extends JPanel {

    private static Game currentGame;

    private boolean turn;
    private boolean gameOver = false;

    public GameRenderer() {
        currentGame = new Game();
        this.turn = true;
        refresh();
    }

    public void caseDebugged(int index) {
        out.println("Debugging case: " + index);
        currentGame.getAvailableMoves(turn, index);
    }

    public void caseClicked(int index) {
        out.println(index + " clicked!");
        Game.Move move = currentGame.getAvailableMoves(turn).stream().filter(targetMove ->
                targetMove.coords().isAt(index)).findFirst().orElse(null);
        assert move != null;
        out.println(move.dirs());
        currentGame.applyMove(move, turn);
        turn = !turn;
        refresh();
    }

    public synchronized void refresh() {
        var panel = new JPanel();
        panel.setLayout(new GridLayout(8, 8));

        ArrayList<Game.Move> available = currentGame.getAvailableMoves(turn);

        if(available.isEmpty() && !gameOver) {
            turn = !turn;
            currentGame.turn = turn;
            gameOver = true;
            refresh();
            return;
        }

        for (int i = 0; i < currentGame.board.size(); i++) {
            CaseRenderer.Types type = CaseRenderer.Types.of(currentGame.board.get(i));
            int finalI = i;
            if(available.stream().anyMatch(move -> move.coords().isAt(finalI)))
                type = CaseRenderer.Types.AVAILABLE;

            panel.add(new CaseRenderer(i, type, this));
        }

        removeAll();
        add(panel);
        add(new JLabel(currentGame.status()));

        repaint();
        revalidate();
    }

}