package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.MatchResult;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.List;
import java.util.Optional;

public record FakeMatchGateway(FakeBackend backend) implements MatchGateway {
    @Override
    public String create(String token) {
        String id = "a10c3e" + backend.matches.size();
        backend.matches.add(new Match(id, "game-" + id, backend.sessions.get(token), Optional.empty(), FakeBackend.CREATED, Optional.empty()));
        backend.games.put("game-" + id, FakeBackend.initialGame(List.of()));
        return id;
    }

    @Override
    public List<Match> waiting() {
        return backend.matches.stream().filter(Match::isWaiting).toList();
    }

    @Override
    public Optional<Match> byId(String id) {
        return backend.matches.stream().filter(match -> match.id().equals(id)).findFirst();
    }

    @Override
    public void join(String token, String id) {
        Match match = byId(id).orElseThrow(() -> new RefusedException(Refusal.MATCH_NOT_FOUND, "Match not found: " + id));
        if (!match.isWaiting()) throw new RefusedException(Refusal.MATCH_FULL, "Match already has an opponent");
        replace(match, new Match(id, match.gameId(), match.white(), Optional.of(backend.sessions.get(token)), match.createdAt(), Optional.empty()));
    }

    @Override
    public void move(String token, String id, Move move) {
        if (!move.to().equals("e4")) throw new RefusedException(Refusal.ILLEGAL_MOVE, "Illegal move");
        backend.calls.add("move " + move.from() + move.to());
    }

    @Override
    public void resign(String token, String id) {
        Match match = byId(id).orElseThrow();
        replace(match, new Match(id, match.gameId(), match.white(), match.black(), match.createdAt(), Optional.of(MatchResult.Aborted)));
    }

    @Override
    public List<Match> historyOf(String nickname) {
        return backend.matches.stream().filter(match -> match.colorOf(nickname).isPresent()).toList();
    }

    @Override
    public String scoresheetOf(String id) {
        return "[Event \"Casual game\"]\n\n1. e4 *\n";
    }

    private void replace(Match match, Match replacement) {
        backend.matches.set(backend.matches.indexOf(match), replacement);
    }
}
