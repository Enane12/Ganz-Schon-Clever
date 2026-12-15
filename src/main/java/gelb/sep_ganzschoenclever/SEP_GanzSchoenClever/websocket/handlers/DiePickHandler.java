package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.DicePickAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ErrorMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.List;

public class DiePickHandler implements MessageHandler {
    private final HashMap<String, Lobby> lobbies;
    private final BroadcastUtil broadcastUtil;
    private final ObjectMapper objectMapper;

    private List<DieDTO> remainingDice;  // All six dice
    private List<DieDTO> silverTray;  // Dice on the silver tray, player can not roll it
    private List<DieDTO> selectedDice;  // Dice chosen by the player


    public DiePickHandler(HashMap<String, Lobby> lobbies, BroadcastUtil broadcastUtil) {
        this.lobbies = lobbies;
        this.broadcastUtil = broadcastUtil;
        this.objectMapper = new ObjectMapper();
    }


    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        // Parse incoming message
        Message incomingMessage = objectMapper.readValue(message.getPayload(), Message.class);

        String lobbyName = incomingMessage.getLobbyName();
        Lobby lobby = lobbies.get(lobbyName);

        if (lobby == null) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ErrorMessage("Lobby not found"))));
            return;
        }

        Player player = lobby.getPlayersInLobby().get(incomingMessage.getBrowserGeneratedSessionId());
        if (player == null) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ErrorMessage("Player not found in the lobby"))));
            return;
        }
        System.out.println("Incoming message: " + message.getPayload());

        // Broadcast the picked dice to all players in the lobby
        DicePickAck responseMessage = new DicePickAck();
        responseMessage.setType("DICE_PICKED");
        responseMessage.setUsername(player.getUsername());
        responseMessage.setDie(incomingMessage.getDie());

        broadcastUtil.broadcast(
                lobby.getPlayersInLobbyAsWebSocketSession(),
                responseMessage
        );
    }
}