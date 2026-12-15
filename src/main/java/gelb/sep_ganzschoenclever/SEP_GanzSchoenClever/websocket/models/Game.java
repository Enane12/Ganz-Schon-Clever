package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models;

import java.util.HashMap;

public class Game {
    private String gameName;
    private HashMap<String, Player> playersInGame;

    public Game(String gameName, HashMap<String, Player> playersInGame) {
        this.gameName = gameName;
        this.playersInGame = playersInGame;
    }

    public String getGameName() { return gameName; }

    public HashMap<String, Player> getPlayersInGame() { return playersInGame; }
}
