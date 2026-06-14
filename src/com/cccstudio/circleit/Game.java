package com.cccstudio.circleit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static java.lang.System.out;

public class Game {

    public static final boolean AI_ENABLED = false;

    public ArrayList<Case> board = new ArrayList<>();
    public final ArrayList<Move> moveHistory = new ArrayList<>();
    public boolean turn = true;

    public Game() {
        for (int i = 0; i < 64; i++) {
            board.add(switch (i) {
                case 27, 36 -> Case.BLUE;
                case 28, 35 -> Case.RED;

                default -> Case.EMPTY;
            });
        }
    }

    public Case getPieceAt(Coords coords) {
        out.println(coords);
        return board.get(coords.y * 8 + coords.x);
    }

    public void setPieceAt(Coords coords, boolean player) {
        board.set(coords.y * 8 + coords.x, player ? Case.BLUE : Case.RED);
    }

    public ArrayList<Move> getAvailableMoves(boolean player) {
        ArrayList<Move> moves = new ArrayList<>();

        for(int i = 0; i < 64; i++) {
            Case content = board.get(i);
            if(!content.isEmpty()) continue;
            int finalI = i;

            Coords.loopDirections(dir -> {
                int captured = 0;

                Coords targetCoords = new Coords(finalI);
                for(int j = 0; j < 7; j++) {
                    targetCoords = targetCoords.combine(dir);
                    if(targetCoords == null) break;

                    Case target = getPieceAt(targetCoords);

                    if(target.isEmpty()) break;
                    if(target.isEnemy(player)) captured++;
                    else if(captured != 0) {
                        moves.add(new Move(new Coords(finalI), dir, captured));
                    }
                }
            });
        }

        return moves;
    }

    private void applyAIMove() {
        applyMove(AI.computeBestMove(this, 5).move());
    }

    public void applyMove(Move move) {
        applyMove(move, turn);
    }

    public void applyMove(Move move, boolean player) {
        Coords coords = move.coords;
        setPieceAt(coords, player);

        for(int i = 0; i < move.captured; i++) {
            coords = coords.combine(coords);
            assert coords != null;

            setPieceAt(coords, player);
        }

        moveHistory.add(move);
        turn = !turn;

        if(AI_ENABLED && !turn) applyAIMove();
    }

    public Game testMove(Move move, boolean player) {
        Game testGame = new Game();
        testGame.board = board;
        testGame.applyMove(move, player);
        return testGame;
    }

    public enum Case {
        EMPTY,
        BLUE,
        RED;

        public boolean isEmpty() {
            return this == EMPTY;
        }

        public boolean isEnemy(boolean player) {
            return player ? this == RED : this == BLUE;
        }
    }

    public record Coords(int x, int y) {

        private static final List<Coords> DIRECTIONS = Stream.of(
                -9, -8, -7,
                -1, 1,
                7, 8, 9
        ).map(Coords::new).toList();

        public Coords(int pos) {
            this(pos % 8, pos / 8);
        }

        public Coords combine(Coords other) {
            int newX = this.x + other.x, newY =  this.y + other.y;
            if(newX < 0 || newX >= 8 || newY < 0 || newY >= 8) return null;
            return new Coords(newX, newY);
        }

        public static void loopDirections(Consumer<Coords> action) {
            for(Coords coords : DIRECTIONS) {
                action.accept(coords);
            }
        }

        public boolean isAt(int index) {
            return index == this.x + 8 * this.y;
        }

    }

    public record Move(Coords coords, Coords direction, int captured) {
    }

}