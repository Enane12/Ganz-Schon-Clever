package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages;

public enum MessageType {
    CONNECTION_OR_RECONNECTION_ATTEMPT,
    CONNECTION_OR_RECONNECTION_ATTEMPT_ACK,
    ERROR,
    LOBBY_LIST,
    UPDATE_PLAYERS,
    CREATE_LOBBY,
    CREATE_LOBBY_ACK,
    JOIN_LOBBY,
    JOIN_LOBBY_ACK,
    JOIN_GAME,
    JOIN_GAME_ACK,
    THROW_DICE,
    THROW_DICE_ACK,
}
