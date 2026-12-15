package software.ulpgc.chess.userservice.architecture.usecases;

import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;

import java.util.ArrayList;
import java.util.List;

public class FakePlayerGateway implements PlayerGateway {
    private final List<String> created = new ArrayList<>();

    @Override
    public void create(String nickname, String skillLevel) {
        created.add(nickname + " " + skillLevel);
    }

    public List<String> created() {
        return created;
    }
}
