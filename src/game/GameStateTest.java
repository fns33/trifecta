
package game;

import board.Board;
import board.Position;
import pieces.Color;
import pieces.Piece;

// import by jcb315
import pieces.King;
import pieces.Queen;

public class GameStateTest {

    public static void main(String[] args) {

        GameState game = new GameState();

        // TEST 1: Initial board
        System.out.println("TEST 1: Initial board");

        int count = 0;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (game.getBoard().getPiece(
                    new Position(r, c)) != null) {
                    count++;
                }
            }
        }

        check(count == 32, "Board contains 32 pieces");
        check(game.getCurrentTurn() == Color.WHITE,
              "White starts first");

        // TEST 2: Normal movement
        System.out.println("\nTEST 2: Normal movement");

        Position from = new Position(6, 4);
        Position to = new Position(4, 4);

        check(game.executeMove(from, to),
              "White pawn moves two squares");

        check(game.getBoard().getPiece(from) == null,
              "Original square is empty");

        check(game.getBoard().getPiece(to) != null,
              "Destination contains pawn");

        check(game.getCurrentTurn() == Color.BLACK,
              "Turn switches to Black");

        // TEST 3: Prevent wrong player movement
        System.out.println("\nTEST 3: Turn validation");

        check(!game.executeMove(
            new Position(6, 3),
            new Position(5, 3)),
            "White cannot move twice");

        // TEST 4: Undo
        System.out.println("\nTEST 4: Undo");

        check(game.undoLastMove() != null,
              "Undo returns a MoveRecord");

        check(game.getBoard().getPiece(from) != null,
              "Pawn restored to original square");

        check(game.getBoard().getPiece(to) == null,
              "Destination is empty");

        check(game.getCurrentTurn() == Color.WHITE,
              "Turn restored to White");

        System.out.println("\nAll basic tests completed!");

        
        // TEST 5: Capturing an opponent's piece
        System.out.println("\nTEST 5: Capturing");

        // Reset the game for a predictable starting position
        game.resetGame();

        // White pawn moves forward
        check(game.executeMove(
            new Position(6, 4),
            new Position(4, 4)),
            "White pawn moves");

        // Black pawn moves forward
        check(game.executeMove(
            new Position(1, 3),
            new Position(3, 3)),
            "Black pawn moves");

        // White pawn captures Black pawn
        check(game.executeMove(
            new Position(4, 4),
            new Position(3, 3)),
            "White captures Black pawn");

        check(game.getBoard().getPiece(
            new Position(3, 3)).getColor() == Color.WHITE,
            "White pawn occupies captured square");

        check(game.getCapturedPieces().size() == 1,
            "Captured piece recorded");

        check(game.getMoveHistory().size() == 3,
            "Three moves recorded");

        // TEST 6: Undo capture
        System.out.println("\nTEST 6: Undo capture");

        game.undoLastMove();

        check(game.getCapturedPieces().isEmpty(),
            "Captured pieces list restored");

        check(game.getBoard().getPiece(
            new Position(3, 3)).getColor() == Color.BLACK,
            "Black pawn restored");

        check(game.getBoard().getPiece(
            new Position(4, 4)).getColor() == Color.WHITE,
            "White pawn returned to original square");

            
        // TEST 7: King cannot be captured
        // Update by jcb315 to reflect new Phase 3 rule set where King cannot be captured
        System.out.println("\nTEST 7: King cannot be capture");

        // TEST 8: Confirm initial board is not checkmate
        System.out.println("\nTest 8: Initial board is not checkmate");

        check(
            !ChessRules.isCheckmate(
                game.getBoard(),
                Color.WHITE),
            "White not checkmated"
        );

        check(
            !ChessRules.isCheckmate(
                game.getBoard(),
                Color.BLACK),
            "Black not checkmated"
        );

        // Test 9: Create a known checkmate position and verify detection
        System.out.println("\nTest 9: Checkmate detection");

        game.resetGame();

        Board board = game.getBoard();

        // Clear the board
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.setPiece(
                    null,
                    new Position(r, c)
                );
            }
        }

        // Create a simple checkmate
        King blackKing = 
        new King(
            Color.BLACK,
            new Position(0, 0)
        );

        King whiteKing = 
        new King(
            Color.WHITE,
            new Position(2, 1)
        );

        Queen whiteQueen = 
        new Queen(
            Color.WHITE,
            new Position(1, 2)
        );

        //Place pieces on the board
        board.setPiece(
            blackKing,
            new Position(0, 0)
        );

        board.setPiece(
            whiteKing,
            new Position(2, 2)
        );

        board.setPiece(
            whiteQueen,
            new Position(1,1)
        );

        // Test Black King is in check
        check(
            ChessRules.isInCheck(
                board,
                Color.BLACK),
            "Black King is in check"
        );

        //Test Black King is checkmated
        check(
            ChessRules.isCheckmate(
                board,
                Color.BLACK),
            "Black is checkmated"
        );
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            System.out.println("[PASS] " + description);
        } else {
            System.out.println("[FAIL] " + description);
        }
    }
}
