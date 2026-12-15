package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests.EndTurn;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests.GameOver;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GameStateUpdateMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EndTurnHandler implements MessageHandler {
    private final HashMap<String, Lobby> lobbies;
    private final BroadcastUtil broadcastUtil;
    private final ObjectMapper objectMapper;

    public EndTurnHandler(HashMap<String, Lobby> lobbies, BroadcastUtil broadcastUtil) {
        this.lobbies = lobbies;
        this.broadcastUtil = broadcastUtil;
        this.objectMapper = new ObjectMapper();
    }
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        EndTurn data = objectMapper.readValue(message.getPayload(), EndTurn.class);
        Lobby lobby = lobbies.get(data.getLobbyName());
        GameService gameService = lobby.getGameService();

        Player currentPlayer = gameService.getCurrPlayer();

        if (currentPlayer.getUsername().equals(data.getUsername())) {
            // End the current player's turn
            gameService.endTurn();
            boolean wasLastPlayerInRound = gameService.shouldEndRound();
            if ( wasLastPlayerInRound){
                gameService.incrementRoundForAllPlayers();
            }
            boolean isEnd = gameService.isGameOver();

            // Send acknowledgment to the player
            Map<String, Object> ackResponse = new HashMap<>();
            ackResponse.put("type", "EndTurnAck");
            ackResponse.put("success", true);
            ackResponse.put("newRound", wasLastPlayerInRound);
            ackResponse.put("currentRound", gameService.getRound());
            ackResponse.put("isEnd", isEnd);

            if ( isEnd) {
                GameOver gameOver = new GameOver();
                Map<String, Integer> finalScores = new HashMap<>();
                for (Player player : gameService.getPlayers()) {
                    int playerScore = player.getScoreCard().getTotalScore();
                    finalScores.put(player.getUsername(), playerScore);
                }
                gameOver.setFinalScores(finalScores);
                ackResponse.put("finalScores", gameOver.getFinalScores());
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(ackResponse)));
                broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), gameOver);
            } else {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(ackResponse)));
            }

            // Broadcast updated game state to all players
            broadcastGameState(lobby);
        }
    }

    private void broadcastGameState(Lobby lobby) throws Exception {
        GameService gameService = lobby.getGameService();
        List<DieDTO> diceState = gameService.getAllDice().stream()
                .map(Die::toDTO)
                .collect(Collectors.toList());

        Map<String, String> scoreCards = new HashMap<>();
        for (Player player :gameService.getPlayers()) {
            scoreCards.put(player.getUsername(), player.getScoreCard().toJson());
        }
        for (Player player : lobby.getPlayersInLobby().values()) {
            System.out.println("📊 Player: " + player.getUsername() + " ScoreCard: " + player.getScoreCard().toJson());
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
