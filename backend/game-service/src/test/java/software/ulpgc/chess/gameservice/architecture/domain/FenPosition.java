package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.File;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Rank;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.Map.entry;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class FenPosition {
    private static final Map<Character, Piece> PIECES = Map.ofEntries(
            entry('P', WhitePawn), entry('R', WhiteRook), entry('N', WhiteKnight), entry('B', WhiteBishop), entry('Q', WhiteQueen), entry('K', WhiteKing),
            entry('p', BlackPawn), entry('r', BlackRook), entry('n', BlackKnight), entry('b', BlackBishop), entry('q', BlackQueen), entry('k', BlackKing));
    private static final Map<Character, CastlingRight> CASTLING_RIGHTS = Map.of(
            'K', CastlingRight.WhiteKingside, 'Q', CastlingRight.WhiteQueenside, 'k', CastlingRight.BlackKingside, 'q', CastlingRight.BlackQueenside);
    private final String[] fields;

    public FenPosition(String fen) {
        this.fields = fen.split(" ");
    }

    public Position position() {
        return new Position(board(), new State(turn(), castlingRights(), enPassantTarget()));
    }

    private Board board() {
        String[] ranks = fields[0].split("/");
        return new Board(IntStream.range(0, 8).boxed()
                .flatMap(index -> piecesOn(ranks[index], Rank.values()[7 - index]))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue)));
    }

    private static Stream<Map.Entry<Square, Piece>> piecesOn(String row, Rank rank) {
        String squares = row.chars().mapToObj(symbol -> Character.isDigit(symbol) ? ".".repeat(symbol - '0') : Character.toString(symbol)).collect(joining());
        return IntStream.range(0, 8)
                .filter(file -> squares.charAt(file) != '.')
                .mapToObj(file -> entry(new Square(File.values()[file], rank), PIECES.get(squares.charAt(file))));
    }

    private Color turn() {
        return fields[1].equals("w") ? Color.White : Color.Black;
    }

    private Set<CastlingRight> castlingRights() {
        return fields[2].chars().filter(symbol -> symbol != '-').mapToObj(symbol -> CASTLING_RIGHTS.get((char) symbol)).collect(toSet());
    }

    private Optional<Square> enPassantTarget() {
        return Optional.of(fields[3]).filter(square -> !square.equals("-")).map(Square::at);
    }
}
