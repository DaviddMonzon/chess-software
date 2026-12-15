package software.ulpgc.chess.gameservice.architecture.model.notation;

public record AlgebraicMove(String value) {
    public AlgebraicMove {
        if (value.isBlank()) throw new IllegalArgumentException("Empty algebraic move");
    }
}
