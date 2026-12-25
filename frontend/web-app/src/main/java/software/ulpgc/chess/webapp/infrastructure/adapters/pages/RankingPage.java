package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Ranking;

import java.util.List;
import java.util.stream.IntStream;

public record RankingPage(List<RankingRow> rows, int position, PlayerPanel me) {
    public static RankingPage of(Ranking ranking, PlayerPanel me) {
        List<RankingRow> rows = IntStream.range(0, ranking.players().size()).mapToObj(index -> RankingRow.of(ranking.players().get(index), index + 1, me.nickname())).toList();
        return new RankingPage(rows, ranking.positionOf(me.nickname()).orElse(0), me);
    }

    public boolean newcomer() {
        return me.gamesPlayed() == 0;
    }

    public int total() {
        return rows.size();
    }
}
