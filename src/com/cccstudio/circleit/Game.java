package com.cccstudio.circleit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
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

    public String status() {
        if(board.stream().anyMatch(Case::isEmpty)) {
            return String.format("%s's turn", turn ? "blue" : "red");
        } else {
            int score = (int) AI.evalPosition(board, true);
            if(score == 0) return ("Tie!");
            return (score > 0 ? "Blue" : "Red") + " wins!";
        }
    }

    public Case getPieceAt(Coords coords) {
        return board.get(coords.y * 8 + coords.x);
    }

    public void setPieceAt(Coords coords, boolean player) {
        board.set(coords.y * 8 + coords.x, player ? Case.BLUE : Case.RED);
    }

    public ArrayList<Move> getAvailableMoves(boolean player) {
        return getAvailableMoves(player, -1);
    }

    public ArrayList<Move> getAvailableMoves(boolean player, int debugCase) {
        ArrayList<Move> moves = new ArrayList<>();

        for(int i = 0; i < 64; i++) {
            Case content = board.get(i);
            if(!content.isEmpty()) continue;
            boolean debug = debugCase == i;
            Coords initialCoords = new Coords(i);

            HashMap<Coords, Integer> legalDirs = new HashMap<>();
            Coords.loopDirections(dir -> {
                int captured = 0;

                Coords targetCoords = initialCoords;
                for(int j = 0; j < 7; j++) {
                    targetCoords = targetCoords.combine(dir);
                    if(targetCoords == null) {
                        if(debug) out.printf("Direction %s for the case at %s has been rejected because it reaches the edge.%n", dir, initialCoords);
                        break;
                    }

                    Case target = getPieceAt(targetCoords);

                    if(target.isEmpty()) {
                        if(debug) out.printf("Direction %s for the case at %s has been rejected because it reaches an empty case.%n", dir, initialCoords);
                        break;
                    }

                    if(target.isEnemy(player)) {
                        captured++;
                        if(debug) out.printf("Capture count increased because %s is an enemy. %n", targetCoords);
                    }

                    else if(captured != 0) {
                        legalDirs.put(dir, captured);
                        if(debug) out.printf("Direction %s for the case at %s has been accepted.%n", dir, initialCoords);
                    }

                    else break;
                }
            });

            if(!legalDirs.isEmpty()) moves.add(new Move(initialCoords, legalDirs));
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
        setPieceAt(move.coords, player);

        for(HashMap.Entry<Coords, Integer> dir : move.dirs.entrySet()) {
            Coords coords = move.coords;
            for(int i = 0; i < dir.getValue(); i++) {
                out.printf("Previous coords: %s (dir: %s)%n", coords, dir.getKey());
                coords = coords.combine(dir.getKey());
                out.println("Toggled piece at: " + coords);
                assert coords != null;

                setPieceAt(coords, player);
            }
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

        /**
         * These aren't really valid as a position.
         * They will always be combined with valid coords to travel into the board.
         */
        private static final List<Coords> DIRECTIONS = List.of(
                new Coords(-1, -1), new Coords(-1, 0), new Coords(-1, 1),
                new Coords(0, -1), /* No (0, 0) dir */ new Coords(0, 1),
                new Coords(1, -1), new Coords(1, 0), new Coords(1, 1)
        );

        public Coords(int pos) {
            this(pos % 8, pos / 8);
        }

        public Coords combine(Coords other) {
            int newX = this.x + other.x, newY =  this.y + other.y;
            if(newX < 0 || newX >= 8 || newY < 0 || newY >= 8)
                return null;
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

        @Override
        public String toString() {
            return String.format("(%d; %d)", this.x + 1, this.y + 1);
        }

    }

    /**
     * @param dirs
     * {@linkplain HashMap.Entry#getKey()} will return the direction.
     * <br/> {@linkplain HashMap.Entry#getValue()} will return how many pieces are captured.
     */
    public record Move(Coords coords, Map<Coords, Integer> dirs) {}

}