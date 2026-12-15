package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests.PickDice;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GameStateUpdateMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PickDieHandler implements MessageHandler {
    private final ObjectMapper objectMapper;
    private final Map<String, Lobby> lobbies;
    private final BroadcastUtil broadcastUtil;

    public PickDieHandler(Map<String, Lobby> lobbies) {
        this.objectMapper = new ObjectMapper();
        this.lobbies = lobbies;
        this.broadcastUtil = new BroadcastUtil(objectMapper);
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        PickDice data = objectMapper.readValue(message.getPayload(), PickDice.class);
        Lobby lobby = lobbies.get(data.getLobbyName());
        GameService gameService = lobby.getGameService();

        Die pickedDie = Die.fromDTO(data.getDie());
        gameService.pickDie(pickedDie, data.getField(), data.getPosition());

        // Convert all dice to DTOs for the update message
        ArrayList<DieDTO> diceDTOs = gameService.getAllDice().stream()
                .map(Die::toDTO)
                .collect(Collectors.toCollection(ArrayList::new));

        // Get current player's username
        String currentPlayer = gameService.getCurrPlayer().getUsername();

        // Get all players' score cards as JSON strings
        Map<String, String> scoreCards = new HashMap<>();
        for (Player player : gameService.getPlayers()) {
            scoreCards.put(player.getUsername(), player.getScoreCard().toJson());
        }

        // Create and broadcast the game state update
        GameStateUpdateMessage updateMessage = new GameStateUpdateMessage(
                diceDTOs,
                currentPlayer,
                gameService.getRound(),
                scoreCards
        );

        // Broadcast the update to all players in the lobby
        broadcastUtil.broadcast(
                lobby.getPlayersInLobbyAsWebSocketSession(),
                updateMessage
        );
    }
}