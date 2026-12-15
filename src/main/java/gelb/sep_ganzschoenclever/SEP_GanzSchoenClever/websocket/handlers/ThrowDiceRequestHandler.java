package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ThrowDiceAck;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThrowDiceRequestHandler implements MessageHandler {

    private final ObjectMapper objectMapper;

    // lobbyName -> lobby
    private final HashMap<String, Lobby> lobbies;

    private final ArrayList<DieDTO> dice;

    private final Map<String, Player> players;

    BroadcastUtil broadcastUtil;

    /* TODO - in this handler we should also access the Scoreboard of the player in order to allow or deny the player from accessing the dice
     * depending on the game rules (like whether he has fields that are already been filled and cannot be further filled with the current dice values
     */

    public ThrowDiceRequestHandler(HashMap<String, Lobby> lobbies, ArrayList<DieDTO> dice, Map<String, Player> players) {
        this.objectMapper = new ObjectMapper();
        this.lobbies = lobbies;
        this.dice = dice;
        this.players = players;

        broadcastUtil = new BroadcastUtil(objectMapper);
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {

        String json = message.getPayload();
        Message data = objectMapper.readValue(json, Message.class);

        String lobbyName = data.getLobbyName();

        Lobby lobby = lobbies.get(lobbyName);

        List<DieDTO> diceDTOs = data.getDice();
        List<Die> receivedDices = new ArrayList<>();

        for (DieDTO dto: diceDTOs) {
            Die dice = Die.valueOf(dto.getColor()); // Convert color string to Dice enum
            dice.setPicked(dto.isPicked()); // Set additional properties
            dice.rollDie(); // Simulate a die roll
            receivedDices.add(dice);
        }

        // Broadcast updated dice
        ArrayList<DieDTO> updatedDiceDTOs = new ArrayList<>();
        for(Die dice: receivedDices) {
            updatedDiceDTOs.add(dice.toDTO());
        }

        broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), new ThrowDiceAck(updatedDiceDTOs));
    }
}
