package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

public class PgnScoresheetSerializer {
    public String serialize(Scoresheet scoresheet) {
        return new PgnTagPairSection(scoresheet).text() + "\n\n" + new PgnMovetextSection(scoresheet).text() + "\n";
    }
}
