package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;

public class ThrowDiceAck extends Message {

    private final ArrayList<DieDTO> dices;

    public String getType() { return "ThrowDiceAck"; }

    public ThrowDiceAck(ArrayList<DieDTO> dices) {
        this.dices = dices;
    }

    public ArrayList<DieDTO> getDices() { return dices; }

}
