package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class Lobby {
    private String name;

    // browserGeneratedId -> username
    private Map<String, Player> playersInLobby;

    private int numOfPlayersAllowed;
    private GameService gameService;

    // Constructor
    public Lobby(String name, int numOfPlayersAllowed) {
        this.name = name;
        this.gameService = gameService;
        this.playersInLobby = new ConcurrentHashMap<>(); // Initialize here
        this.numOfPlayersAllowed = numOfPlayersAllowed;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, Player> getPlayersInLobby() { return playersInLobby; }

    public ArrayList<WebSocketSession> getPlayersInLobbyAsWebSocketSession() {
        return playersInLobby.values().stream().map(p -> p.getSessionInfo().getWebSocketSession()).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<String> getPlayersInLobbyAsUsername() {
        return playersInLobby.values().stream().map(Player::getUsername).collect(Collectors.toCollection(ArrayList::new));
    }
    public void addPlayer(String browserGeneratedSessionId, Player player) {
        playersInLobby.put(browserGeneratedSessionId, player);
    }
    public void removePlayer(String browserGeneratedSessionId) {
        playersInLobby.remove(browserGeneratedSessionId);
    }

    public int getNumOfPlayersAllowed() { return numOfPlayersAllowed; }

    public void setGameService(GameService gameService) {
        this.gameService = gameService;
    }
    public GameService getGameService() {
        return gameService;
    }
}
