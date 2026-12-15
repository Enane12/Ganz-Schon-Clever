package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;

import java.util.ArrayList;
import java.util.Map;

public class Message {
    private String type;
    private String browserGeneratedSessionId;
    private String username;
    private String lobbyName;
    private int numOfPlayersAllowed;
    private ArrayList<DieDTO> dice;
    private DieDTO die;
    private String chatContent;
    private int field;
    private String position;
    private  Map<String, Player> players;

    // getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBrowserGeneratedSessionId() { return browserGeneratedSessionId; }
    public void setBrowserGeneratedSessionId(String browserGeneratedSessionId) { this.browserGeneratedSessionId = browserGeneratedSessionId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getLobbyName() { return lobbyName; }
    public void setLobbyName(String lobbyName) { this.lobbyName = lobbyName; }

    public int getNumOfPlayerAllowed() { return numOfPlayersAllowed; }
    public void setNumOfPlayersAllowed(int numOfPlayersAllowed) { this.numOfPlayersAllowed = numOfPlayersAllowed; }

    public ArrayList<DieDTO> getDice() { return dice; }
    public void setDice(ArrayList<DieDTO> dice) { this.dice = dice; }

    public DieDTO getDie() { return die; }
    public void setDie(DieDTO die) { this.die = die; }

    public String getChatContent() { return chatContent; }
    public void setChatContent(String chatContent) { this.chatContent = chatContent; }

    public int getField() {
        return field;
    }

    public void setField(int field) {
        this.field = field;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public void setPlayers(Player player) {
        this.players= players;}
}

