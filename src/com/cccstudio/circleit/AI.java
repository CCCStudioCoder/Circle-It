package com.cccstudio.circleit;

import java.util.ArrayList;
import java.util.List;

import static java.lang.System.out;

public final class AI {

    private AI() {}

    public static Evaluation computeBestMove(Game game, int depth) {
        double bestScore = Integer.MIN_VALUE;
        Game.Move bestMove = null;

        for(Game.Move move : game.getAvailableMoves(game.turn)) {
            Game gameIf = game.testMove(move, game.turn);
            Evaluation eval = depth != 0 ?
                    computeBestMove(gameIf, depth - 1) :
                    new Evaluation(move, evalPosition(gameIf.board, !gameIf.turn));

            if(eval.quality > bestScore) {
                out.println("New best move chosen."); //FIXME seems that no one is greater that NEGATIVE_INFINITY
                bestScore = eval.quality;
                bestMove = move;
            }
        }
        return new Evaluation(bestMove, bestScore);
    }

    public static double evalPosition(ArrayList<Game.Case> board, boolean turn) {
        double eval = 0;

        int objectiveEval = 0;
        int occupiedCases = 64;

        for(int i = 0; i < board.size(); i++) {
            double basicMod = switch (board.get(i)) {
                case EMPTY -> {
                    occupiedCases--;
                    yield 0;
                }
                case BLUE -> 1;
                case RED -> -1;
            };

            basicMod *= turn ? 1 : -1;

            objectiveEval += (int) basicMod;

            if(i < 8 || i > 55 || i % 8 == 0 || i % 8 == 7) basicMod *= 1.5;
            if(List.of(0, 7, 56, 63).contains(i)) basicMod *= 2;

            eval += basicMod;
        }

        if(occupiedCases == 64) return objectiveEval;

        return eval;
    }

    public record Evaluation(Game.Move move, double quality) {}

 }