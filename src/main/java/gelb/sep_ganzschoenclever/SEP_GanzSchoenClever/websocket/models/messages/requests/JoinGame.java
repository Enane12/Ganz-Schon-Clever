package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;

public class JoinGame extends Message {
    private String gameName;
    private String username;
    private String type;
//    private ArrayList<Player> players;

    public String getGameName() { return gameName; }
    public String getUsername() { return username; }
    public String getType() { return "joinGame"; }
//    public ArrayList<Player> getPlayers() { return players; }
}
