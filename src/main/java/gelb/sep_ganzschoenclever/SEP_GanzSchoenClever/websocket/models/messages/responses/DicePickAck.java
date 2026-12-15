package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;
import java.util.List;

public class DicePickAck extends Message {
    private String username;
    private DieDTO die;

    public String getType() { return "DicePickAck"; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public DieDTO getDie() { return die; }
    public void setDie(DieDTO die) { this.die = die; }
    }
