package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers.*;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.*;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.*;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.*;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services.GameService;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import org.springframework.web.socket.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Component
@Configuration
@EnableWebSocket
public class WebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // browserGeneratedSessionId -> Player
    private final Map<String, Player> players = new ConcurrentHashMap<>();

    // lobbyName -> lobby
    private final HashMap<String, Lobby> lobbies = new HashMap<>();

    private final Map<String, ScheduledFuture<?>> disconnectedPlayers = new ConcurrentHashMap<>();

    private final Map<String, ScheduledFuture<?>> lobbiesToDelete = new ConcurrentHashMap<>();

    BroadcastUtil broadcastUtil = new BroadcastUtil(objectMapper);

    private GameService gameService= new GameService(new ArrayList<>());
    // We'll need a scheduler to handle timeouts
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private final Map<String, MessageHandler> handlers;

    private final ArrayList<DieDTO> dices = new ArrayList<>();

    public WebSocketHandler() {

        handlers = new HashMap<>();

        handlers.put("ConnectionOrReconnectionAttempt", new ConnectionOrReconnectionAttemptHandler(players, disconnectedPlayers));
        handlers.put("getLobbies", new GetLobbiesHandler(lobbies));
        handlers.put("createLobby", new CreateLobbyHandler(players, lobbies, broadcastUtil));
        handlers.put("joinLobby", new JoinLobbyHandler(players, lobbies, lobbiesToDelete));
        handlers.put("joinGame", new JoinGameHandler(players, lobbies));
        handlers.put("throwDiceRequest", new ThrowDiceRequestHandler(lobbies, dices, players));
        handlers.put("ChatFromClient", new ChatFromClientHandler(lobbies));
        handlers.put("dicePickedRequest", new DiePickHandler(lobbies, broadcastUtil));
        handlers.put("RollDice", new RollDiceHandler(lobbies));
        handlers.put("SelectDice", new SelectDieHandler(lobbies));
        handlers.put("PickDice", new PickDieHandler(lobbies));
        handlers.put("EndTurn", new EndTurnHandler(lobbies, broadcastUtil));
        handlers.put("RestartGame", new RestartGameHandler(lobbies, broadcastUtil));
    }


    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String json = message.getPayload();
        Message data = objectMapper.readValue(json, Message.class);
        System.out.println("json: " + json);

        String type = String.valueOf(data.getType());

        MessageHandler handler = handlers.get(data.getType());
        if (handler != null) {
            handler.handle(session, message);
        } else {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ErrorMessage("Unknown message type")
            )));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Player player = players.values().stream()
                .filter(p -> p.getSessionInfo().getWebSocketSession().equals(session))
                .findFirst()
                .orElse(null);

        if (player == null) return;

        String browserGeneratedSessionId = player.getSessionInfo().getBrowserGeneratedSessionIdId();

        if (browserGeneratedSessionId != null) {
            // Remove player from lobbies
            lobbies.values().forEach(lobby -> {
                if(lobby.getPlayersInLobby().containsKey(browserGeneratedSessionId)) {

                    lobby.removePlayer(browserGeneratedSessionId);
                    try {
                        broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), new UpdatePlayersMessage(lobby.getPlayersInLobbyAsUsername()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    // schedule a lobby to be deleted
                    if (lobby.getPlayersInLobby().isEmpty()) {
                        ScheduledFuture<?> future = scheduler.schedule(() -> {
                        lobbiesToDelete.remove(lobby.getName());
                        System.out.println("Lobby: " + lobby.getName() + " has been deleted for being empty for too long.");
                        lobbies.remove(lobby.getName());
                            try {
                                broadcastUtil.broadcast(players.values().stream()
                                        .map(p -> p.getSessionInfo().getWebSocketSession())
                                        .collect(Collectors.toCollection(ArrayList::new)), new GetLobbies(lobbies));
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }, 5, TimeUnit.SECONDS);
                        lobbiesToDelete.put(lobby.getName(), future);
                    }
                }
            });

            // Schedule cleanup after timeout
            if(players.containsKey(browserGeneratedSessionId)) {
                String username = players.get(browserGeneratedSessionId).getUsername();
                ScheduledFuture<?> future = scheduler.schedule(() -> {
                    // Remove username and session after timeout
                    disconnectedPlayers.remove(browserGeneratedSessionId);
                    System.out.println("Player with username: \"" + username + "\" removed due to timeout.");
                    players.remove(browserGeneratedSessionId);
                }, 30, TimeUnit.SECONDS);
                disconnectedPlayers.put(browserGeneratedSessionId, future);
            }
        }

//        for (Lobby lobby: lobbies.values()) {
//            if (lobby.getPlayersInLobbyAsUsername().isEmpty()) {
//                lobbies.remove(lobby.getName());
//                broadcastUtil.broadcast(players.values().stream().map(p -> p.getSessionInfo().getWebSocketSession()).collect(Collectors.toCollection(ArrayList::new)), new GetLobbies(lobbies));
//            }
//        }

        super.afterConnectionClosed(session, status);
    }
}