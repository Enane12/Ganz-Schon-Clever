package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;
import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GameStateUpdateMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests.RollDice;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RollDiceHandler implements MessageHandler{
    private final ObjectMapper objectMapper;
    private final Map<String, Lobby> lobbies;
    private final BroadcastUtil broadcastUtil;

    public RollDiceHandler(Map<String, Lobby> lobbies) {
        this.objectMapper = new ObjectMapper();
        this.lobbies = lobbies;
        this.broadcastUtil = new BroadcastUtil(objectMapper);
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        RollDice data = objectMapper.readValue(message.getPayload(), RollDice.class);
        Lobby lobby = lobbies.get(data.getLobbyName());
        GameService gameService = lobby.getGameService();


        gameService.rollDice();

        // Broadcast updated game state
        broadcastGameState(lobby);
    }

    private void broadcastGameState(Lobby lobby) throws Exception {
        GameService gameService = lobby.getGameService();
        List<DieDTO> diceState = gameService.getAllDice().stream()
                .map(Die::toDTO)
                .collect(Collectors.toList());

        Map<String, String> scoreCards = new HashMap<>();
        for (Player player : lobby.getPlayersInLobby().values()) {
            scoreCards.put(player.getUsername(), player.getScoreCard().toJson());
        }

        GameStateUpdateMessage updateMessage = new GameStateUpdateMessage(
                (ArrayList<DieDTO>) diceState,
                gameService.getCurrPlayer().getUsername(),
                gameService.getRound(),
                scoreCards
        );

        broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), updateMessage);
    }
}
