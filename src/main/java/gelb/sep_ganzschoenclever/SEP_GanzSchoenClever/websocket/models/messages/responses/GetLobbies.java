package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetLobbies extends Message {
    private final String type = "lobbyList";
    private List<LobbyInfo> lobbies;

    public GetLobbies(Map<String, Lobby> hashed_lobbies) {
        this.lobbies = new ArrayList<>();
        for (Lobby lobby : hashed_lobbies.values()) {
            // Transform the Lobby into a LobbyInfo DTO
            LobbyInfo info = new LobbyInfo(lobby.getName(), lobby.getPlayersInLobbyAsUsername(), lobby.getNumOfPlayersAllowed());
            this.lobbies.add(info);
        }
    }

    public String getType() {
        return type;
    }

    public List<LobbyInfo> getLobbies() {
        return this.lobbies;
    }

    // Inner DTO class
    private static class LobbyInfo {
        private String name;
        private List<String> players;
        private int numOfPlayersAllowed;

        public LobbyInfo(String name, List<String> players, int numOfPlayersAllowed) {
            this.name = name;
            this.players = players;
            this.numOfPlayersAllowed = numOfPlayersAllowed;
        }

        public String getName() { return name; }
        public List<String> getPlayers() { return players; }
        public int getNumOfPlayersAllowed() { return numOfPlayersAllowed; }
    }
}
