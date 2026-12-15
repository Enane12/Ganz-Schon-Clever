package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.WebSocketHandler;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ChatFromServer;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;

public class ChatFromClientHandler implements MessageHandler {

    private final ObjectMapper objectMapper;

    BroadcastUtil broadcastUtil;

    // lobbyName -> lobby
    private final HashMap<String, Lobby> lobbies;

    public ChatFromClientHandler(HashMap<String, Lobby> lobbies) {
        this.objectMapper = new ObjectMapper();
        broadcastUtil = new BroadcastUtil(objectMapper);

        this.lobbies = lobbies;
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
            String json = message.getPayload();
            Message data = objectMapper.readValue(json, Message.class);

            String username = data.getUsername();
            String lobbyName = data.getLobbyName();
            String chatContent = data.getChatContent();

            Lobby lobby = lobbies.get(lobbyName);

            ArrayList<WebSocketSession> sessions = new ArrayList<>(lobby.getPlayersInLobbyAsWebSocketSession());

           /* for (WebSocketSession sess: lobby.getPlayersInLobbyAsWebSocketSession()) {
                if(sess != session) {
                    sessions.add(sess);
                }
            }*/

            broadcastUtil.broadcast(sessions, new ChatFromServer(username, chatContent));
    }
}
