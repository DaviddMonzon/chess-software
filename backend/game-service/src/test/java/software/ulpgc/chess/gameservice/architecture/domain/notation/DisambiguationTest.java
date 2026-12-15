package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class DisambiguationTest {
    @Test
    void pieceWithoutRivalsNeedsNothing() {
        assertEquals("", new Disambiguation(Position.initial(), Move.of("g1", "f3")).text());
    }

    @Test
    void rivalsOnTheSameRankAreDistinguishedByFile() {
        Position position = whiteToMove(Map.of(Square.at("b1"), WhiteKnight, Square.at("f1"), WhiteKnight));
        assertEquals("b", new Disambiguation(position, Move.of("b1", "d2")).text());
    }

    @Test
    void rivalsOnTheSameFileAreDistinguishedByRank() {
        Position position = whiteToMove(Map.of(Square.at("a1"), WhiteRook, Square.at("a5"), WhiteRook));
        assertEquals("1", new Disambiguation(position, Move.of("a1", "a3")).text());
    }

    @Test
    void rivalsOnTheSameFileAndRankAreDistinguishedBySquare() {
        Position position = whiteToMove(Map.of(Square.at("a1"), WhiteQueen, Square.at("a3"), WhiteQueen, Square.at("c1"), WhiteQueen));
        assertEquals("a1", new Disambiguation(position, Move.of("a1", "b2")).text());
    }

    @Test
    void rivalThatCannotReachTheSquareIsIgnored() {
        Position position = whiteToMove(Map.of(Square.at("a1"), WhiteRook, Square.at("h8"), WhiteRook));
        assertEquals("", new Disambiguation(position, Move.of("a1", "a3")).text());
    }

    @Test
    void pawnsNeedNoDisambiguation() {
        Position position = whiteToMove(Map.of(Square.at("c4"), WhitePawn, Square.at("e4"), WhitePawn, Square.at("d5"), BlackPawn));
        assertEquals("", new Disambiguation(position, Move.of("e4", "d5")).text());
    }

    @Test
    void pinnedRivalIsIgnored() {
        Position position = new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("d2"), WhiteKnight, Square.at("g1"), WhiteKnight,
                Square.at("b4"), BlackBishop, Square.at("h8"), BlackKing)), new State(White, Set.of()));
        assertEquals("", new Disambiguation(position, Move.of("g1", "f3")).text());
    }

    private static Position whiteToMove(Map<Square, Piece> pieces) {
        Map<Square, Piece> kings = Map.of(Square.at("h1"), WhiteKing, Square.at("h6"), BlackKing);
        return new Position(new Board(Stream.concat(kings.entrySet().stream(), pieces.entrySet().stream())
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue))), new State(White, Set.of()));
    }
}
