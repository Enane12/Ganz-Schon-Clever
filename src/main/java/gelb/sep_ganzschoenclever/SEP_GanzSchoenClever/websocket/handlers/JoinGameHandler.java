package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GameStateUpdateMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.JoinGameAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JoinGameHandler implements MessageHandler {

    private final ObjectMapper objectMapper;

    // browserGeneratedSessionId -> Player
    private final Map<String, Player> players;

    private final Map<String, Lobby> lobbies;

    BroadcastUtil broadcastUtil;
    private GameService gameService;


    // TODO - in this handler, we should also generate the Scoreboard of corresponding players

    public JoinGameHandler(Map<String, Player> players, Map<String, Lobby> lobbies) {
        this.objectMapper = new ObjectMapper();
        this.players = players;
        this.lobbies = lobbies;

        broadcastUtil = new BroadcastUtil(new ObjectMapper());
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        String json = message.getPayload();
        Message data = objectMapper.readValue(json, Message.class);

        String lobbyName = data.getLobbyName();
        String username = data.getUsername();
        String browserGeneratedSessionId = data.getBrowserGeneratedSessionId();


        Lobby lobby = lobbies.get(lobbyName);
        lobby.addPlayer(browserGeneratedSessionId, players.get(browserGeneratedSessionId));
        GameService gameService = new GameService(new ArrayList<>(lobby.getPlayersInLobby().values()));
        lobby.setGameService(gameService);
        System.out.println("Players in Game: " + lobby.getGameService().getPlayers());
        Player activePlayer = gameService.getCurrPlayer();
        System.out.println("Active Player: " + activePlayer);


        GameStateUpdateMessage gameStateUpdate = new GameStateUpdateMessage(
                new ArrayList<>(),
                activePlayer.getUsername(),
                1, // Assuming round 1
                new HashMap<>()
        );

        broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), gameStateUpdate);
    }

}
