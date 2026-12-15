package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;

public class UpdatePlayersMessage extends Message {
    private ArrayList<String> players;

    public UpdatePlayersMessage(ArrayList<String> players) {
        this.players = players;
    }

    public String getType() { return "updatePlayers"; }
    public ArrayList<String> getPlayers() { return players; }
}