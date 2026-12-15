package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests.RestartGame;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GameStateUpdateMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.RestartGameAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RestartGameHandler implements MessageHandler {
    private final HashMap<String, Lobby> lobbies;
    private final BroadcastUtil broadcastUtil;
    private final ObjectMapper objectMapper;

    public RestartGameHandler(HashMap<String, Lobby> lobbies, BroadcastUtil broadcastUtil) {
        this.lobbies = lobbies;
        this.broadcastUtil = broadcastUtil;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        // Parse the restart game message
        RestartGame data = objectMapper.readValue(message.getPayload(), RestartGame.class);

        // Find the lobby
        Lobby lobby = lobbies.get(data.getLobbyName());

        // Get the game service for this lobby
        GameService gameService = lobby.getGameService();

        // Restart the game
        gameService.restartGame();

        List<DieDTO> initialDice = gameService.getAllDice().stream()
                .map(Die::toDTO)
                .collect(Collectors.toList());        RestartGameAck restartGameAck = new RestartGameAck(
                true,
                gameService.getCurrPlayer().getUsername(),
                1,
                (ArrayList<DieDTO>)initialDice
        );
        broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), restartGameAck);

        // Broadcast the new game state to all players in the lobby
        broadcastGameState(lobby);
    }

    private void broadcastGameState(Lobby lobby) throws Exception {
        GameService gameService = lobby.getGameService();

        // Convert dice to DTO
        List<DieDTO> diceState = gameService.getAllDice().stream()
                .map(Die::toDTO)
                .collect(Collectors.toList());

        // Prepare score cards for all players
        Map<String, String> scoreCards = new HashMap<>();
        for (Player player : gameService.getPlayers()) {
            scoreCards.put(player.getUsername(), player.getScoreCard().toJson());
        }

        // Create game state update message
        GameStateUpdateMessage updateMessage = new GameStateUpdateMessage(
                (ArrayList<DieDTO>) diceState,
                gameService.getCurrPlayer().getUsername(),
                gameService.getRound(),
                scoreCards
        );

        // Broadcast the game state to all players in the lobby
        broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), updateMessage);
    }
}
