package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GetLobbies;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;

public class GetLobbiesHandler implements MessageHandler{

    private final HashMap<String, Lobby> lobbies;

    private final ObjectMapper objectMapper;

    public GetLobbiesHandler(HashMap<String, Lobby> lobbies) {
        this.lobbies = lobbies;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                new GetLobbies(lobbies)
        )));
    }
}
